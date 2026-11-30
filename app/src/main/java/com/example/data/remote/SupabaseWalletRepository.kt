package com.example.data.remote

import com.example.data.model.TopupMethod
import com.example.data.model.WalletTransaction
import com.example.data.model.WalletTransactionKind
import com.example.data.model.WalletTransactionStatus
import kotlinx.coroutines.CancellationException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * Cloud mirror of the craftsman commission wallet.
 * The local ledger stays the source of truth for the UI; this repository pushes
 * new rows to Supabase and merges whatever the account already has in the cloud.
 */
class SupabaseWalletRepository(
    private val sessionManager: SupabaseSessionManager
) {
    val isAuthenticated: Boolean
        get() = sessionManager.isAuthenticated

    fun currentUidOrNull(): String? = sessionManager.currentUidOrNull

    suspend fun fetchTransactions(): Result<List<WalletTransaction>> {
        val bearer = sessionManager.getValidBearerToken()
            ?: return Result.failure(IllegalStateException("انتهت جلسة Supabase، يرجى إعادة تسجيل الدخول"))
        val uid = sessionManager.currentUidOrNull
            ?: return Result.failure(IllegalStateException("لا يوجد حساب مرتبط بالمحفظة"))
        val api = SupabaseClientProvider.getApiServiceOrNull()
            ?: return Result.failure(IllegalStateException("إعدادات Supabase غير مكتملة"))
        return try {
            val res = api.getWalletTransactions(
                apiKey = SupabaseConfig.anonKey,
                bearer = bearer,
                craftsmanIdFilter = "eq.$uid"
            )
            if (res.isSuccessful) {
                Result.success(res.body().orEmpty().map { it.toDomain() })
            } else {
                val raw = runCatching { res.errorBody()?.string() }.getOrNull().orEmpty()
                Result.failure(IllegalStateException(formatHttpError("تعذر جلب حركات المحفظة", res.code(), raw)))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException("تعذر الاتصال بالسحابة لجلب المحفظة: ${e.localizedMessage ?: "خطأ شبكة"}"))
        }
    }

    suspend fun pushTransaction(transaction: WalletTransaction): Result<Unit> {
        val bearer = sessionManager.getValidBearerToken()
            ?: return Result.failure(IllegalStateException("انتهت جلسة Supabase، يرجى إعادة تسجيل الدخول"))
        val uid = sessionManager.currentUidOrNull
            ?: return Result.failure(IllegalStateException("لا يوجد حساب مرتبط بالمحفظة"))
        val api = SupabaseClientProvider.getApiServiceOrNull()
            ?: return Result.failure(IllegalStateException("إعدادات Supabase غير مكتملة"))
        return try {
            val res = api.postWalletTransaction(
                apiKey = SupabaseConfig.anonKey,
                bearer = bearer,
                body = transaction.toDto(uid)
            )
            if (res.isSuccessful) {
                Result.success(Unit)
            } else {
                val raw = runCatching { res.errorBody()?.string() }.getOrNull().orEmpty()
                Result.failure(IllegalStateException(formatHttpError("تعذر مزامنة حركة المحفظة", res.code(), raw)))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException("تعذر الاتصال بالسحابة لمزامنة المحفظة: ${e.localizedMessage ?: "خطأ شبكة"}"))
        }
    }

    /** Admin-only: list every pending top-up request waiting for payment confirmation. */
    suspend fun fetchPendingTopups(): Result<List<WalletTransaction>> {
        val bearer = sessionManager.getValidBearerToken()
            ?: return Result.failure(IllegalStateException("انتهت جلسة Supabase، يرجى إعادة تسجيل الدخول"))
        val api = SupabaseClientProvider.getApiServiceOrNull()
            ?: return Result.failure(IllegalStateException("إعدادات Supabase غير مكتملة"))
        return try {
            val res = api.getPendingWalletTopups(apiKey = SupabaseConfig.anonKey, bearer = bearer)
            if (res.isSuccessful) {
                Result.success(res.body().orEmpty().map { it.toDomain() })
            } else {
                val raw = runCatching { res.errorBody()?.string() }.getOrNull().orEmpty()
                Result.failure(IllegalStateException(formatHttpError("تعذر جلب طلبات الشحن", res.code(), raw)))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException("تعذر الاتصال بالسحابة لطلبات الشحن: ${e.localizedMessage ?: "خطأ شبكة"}"))
        }
    }

    /** Admin-only: confirm a pending top-up after the cash / card payment arrived. */
    suspend fun confirmTopup(transactionId: String): Result<Unit> {
        val bearer = sessionManager.getValidBearerToken()
            ?: return Result.failure(IllegalStateException("انتهت جلسة Supabase، يرجى إعادة تسجيل الدخول"))
        val api = SupabaseClientProvider.getApiServiceOrNull()
            ?: return Result.failure(IllegalStateException("إعدادات Supabase غير مكتملة"))
        return try {
            val res = api.patchWalletTransaction(
                apiKey = SupabaseConfig.anonKey,
                bearer = bearer,
                idFilter = "eq.$transactionId",
                body = SupabaseWalletTransactionPatchDto(status = WalletTransactionStatus.DONE.dbValue)
            )
            if (res.isSuccessful) {
                Result.success(Unit)
            } else {
                val raw = runCatching { res.errorBody()?.string() }.getOrNull().orEmpty()
                Result.failure(IllegalStateException(formatHttpError("تعذر تأكيد الشحن", res.code(), raw)))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(IllegalStateException("تعذر الاتصال بالسحابة لتأكيد الشحن: ${e.localizedMessage ?: "خطأ شبكة"}"))
        }
    }

    private fun SupabaseWalletTransactionDto.toDomain(): WalletTransaction = WalletTransaction(
        id = id,
        craftsmanId = craftsmanId,
        kind = WalletTransactionKind.fromDb(kind),
        status = WalletTransactionStatus.fromDb(status),
        amount = amount,
        requestId = requestId,
        method = method?.let(TopupMethod::fromDb),
        note = note,
        createdAtMillis = parseTimestamp(createdAt)
    )

    private fun WalletTransaction.toDto(uid: String): SupabaseWalletTransactionDto =
        SupabaseWalletTransactionDto(
            id = id.ifBlank { UUID.randomUUID().toString() },
            craftsmanId = uid,
            kind = kind.dbValue,
            status = status.dbValue,
            amount = amount,
            requestId = requestId,
            method = method?.dbValue,
            note = note
        )

    private fun parseTimestamp(raw: String?): Long {
        if (raw.isNullOrBlank()) return System.currentTimeMillis()
        val normalized = raw.take(19)
        return runCatching {
            val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            format.timeZone = TimeZone.getTimeZone("UTC")
            format.parse(normalized)?.time ?: System.currentTimeMillis()
        }.getOrDefault(System.currentTimeMillis())
    }

    private fun formatHttpError(prefix: String, code: Int, rawBody: String?): String {
        val detail = rawBody?.trim()?.take(180).orEmpty()
        return if (detail.isBlank()) "$prefix (HTTP $code)" else "$prefix (HTTP $code): $detail"
    }
}
