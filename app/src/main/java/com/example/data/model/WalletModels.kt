package com.example.data.model

import kotlin.math.roundToInt

/**
 * Wallet rules for the craftsman commission wallet.
 * All numbers in the UI come from these constants (no magic values in screens).
 */
object WalletPolicy {
    const val COMMISSION_RATE = 0.15
    const val MIN_BALANCE = 50
    const val MIN_TOPUP = 100
    const val MAX_TOPUP = 10_000
    val TOPUP_PRESETS = listOf(300, 500, 1000)

    fun isValidTopup(amount: Int): Boolean = amount in MIN_TOPUP..MAX_TOPUP

    fun commissionFor(acceptedPrice: Int): Int =
        (acceptedPrice.coerceAtLeast(0) * COMMISSION_RATE).roundToInt()
}

enum class WalletTransactionKind(val dbValue: String) {
    TOPUP("topup"),
    COMMISSION("commission"),
    FREE_JOB("free_job"),
    REFUND("refund");

    companion object {
        fun fromDb(value: String?): WalletTransactionKind =
            entries.firstOrNull { it.dbValue == value } ?: COMMISSION
    }
}

enum class WalletTransactionStatus(val dbValue: String) {
    PENDING("pending"),
    DONE("done");

    companion object {
        fun fromDb(value: String?): WalletTransactionStatus =
            entries.firstOrNull { it.dbValue == value } ?: DONE
    }
}

enum class TopupMethod(val dbValue: String) {
    CASH_PLUS("cash_plus"),
    CMI_CARD("cmi_card"),
    BANK_APP("bank_app"),
    WAFACASH("wafacash"),
    ADMIN("admin");

    companion object {
        fun fromDb(value: String?): TopupMethod =
            entries.firstOrNull { it.dbValue == value } ?: CASH_PLUS
    }
}

data class WalletTransaction(
    val id: String,
    val craftsmanId: String,
    val kind: WalletTransactionKind,
    val status: WalletTransactionStatus,
    val amount: Int,
    val requestId: String? = null,
    val method: TopupMethod? = null,
    val note: String = "",
    val createdAtMillis: Long = 0L
) {
    /** Signed amount as it moves the balance. */
    val signedAmount: Int
        get() = when (kind) {
            WalletTransactionKind.TOPUP -> amount
            WalletTransactionKind.COMMISSION -> -amount
            WalletTransactionKind.FREE_JOB -> 0
            WalletTransactionKind.REFUND -> amount
        }

    val countsInBalance: Boolean get() = status == WalletTransactionStatus.DONE

    companion object {
        private const val FIELD = '\u001F'
        private const val RECORD = '\u001E'

        fun encodeList(items: List<WalletTransaction>): String =
            items.joinToString(RECORD.toString()) { it.encode() }

        fun decodeList(raw: String?): List<WalletTransaction> {
            if (raw.isNullOrBlank()) return emptyList()
            return raw.split(RECORD)
                .filter { it.isNotBlank() }
                .mapNotNull { decode(it) }
        }

        private fun WalletTransaction.encode(): String = listOf(
            id,
            craftsmanId,
            kind.dbValue,
            status.dbValue,
            amount.toString(),
            requestId.orEmpty(),
            method?.dbValue.orEmpty(),
            note.replace(Regex("[\\u001E\\u001F]"), " "),
            createdAtMillis.toString()
        ).joinToString(FIELD.toString())

        private fun decode(record: String): WalletTransaction? {
            val parts = record.split(FIELD)
            if (parts.size < 9) return null
            val amount = parts[4].toIntOrNull() ?: return null
            return WalletTransaction(
                id = parts[0],
                craftsmanId = parts[1],
                kind = WalletTransactionKind.fromDb(parts[2]),
                status = WalletTransactionStatus.fromDb(parts[3]),
                amount = amount,
                requestId = parts[5].ifBlank { null },
                method = parts[6].ifBlank { null }?.let(TopupMethod::fromDb),
                note = parts[7],
                createdAtMillis = parts[8].toLongOrNull() ?: 0L
            )
        }
    }
}

sealed interface WalletAcceptGate {
    /** Balance covers the minimum, accept directly. */
    data object Allowed : WalletAcceptGate

    /** Brand-new craftsman: the first job on the platform is free. */
    data object FirstJobFree : WalletAcceptGate

    /** Already used the free job and the balance is below the minimum. */
    data class NeedsTopup(val balance: Int) : WalletAcceptGate
}

data class WalletSummary(
    val balance: Int = 0,
    val freeJobUsed: Boolean = false,
    val pendingTopup: Int = 0,
    val weekJobs: Int = 0,
    val weekCommission: Int = 0,
    val weekTopups: Int = 0,
    val minBalance: Int = WalletPolicy.MIN_BALANCE
) {
    val canAccept: Boolean
        get() = balance >= minBalance || !freeJobUsed

    val commissionRatePercent: Int
        get() = (WalletPolicy.COMMISSION_RATE * 100).roundToInt()

    fun gate(): WalletAcceptGate = when {
        balance >= minBalance -> WalletAcceptGate.Allowed
        !freeJobUsed -> WalletAcceptGate.FirstJobFree
        else -> WalletAcceptGate.NeedsTopup(balance)
    }

    companion object {
        fun from(
            transactions: List<WalletTransaction>,
            freeJobUsed: Boolean,
            nowMillis: Long = System.currentTimeMillis(),
            weekWindowMillis: Long = 7L * 24L * 60L * 60L * 1000L
        ): WalletSummary {
            val weekStart = nowMillis - weekWindowMillis
            val paid = transactions.filter { it.countsInBalance }
            // A refund only counts when it reverses a charge we can see; a stray
            // refund row must never credit the wallet out of thin air.
            val chargedRequests = paid
                .filter {
                    it.kind == WalletTransactionKind.COMMISSION || it.kind == WalletTransactionKind.FREE_JOB
                }
                .mapNotNull { it.requestId }
                .toSet()
            val done = paid.filter {
                it.kind != WalletTransactionKind.REFUND || it.requestId in chargedRequests
            }
            val balance = done.sumOf { it.signedAmount }
            val week = done.filter { it.createdAtMillis >= weekStart }
            // A cancelled job reverses its charge: the refunded request no longer
            // consumes the free job and drops out of the weekly commission totals.
            val refundedRequests = done
                .filter { it.kind == WalletTransactionKind.REFUND }
                .mapNotNull { it.requestId }
                .toSet()
            val weekCharges = week.filter {
                (it.kind == WalletTransactionKind.COMMISSION || it.kind == WalletTransactionKind.FREE_JOB) &&
                    it.requestId !in refundedRequests
            }
            val freeJobCharged = done.any { it.kind == WalletTransactionKind.FREE_JOB }
            val freeJobRefunded = freeJobCharged && done.any {
                it.kind == WalletTransactionKind.REFUND &&
                    done.any { f -> f.kind == WalletTransactionKind.FREE_JOB && f.requestId == it.requestId }
            }
            return WalletSummary(
                balance = balance,
                freeJobUsed = (freeJobUsed || freeJobCharged) && !freeJobRefunded,
                pendingTopup = transactions
                    .filter { it.kind == WalletTransactionKind.TOPUP && it.status == WalletTransactionStatus.PENDING }
                    .sumOf { it.amount },
                weekJobs = weekCharges.count { it.kind == WalletTransactionKind.COMMISSION },
                weekCommission = weekCharges
                    .filter { it.kind == WalletTransactionKind.COMMISSION }
                    .sumOf { it.amount },
                weekTopups = week.filter { it.kind == WalletTransactionKind.TOPUP }.sumOf { it.amount }
            )
        }
    }
}

/** Receipt shown right after a top-up request is registered. */
data class TopupReceipt(
    val transaction: WalletTransaction,
    val balanceBefore: Int
) {
    val amount: Int get() = transaction.amount

    val isConfirmed: Boolean get() = transaction.status == WalletTransactionStatus.DONE

    /** Short reference the craftsman can quote to support: TXN-894210. */
    val reference: String
        get() = "TXN-" + transaction.id.replace("-", "").takeLast(6).uppercase()

    val balanceAfter: Int get() = balanceBefore + amount

    /** How much work the topped-up balance can cover at the commission rate. */
    val workCeiling: Int get() = (balanceAfter / WalletPolicy.COMMISSION_RATE).toInt()

    val methodLabel: String
        get() = when (transaction.method) {
            TopupMethod.CMI_CARD -> "بطاقة بنكية (CMI / VISA)"
            TopupMethod.BANK_APP -> "تحويل عبر تطبيق البنك"
            TopupMethod.WAFACASH -> "وفاش كاش (Wafacash)"
            TopupMethod.ADMIN -> "شحن من الإدارة"
            TopupMethod.CASH_PLUS, null -> "كاش بلس (Cash Plus)"
        }
}
