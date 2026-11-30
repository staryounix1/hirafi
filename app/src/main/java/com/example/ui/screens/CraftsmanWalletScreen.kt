package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RemoveCircle
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.TopupMethod
import com.example.data.model.WalletAcceptGate
import com.example.data.model.WalletPolicy
import com.example.data.model.WalletSummary
import com.example.data.model.WalletTransaction
import com.example.data.model.WalletTransactionKind
import com.example.data.model.WalletTransactionStatus
import com.example.ui.theme.WepeEmerald
import com.example.ui.theme.WepeEmeraldDark
import com.example.ui.theme.WepeEmeraldSoft
import com.example.ui.theme.WepeHairline
import com.example.ui.theme.WepeSoftCard
import com.example.ui.viewmodel.AcceptGateDialog
import com.example.ui.viewmodel.HirafiViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val WalletNavy = Color(0xFF0E1B2C)
private val WalletMutedOnDark = Color(0xFFB8C4D4)

private enum class WalletFilter(val label: String) {
    ALL("الكل"),
    TOPUP("شحن الرصيد"),
    COMMISSION("اقتطاع العمولة")
}

@Composable
fun CraftsmanWalletScreen(
    viewModel: HirafiViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val summary by viewModel.walletSummary.collectAsStateWithLifecycle()
    val transactions by viewModel.walletTransactions.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf(WalletFilter.ALL) }
    var selectedAmount by remember { mutableIntStateOf(WalletPolicy.TOPUP_PRESETS.first()) }
    var selectedMethod by remember { mutableStateOf(TopupMethod.CASH_PLUS) }

    LaunchedEffect(Unit) { viewModel.refreshWallet() }

    val visible = remember(transactions, filter) {
        val sorted = transactions.sortedByDescending { it.createdAtMillis }
        when (filter) {
            WalletFilter.ALL -> sorted
            WalletFilter.TOPUP -> sorted.filter { it.kind == WalletTransactionKind.TOPUP }
            WalletFilter.COMMISSION -> sorted.filter {
                it.kind == WalletTransactionKind.COMMISSION ||
                    it.kind == WalletTransactionKind.FREE_JOB ||
                    it.kind == WalletTransactionKind.REFUND
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7F9FB))
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "رجوع", tint = WalletNavy)
            }
            Text(
                text = "محفظة العمولات",
                modifier = Modifier.weight(1f),
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = WalletNavy
            )
            IconButton(onClick = { viewModel.refreshWallet() }) {
                Icon(Icons.Rounded.Refresh, contentDescription = "تحديث", tint = WalletNavy)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { WalletBalanceCard(summary) }
            item {
                WalletTopupCard(
                    selectedAmount = selectedAmount,
                    selectedMethod = selectedMethod,
                    onAmountChange = { selectedAmount = it },
                    onMethodChange = { selectedMethod = it },
                    onTopup = { viewModel.requestWalletTopup(selectedAmount, selectedMethod) }
                )
            }
            item { WalletCommissionNote(summary) }
            item { WalletWeekMetrics(summary) }
            item {
                WalletFilterRow(selected = filter, onSelect = { filter = it })
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "سجل العمليات",
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = WalletNavy
                    )
                    TextButton(onClick = {
                        if (transactions.isNotEmpty()) {
                            val csv = buildString {
                                appendLine("النوع,الحالة,المبلغ,الطلب,الطريقة,التاريخ,ملاحظة")
                                transactions.forEach { tx ->
                                    appendLine(
                                        listOf(
                                            tx.kind.dbValue, tx.status.dbValue, tx.amount,
                                            tx.requestId.orEmpty(), tx.method?.dbValue.orEmpty(),
                                            formatWalletDate(tx.createdAtMillis), tx.note
                                        ).joinToString(",")
                                    )
                                }
                            }
                            val send = Intent(Intent.ACTION_SEND).apply {
                                type = "text/csv"
                                putExtra(Intent.EXTRA_TEXT, csv)
                            }
                            runCatching { context.startActivity(Intent.createChooser(send, "تصدير سجل المحفظة")) }
                        }
                    }) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = WepeEmeraldDark)
                        Spacer(Modifier.width(6.dp))
                        Text("تصدير CSV", fontSize = 12.sp, color = WepeEmeraldDark)
                    }
                }
            }
            if (visible.isEmpty()) {
                item { WalletEmptyState() }
            } else {
                items(visible, key = { it.id }) { tx -> WalletTransactionRow(tx) }
            }
        }
    }
}

@Composable
private fun WalletBalanceCard(summary: WalletSummary) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = WalletNavy
    ) {
        Column(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(Color(0xFF101F33), Color(0xFF16293F))))
                .padding(20.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(WepeEmerald.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = WepeEmerald, modifier = Modifier.size(19.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("رصيد رسوم وعمولة المنصة", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("حساب نشط لاستقبال الطلبات", color = WalletMutedOnDark, fontSize = 11.sp)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(WepeEmerald.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = WepeEmerald, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("نشط", color = WepeEmerald, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("رصيد الحساب المتاح للاقتطاعات التلقائية", color = WalletMutedOnDark, fontSize = 12.sp)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = formatMoney(summary.balance),
                    color = Color.White,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(8.dp))
                Text("درهم", color = WalletMutedOnDark, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                WalletPill("عمولة ${summary.commissionRatePercent}%", Color.White.copy(alpha = 0.08f), Color.White)
                WalletPill("حد أدنى ${summary.minBalance} د.م", Color.White.copy(alpha = 0.08f), Color.White)
                if (summary.pendingTopup > 0) {
                    WalletPill("قيد التأكيد +${formatMoney(summary.pendingTopup)}", WepeEmerald.copy(alpha = 0.18f), WepeEmerald)
                }
            }
        }
    }
}

@Composable
private fun WalletPill(label: String, background: Color, content: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(background)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(label, color = content, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun WalletTopupCard(
    selectedAmount: Int,
    selectedMethod: TopupMethod,
    onAmountChange: (Int) -> Unit,
    onMethodChange: (TopupMethod) -> Unit,
    onTopup: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Column(Modifier.padding(18.dp)) {
            Text("شحن رصيد المحفظة", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = WalletNavy)
            Spacer(Modifier.height(4.dp))
            Text("المبلغ يبقى ملكك ويُخصم منه فقط عمولة كل خدمة مكتملة.", fontSize = 11.5.sp, color = Color(0xFF64748B))
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WalletPolicy.TOPUP_PRESETS.forEach { amount ->
                    val selected = amount == selectedAmount
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) WepeEmeraldSoft else WepeSoftCard)
                            .border(1.dp, if (selected) WepeEmerald else Color.Transparent, RoundedCornerShape(14.dp))
                            .clickable { onAmountChange(amount) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "$amount د.م",
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) WepeEmeraldDark else WalletNavy
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    TopupMethod.CASH_PLUS to "Cash Plus",
                    TopupMethod.CMI_CARD to "بطاقة CMI",
                    TopupMethod.BANK_APP to "تطبيق بنكي"
                ).forEach { (method, label) ->
                    val selected = method == selectedMethod
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) WepeEmeraldSoft else WepeSoftCard)
                            .border(1.dp, if (selected) WepeEmerald else Color.Transparent, RoundedCornerShape(12.dp))
                            .clickable { onMethodChange(method) }
                            .padding(vertical = 9.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) WepeEmeraldDark else Color(0xFF475569)
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onTopup,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WepeEmerald)
            ) {
                Icon(Icons.Rounded.AddCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("شحن رصيد المحفظة الآن", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "يُضاف الرصيد بعد تأكيد الدفع من طرف الإدارة.",
                fontSize = 10.5.sp,
                color = Color(0xFF94A3B8),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WalletCommissionNote(summary: WalletSummary) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = WepeEmeraldSoft
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = WepeEmeraldDark, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "عمولة ${summary.commissionRatePercent}% تُقتطع فور ضغطك على «أنا في الطريق»",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = WepeEmeraldDark
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    if (summary.freeJobUsed) {
                        "تم استهلاك خدمتك المجانية الأولى. شحن الرصيد يبقى في محفظتك ويُخصم منه عند كل قبول. إذا أُلغي الطلب قبل تنفيذه يعود المقتطع كاملاً."
                    } else {
                        "أول خدمة على المنصة مجانية تماماً — لا اقتطاع. بعدها يُخصم 15% من كل خدمة من رصيدك، ويُرجَع المبلغ تلقائياً إذا أُلغي الطلب."
                    },
                    fontSize = 11.sp,
                    color = Color(0xFF2C6B49)
                )
            }
        }
    }
}

@Composable
private fun WalletWeekMetrics(summary: WalletSummary) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MetricCard("طلبات الأسبوع", summary.weekJobs.toString(), Modifier.weight(1f))
        MetricCard("اقتطاعات", "${formatMoney(summary.weekCommission)} د.م", Modifier.weight(1f))
        MetricCard("شحنات", "${formatMoney(summary.weekTopups)} د.م", Modifier.weight(1f))
    }
}

@Composable
private fun MetricCard(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = Color.White) {
        Column(Modifier.padding(vertical = 14.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WalletNavy)
            Spacer(Modifier.height(3.dp))
            Text(label, fontSize = 10.5.sp, color = Color(0xFF64748B))
        }
    }
}

@Composable
private fun WalletFilterRow(selected: WalletFilter, onSelect: (WalletFilter) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WalletFilter.entries.forEach { entry ->
            val active = entry == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(if (active) WalletNavy else Color.White)
                    .border(1.dp, if (active) WalletNavy else WepeHairline, RoundedCornerShape(50))
                    .clickable { onSelect(entry) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    entry.label,
                    fontSize = 11.5.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (active) Color.White else Color(0xFF475569)
                )
            }
        }
    }
}

@Composable
private fun WalletTransactionRow(tx: WalletTransaction) {
    val isCommission = tx.kind == WalletTransactionKind.COMMISSION
    val isFree = tx.kind == WalletTransactionKind.FREE_JOB
    val isRefund = tx.kind == WalletTransactionKind.REFUND
    val isPending = tx.status == WalletTransactionStatus.PENDING
    val accent = when {
        isCommission -> Color(0xFFDC2626)
        isFree -> WepeEmeraldDark
        isRefund -> WepeEmeraldDark
        else -> WepeEmerald
    }
    val title = when (tx.kind) {
        WalletTransactionKind.TOPUP -> "شحن رصيد"
        WalletTransactionKind.COMMISSION -> "اقتطاع عمولة"
        WalletTransactionKind.FREE_JOB -> "أول خدمة مجانية"
        WalletTransactionKind.REFUND -> "استرجاع بعد الإلغاء"
    }
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = Color.White) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    when (tx.kind) {
                        WalletTransactionKind.TOPUP -> Icons.Rounded.AddCircle
                        WalletTransactionKind.COMMISSION -> Icons.Rounded.RemoveCircle
                        WalletTransactionKind.FREE_JOB -> Icons.Rounded.CheckCircle
                        WalletTransactionKind.REFUND -> Icons.Rounded.Undo
                    },
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = WalletNavy)
                Text(
                    buildString {
                        append(formatWalletDate(tx.createdAtMillis))
                        tx.method?.let { append(" • ${paymentLabel(it)}") }
                        if (isPending) append(" • قيد التأكيد")
                    },
                    fontSize = 10.5.sp,
                    color = Color(0xFF64748B)
                )
                if (tx.note.isNotBlank()) {
                    Text(tx.note, fontSize = 10.sp, color = Color(0xFF94A3B8), maxLines = 1)
                }
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = when {
                    tx.kind == WalletTransactionKind.TOPUP -> "+${formatMoney(tx.amount)}"
                    tx.kind == WalletTransactionKind.REFUND -> "+${formatMoney(tx.amount)}"
                    tx.kind == WalletTransactionKind.FREE_JOB -> "0"
                    else -> "-${formatMoney(tx.amount)}"
                },
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
    }
}

@Composable
private fun WalletEmptyState() {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = Color.White) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, tint = Color(0xFF94A3B8), modifier = Modifier.size(30.dp))
            Spacer(Modifier.height(8.dp))
            Text("لا توجد عمليات بعد", fontSize = 12.sp, color = Color(0xFF64748B))
            Text("أول شحنة أو أول خدمة ستظهر هنا", fontSize = 10.5.sp, color = Color(0xFF94A3B8))
        }
    }
}

/**
 * The gate shown when a craftsman taps "قبول" with a balance below the minimum,
 * or on the very first job (free).
 */
@Composable
fun WalletAcceptGateDialog(
    dialog: AcceptGateDialog?,
    onProceed: () -> Unit,
    onOpenWallet: () -> Unit,
    onDismiss: () -> Unit
) {
    val gate = dialog?.gate ?: return
    val isFree = gate == WalletAcceptGate.FirstJobFree
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(22.dp),
        icon = {
            Icon(
                if (isFree) Icons.Rounded.CheckCircle else Icons.Rounded.AccountBalanceWallet,
                contentDescription = null,
                tint = if (isFree) WepeEmerald else Color(0xFFD97706),
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                if (isFree) "أول خدمة مجانية على المنصة" else "تحتاج شحن رصيد المحفظة",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = WalletNavy,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column {
                Text(
                    if (isFree) {
                        "حسابك جديد، لذلك خدمتك الأولى مجانية تماماً ولا تُقتطع منها أي عمولة. بعد إتمامها سيُخصم 15% من رصيد محفظتك عند كل خدمة جديدة."
                    } else {
                        "رصيد محفظتك أقل من 50 درهم. لمواصلة قبول الطلبات يجب شحن الرصيد — المبلغ يبقى ملكك ويُخصم منه 15% عمولة فقط عند ضغطك على «أنا في الطريق»."
                    },
                    fontSize = 13.sp,
                    color = Color(0xFF475569)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "العروض تبقى ظاهرة دائماً؛ الحظر فقط على القبول.",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8)
                )
            }
        },
        confirmButton = {
            if (isFree) {
                Button(
                    onClick = onProceed,
                    colors = ButtonDefaults.buttonColors(containerColor = WepeEmerald),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("ابدأ خدمتي المجانية", color = Color.White, fontWeight = FontWeight.Bold) }
            } else {
                Button(
                    onClick = { onDismiss(); onOpenWallet() },
                    colors = ButtonDefaults.buttonColors(containerColor = WepeEmerald),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("شحن الرصيد الآن", color = Color.White, fontWeight = FontWeight.Bold) }
            }
        },
        dismissButton = {
            if (isFree) {
                TextButton(onClick = { onDismiss(); onOpenWallet() }) { Text("عرض المحفظة", color = WepeEmeraldDark) }
            } else {
                TextButton(onClick = onDismiss) { Text("لاحقاً", color = Color(0xFF64748B)) }
            }
        }
    )
}

/** Small balance chip for the craftsman header. */
@Composable
fun CraftsmanBalanceChip(summary: WalletSummary, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(WepeEmeraldSoft)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = "المحفظة", tint = WepeEmeraldDark, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            "${formatMoney(summary.balance)} د.م",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = WepeEmeraldDark
        )
    }
}

@Composable
fun WalletTopupPendingRow(tx: WalletTransaction, onConfirm: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(WepeSoftCard)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("طلب شحن ${tx.amount} د.م", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = WalletNavy)
            Text(tx.method?.let(::paymentLabel).orEmpty(), fontSize = 10.5.sp, color = Color(0xFF64748B))
        }
        TextButton(onClick = onConfirm) { Text("تأكيد", color = WepeEmeraldDark, fontWeight = FontWeight.Bold) }
    }
}

private fun paymentLabel(method: TopupMethod): String = when (method) {
    TopupMethod.CASH_PLUS -> "Cash Plus"
    TopupMethod.CMI_CARD -> "بطاقة CMI"
    TopupMethod.BANK_APP -> "تطبيق بنكي"
    TopupMethod.ADMIN -> "إدارة"
}

private fun formatMoney(amount: Int): String =
    String.format(Locale.US, "%,d", amount).replace(',', '.')

private fun formatWalletDate(millis: Long): String {
    if (millis <= 0L) return "—"
    return SimpleDateFormat("dd/MM HH:mm", Locale.US).format(Date(millis))
}
