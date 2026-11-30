package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TopupReceipt
import com.example.ui.receipt.WalletReceiptPdf
import com.example.ui.theme.WepeEmerald
import com.example.ui.theme.WepeEmeraldSoft
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SuccessNavy = Color(0xFF141B2B)
private val SuccessSurface = Color(0xFFF9F9FF)
private val SuccessMuted = Color(0xFF727785)
private val SuccessHairline = Color(0xFFE4E7EC)
private val SuccessChip = Color(0xFFF1F3F9)
private val SuccessGreenDeep = Color(0xFF0A8F45)

/**
 * Screen shown right after a top-up request is registered, mirroring the
 * craftsman wallet receipt design.
 */
@Composable
fun WalletTopUpSuccessScreen(
    receipt: TopupReceipt,
    onBack: () -> Unit,
    onStartReceiving: () -> Unit,
    onOpenTransactions: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    fun shareReceipt(asPdf: Boolean) {
        scope.launch {
            val file = withContext(Dispatchers.IO) { runCatching { WalletReceiptPdf.write(context, receipt) }.getOrNull() }
            val intent = if (asPdf && file != null) {
                WalletReceiptPdf.shareIntent(context, file)
            } else {
                Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        buildString {
                            appendLine("وصل شحن محفظة العمولات — Hirafi")
                            appendLine("المرجع: ${receipt.reference}")
                            appendLine("المبلغ: ${money(receipt.amount)} د.م")
                            appendLine("طريقة الدفع: ${receipt.methodLabel}")
                            appendLine("الرصيد: ${money(receipt.balanceBefore)} ← ${money(receipt.balanceAfter)} د.م")
                        }
                    )
                }
            }
            context.startActivity(Intent.createChooser(intent, "مشاركة وصل الشحن"))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SuccessSurface)
            .statusBarsPadding()
    ) {
        SuccessHeader(onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            StatusStrip(
                confirmed = receipt.isConfirmed,
                onShare = { shareReceipt(asPdf = false) },
                onDownload = { shareReceipt(asPdf = true) }
            )

            Spacer(Modifier.height(10.dp))
            HeroCard(receipt = receipt, onCopyReference = {
                clipboard.setText(AnnotatedString(receipt.reference))
            })

            Spacer(Modifier.height(14.dp))
            ReceiptCard(receipt = receipt, onCopyReference = {
                clipboard.setText(AnnotatedString(receipt.reference))
            })

            Spacer(Modifier.height(14.dp))
            CapacityCard(receipt = receipt)

            Spacer(Modifier.height(16.dp))
        }

        Surface(
            color = SuccessSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(WepeEmerald)
                        .clickable { onStartReceiving() }
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Radar, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "بدء استقبال الطلبات الميدانية",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.dp, SuccessHairline, RoundedCornerShape(16.dp))
                        .clickable { shareReceipt(asPdf = true) }
                        .padding(vertical = 14.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = SuccessNavy, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("تحميل وصل الأداء (PDF)", color = SuccessNavy, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    "العودة إلى سجل المعاملات",
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onOpenTransactions() }
                        .padding(vertical = 10.dp),
                    color = SuccessMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun SuccessHeader(onBack: () -> Unit) {
    Surface(color = Color.White, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoundIconButton(icon = Icons.AutoMirrored.Rounded.ArrowForward, onClick = onBack)
            Text(
                "محفظة العمولات",
                modifier = Modifier.weight(1f),
                color = SuccessNavy,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Box(contentAlignment = Alignment.TopEnd) {
                RoundIconButton(icon = Icons.Rounded.Notifications, onClick = {})
                Box(
                    modifier = Modifier
                        .padding(top = 9.dp, end = 9.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE53935))
                )
            }
            Box(
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(WepeEmerald.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = WepeEmerald, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun RoundIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(SuccessChip)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = SuccessNavy, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun StatusStrip(confirmed: Boolean, onShare: () -> Unit, onDownload: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(WepeEmerald)
        )
        Spacer(Modifier.width(6.dp))
        Text(
            if (confirmed) "عملية مؤكدة ومعالجة فوريّاً" else "طلب مسجّل وقيد تأكيد الدفع",
            modifier = Modifier.weight(1f),
            color = SuccessMuted,
            fontSize = 12.sp
        )
        RoundIconButton(icon = Icons.Rounded.Share, onClick = onShare)
        Spacer(Modifier.width(8.dp))
        RoundIconButton(icon = Icons.Rounded.Download, onClick = onDownload)
    }
}

@Composable
private fun HeroCard(receipt: TopupReceipt, onCopyReference: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .padding(horizontal = 18.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PulseCheck()
        Spacer(Modifier.height(14.dp))
        Text(
            if (receipt.isConfirmed) "تم شحن الرصيد بنجاح" else "تم تسجيل طلب الشحن",
            color = SuccessNavy,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = SuccessMuted, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                remember(receipt.transaction.createdAtMillis) { formatStamp(receipt.transaction.createdAtMillis) },
                color = SuccessMuted,
                fontSize = 12.sp
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                "+${money(receipt.amount)}",
                color = SuccessGreenDeep,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "د.م",
                modifier = Modifier.padding(bottom = 5.dp),
                color = SuccessGreenDeep,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(WepeEmeraldSoft)
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                if (receipt.isConfirmed) "أُضيفت لمحفظة عمولات الحرفي" else "تُضاف لمحفظة عمولات الحرفي بعد التأكيد",
                color = SuccessGreenDeep,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.width(6.dp))
            Icon(
                Icons.Rounded.Description,
                contentDescription = null,
                tint = SuccessGreenDeep,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TrustChip(icon = Icons.Rounded.Lock, text = "دفع آمن")
            TrustChip(icon = Icons.Rounded.Bolt, text = if (receipt.isConfirmed) "إتاحة فورية" else "مراجعة سريعة")
        }
    }
}

@Composable
private fun PulseCheck() {
    val transition = rememberInfiniteTransition(label = "pulse")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseProgress"
    )
    Box(
        modifier = Modifier
            .size(120.dp)
            .drawBehind {
                listOf(0f, 0.5f).forEach { delay ->
                    val p = (progress + delay) % 1f
                    drawCircle(
                        color = WepeEmerald.copy(alpha = (1f - p) * 0.18f),
                        radius = size.minDimension / 2f * (0.62f + p * 0.38f)
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(74.dp)
                .clip(CircleShape)
                .background(WepeEmerald),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(38.dp))
        }
    }
}

@Composable
private fun TrustChip(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(SuccessChip)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = SuccessNavy, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(text, color = SuccessNavy, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ReceiptCard(receipt: TopupReceipt, onCopyReference: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Color.White)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "تفاصيل الوصل المالي",
                modifier = Modifier.weight(1f),
                color = SuccessNavy,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "إيصال رقمي",
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SuccessChip)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                color = SuccessNavy,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Spacer(Modifier.height(14.dp))

        ReceiptRow(label = "رقم المرجع / المعاملة") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    receipt.reference,
                    color = SuccessNavy,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Rounded.ContentCopy,
                    contentDescription = "نسخ المرجع",
                    tint = SuccessMuted,
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .clickable { onCopyReference() }
                )
            }
        }
        ReceiptRow(label = "طريقة الدفع") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (receipt.transaction.method == com.example.data.model.TopupMethod.CMI_CARD) "CMI / VISA" else "دفع محلي",
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(SuccessNavy)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    receipt.methodLabel.substringBefore(" ("),
                    color = SuccessNavy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        ReceiptRow(label = "المبلغ المشحون") {
            Text("${money(receipt.amount)} د.م", color = SuccessNavy, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        ReceiptRow(label = "رسوم المعاملة الإلكترونية") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("0.00 د.م", color = SuccessNavy, fontSize = 13.sp)
                Spacer(Modifier.width(6.dp))
                Text(
                    "(مجاناً)",
                    color = SuccessGreenDeep,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        ReceiptRow(label = "المبلغ الإجمالي المقتطع", emphasized = true) {
            Text("${money(receipt.amount)} د.م", color = SuccessNavy, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .drawBehind {
                    drawLine(
                        color = SuccessHairline,
                        start = Offset(0f, 0f),
                        end = Offset(size.width, 0f),
                        strokeWidth = 2f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))
                    )
                }
        )
        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SuccessChip)
                .padding(horizontal = 14.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("رصيد المحفظة قبل العملية:", color = SuccessMuted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                Text("${money(receipt.balanceBefore)} د.م", color = SuccessNavy, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (receipt.isConfirmed) "الرصيد المتاح حالياً:" else "الرصيد بعد تأكيد الدفع:",
                    color = SuccessNavy,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "${money(receipt.balanceAfter)} د.م",
                    color = SuccessGreenDeep,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ReceiptRow(label: String, emphasized: Boolean = false, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            modifier = Modifier.weight(1f),
            color = if (emphasized) SuccessNavy else SuccessMuted,
            fontSize = 13.sp,
            fontWeight = if (emphasized) FontWeight.Bold else FontWeight.Normal
        )
        content()
    }
}

@Composable
private fun CapacityCard(receipt: TopupReceipt) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF101F33), Color(0xFF16293F))))
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(WepeEmerald),
                contentAlignment = Alignment.Center
            ) {
                Text("مُعدّ", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                "تغطية العمولات التشغيلية",
                modifier = Modifier.weight(1f),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(WepeEmerald.copy(alpha = 0.18f))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(WepeEmerald))
                Spacer(Modifier.width(5.dp))
                Text(
                    if (receipt.isConfirmed) "جاهز للطلبات" else "بانتظار التأكيد",
                    color = WepeEmerald,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "برصيدك الحالي (${money(receipt.balanceAfter)} د.م)، يمكنك إنجاز خدمات بقيمة تصل حتى:",
            color = Color.White.copy(alpha = 0.82f),
            fontSize = 13.sp,
            lineHeight = 20.sp
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                money(receipt.workCeiling),
                color = WepeEmerald,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "د.م",
                modifier = Modifier.padding(bottom = 4.dp),
                color = WepeEmerald,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "(سقف الأعمال المتوقع بنسبة ${(com.example.data.model.WalletPolicy.COMMISSION_RATE * 100).toInt()}%)",
                modifier = Modifier.padding(bottom = 5.dp),
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 11.sp
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Lock, contentDescription = null, tint = WepeEmerald, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(5.dp))
            Text(
                "لن يتوقف حسابك الحرفي عن استقبال العروض المباشرة من منصتك.",
                color = Color.White.copy(alpha = 0.55f),
                fontSize = 11.sp
            )
        }
    }
}

private fun money(value: Int): String =
    String.format(Locale.US, "%,.2f", value.toDouble()).replace(',', '.')

private fun formatStamp(millis: Long): String =
    SimpleDateFormat("HH:mm، d MMMM yyyy", Locale.forLanguageTag("ar-MA")).format(Date(millis))
