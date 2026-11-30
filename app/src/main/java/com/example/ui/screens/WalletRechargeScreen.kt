package com.example.ui.screens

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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.TopupMethod
import com.example.data.model.WalletPolicy
import com.example.ui.theme.WepeEmerald
import com.example.ui.theme.WepeEmeraldDark
import com.example.ui.theme.WepeEmeraldSoft
import com.example.ui.viewmodel.HirafiViewModel
import java.util.Locale

private val RechargeNavy = Color(0xFF141B2B)
private val RechargeMuted = Color(0xFF727785)
private val RechargeSurface = Color(0xFFF9F9FF)
private val RechargeTint = Color(0xFFF1F3FF)
private val RechargeHairline = Color(0xFFE4E7EC)
private val RechargeGreenDeep = Color(0xFF006E2E)
private val RechargeAmber = Color(0xFFFFE8C7)
private val RechargeAmberText = Color(0xFF8A5300)

private data class RechargeMethodOption(
    val method: TopupMethod,
    val title: String,
    val subtitle: String,
    val badge: String,
    val badgeBackground: Color,
    val badgeTextColor: Color
)

private val rechargeMethods = listOf(
    RechargeMethodOption(
        method = TopupMethod.CMI_CARD,
        title = "البطاقة البنكية المغربية",
        subtitle = "CMI، فيزا، ماستركارد لجميع البنوك المغربية",
        badge = "فوري ومباشر",
        badgeBackground = WepeEmerald.copy(alpha = 0.16f),
        badgeTextColor = RechargeGreenDeep
    ),
    RechargeMethodOption(
        method = TopupMethod.BANK_APP,
        title = "CIH Bank",
        subtitle = "عبر تطبيق CIH Mobile أو تحويل فوري مع كود التفعيل",
        badge = "بدون رسوم إضافية",
        badgeBackground = RechargeTint,
        badgeTextColor = RechargeMuted
    ),
    RechargeMethodOption(
        method = TopupMethod.CASH_PLUS,
        title = "كاش بلس (Cash Plus)",
        subtitle = "كود مرجعي فوري صالح لمدة 24 ساعة للإيداع",
        badge = "نقداً في الوكالة",
        badgeBackground = RechargeAmber,
        badgeTextColor = RechargeAmberText
    ),
    RechargeMethodOption(
        method = TopupMethod.WAFACASH,
        title = "وفاش كاش (Wafacash)",
        subtitle = "إيداع نقدي فوري بالرمز المرجعي لدى شبكة وكالات المغرب",
        badge = "نقداً في الوكالة",
        badgeBackground = RechargeAmber,
        badgeTextColor = RechargeAmberText
    )
)

@Composable
fun WalletRechargeScreen(
    viewModel: HirafiViewModel,
    onBack: () -> Unit,
    onTopupRegistered: () -> Unit = {}
) {
    val summary by viewModel.walletSummary.collectAsStateWithLifecycle()
    var presetAmount by remember { mutableIntStateOf(500) }
    var customAmount by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf(TopupMethod.CMI_CARD) }

    LaunchedEffect(Unit) { viewModel.refreshWallet() }

    val parsedCustom = customAmount.toIntOrNull()
    val amount = parsedCustom ?: presetAmount
    val projected = summary.balance + amount
    val monthlyCapacity = (amount / WalletPolicy.COMMISSION_RATE).toInt()
    val canSubmit = amount in WalletPolicy.MIN_TOPUP..WalletPolicy.MAX_TOPUP

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RechargeSurface)
            .statusBarsPadding()
    ) {
        RechargeHeader(onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(12.dp))
            BalanceHeroCard(balance = summary.balance, projected = projected)

            Spacer(Modifier.height(14.dp))
            AmountCard(
                presetAmount = presetAmount,
                amount = amount,
                customAmount = customAmount,
                onPreset = {
                    presetAmount = it
                    customAmount = ""
                },
                onCustom = { customAmount = it.filter(Char::isDigit).take(5) },
                monthlyCapacity = monthlyCapacity
            )

            Spacer(Modifier.height(14.dp))
            PaymentMethodsCard(
                selected = selectedMethod,
                onSelect = { selectedMethod = it }
            )

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = WepeEmerald, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "معاملة مشفرة بنسبة 100% ومتوافقة مع معايير CMI البنكية",
                    color = RechargeMuted,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(16.dp))
        }

        Surface(color = Color.White, shadowElevation = 12.dp) {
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
                        .background(if (canSubmit) WepeEmerald else RechargeHairline)
                        .clickable(enabled = canSubmit) {
                            viewModel.requestWalletTopup(amount, selectedMethod) {
                                onTopupRegistered()
                            }
                        }
                        .padding(vertical = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "متابعة عملية الشحن (${formatRechargeMoney(amount)} د.م)",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "يتم إضافة الرصيد لحسابك كحرفي بشكل فوري فور اكتمال الدفع",
                    modifier = Modifier.fillMaxWidth(),
                    color = RechargeMuted,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun RechargeHeader(onBack: () -> Unit) {
    Surface(color = Color.White, shadowElevation = 2.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(WepeEmerald.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Person, contentDescription = null, tint = WepeEmerald, modifier = Modifier.size(20.dp))
            }
            Text(
                "شحن الرصيد",
                modifier = Modifier.weight(1f),
                color = RechargeNavy,
                fontSize = 19.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )
            IconButton(onClick = onBack) {
                Icon(Icons.Rounded.Close, contentDescription = "إغلاق", tint = RechargeMuted)
            }
        }
    }
}

@Composable
private fun BalanceHeroCard(balance: Int, projected: Int) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Box {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .size(140.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(WepeEmerald.copy(alpha = 0.14f), Color.Transparent)
                        ),
                        CircleShape
                    )
            )
            Column(Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("شحن رصيد المحفظة", color = RechargeNavy, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "لاقتطاع عمولات الطلبات ومواصلة استقبال الزبائن",
                            color = RechargeMuted,
                            fontSize = 12.sp
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(WepeEmerald.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = WepeEmerald,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(RechargeTint)
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("الرصيد المتاح حالياً", color = RechargeMuted, fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            formatRechargeMoney(balance),
                            color = RechargeNavy,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("د.م", color = RechargeMuted, fontSize = 11.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = WepeEmerald,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(Modifier.weight(1f))
                    Column(horizontalAlignment = Alignment.End) {
                        Text("الرصيد بعد الشحن", color = WepeEmeraldDark, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            formatRechargeMoney(projected),
                            color = WepeEmeraldDark,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text("د.م", color = WepeEmeraldDark, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun AmountCard(
    presetAmount: Int,
    amount: Int,
    customAmount: String,
    onPreset: (Int) -> Unit,
    onCustom: (String) -> Unit,
    monthlyCapacity: Int
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("حدد مبلغ الشحن", color = RechargeNavy, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Icon(Icons.Rounded.Percent, contentDescription = null, tint = WepeEmerald, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text(
                    "عمولة المنصة ${(WalletPolicy.COMMISSION_RATE * 100).toInt()}% فقط",
                    color = WepeEmerald,
                    fontSize = 12.sp
                )
            }
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                WalletPolicy.TOPUP_PRESETS.forEach { preset ->
                    val selected = customAmount.isBlank() && presetAmount == preset
                    PresetAmountChip(
                        amount = preset,
                        selected = selected,
                        badge = if (preset == 500) "الأكثر اختياراً" else null,
                        modifier = Modifier.weight(1f),
                        onClick = { onPreset(preset) }
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(RechargeTint)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("مبلغ مخصص:", color = RechargeNavy, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f)) {
                    if (customAmount.isBlank()) {
                        Text("أدخل المبلغ (حد أدنى ${WalletPolicy.MIN_TOPUP} د.م)", color = RechargeMuted, fontSize = 13.sp)
                    }
                    BasicTextField(
                        value = customAmount,
                        onValueChange = onCustom,
                        singleLine = true,
                        textStyle = TextStyle(
                            color = RechargeNavy,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Start
                        ),
                        cursorBrush = SolidColor(WepeEmerald),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(RechargeHairline)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(WepeEmeraldSoft)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("حساب القيمة التشغيلية:", color = RechargeGreenDeep, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(3.dp))
                    Text(
                        "مبلغ ${formatRechargeMoney(amount)} د.م يتيح لك تنفيذ خدمات حتى ${formatRechargeMoney(monthlyCapacity)} د.م بنسبة عمولة ${(WalletPolicy.COMMISSION_RATE * 100).toInt()}% دون أي توقف في استقبال مكالمات الزبائن.",
                        color = Color(0xFF356B4B),
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(WepeEmerald),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun PresetAmountChip(
    amount: Int,
    selected: Boolean,
    badge: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        if (badge != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                    .background(if (selected) WepeEmerald else RechargeTint)
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    badge,
                    color = if (selected) Color.White else RechargeMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else {
            Spacer(Modifier.height(21.dp))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(if (selected) RechargeGreenDeep else RechargeTint)
                .border(
                    width = if (selected) 0.dp else 1.dp,
                    color = if (selected) Color.Transparent else RechargeHairline,
                    shape = RoundedCornerShape(14.dp)
                )
                .clickable(onClick = onClick)
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    formatRechargeMoney(amount),
                    color = if (selected) Color.White else RechargeNavy,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("د.م", color = if (selected) Color.White.copy(alpha = 0.8f) else RechargeMuted, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun PaymentMethodsCard(
    selected: TopupMethod,
    onSelect: (TopupMethod) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = Color.White
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("طريقة الدفع في المغرب", color = RechargeNavy, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("معتمدة ومباشرة", color = RechargeMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(12.dp))
            rechargeMethods.forEach { option ->
                val active = option.method == selected
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (active) WepeEmeraldSoft else RechargeTint)
                        .clickable { onSelect(option.method) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MethodLogo(option.method)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                option.title,
                                color = RechargeNavy,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(option.badgeBackground)
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(option.badge, color = option.badgeTextColor, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(option.subtitle, color = RechargeMuted, fontSize = 11.sp, maxLines = 2)
                    }
                    Spacer(Modifier.width(8.dp))
                    RadioDot(active = active)
                }
            }
        }
    }
}

@Composable
private fun RadioDot(active: Boolean) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(if (active) WepeEmerald else Color(0xFFE2E5EE)),
        contentAlignment = Alignment.Center
    ) {
        if (active) {
            Icon(Icons.Rounded.Verified, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun MethodLogo(method: TopupMethod) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White)
            .border(1.dp, RechargeHairline, RoundedCornerShape(10.dp))
            .padding(5.dp),
        contentAlignment = Alignment.Center
    ) {
        when (method) {
            TopupMethod.CMI_CARD -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF0B3A6E))
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text("CMI", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("VISA", color = Color(0xFF1A1F71), fontSize = 6.sp, fontWeight = FontWeight.Bold)
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEB001B))
                    )
                    Box(
                        Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFF5F00))
                    )
                }
            }
            TopupMethod.BANK_APP -> Box(contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFFF58220))
                )
                Box(
                    modifier = Modifier
                        .width(12.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF00539B))
                )
            }
            TopupMethod.CASH_PLUS -> Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF00A99D)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF58220))
                )
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )
            }
            else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(30.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF1C1C1C)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(18.dp)
                            .height(11.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFFF9C513))
                    )
                }
                Text("W", color = RechargeNavy, fontSize = 6.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun formatRechargeMoney(amount: Int): String =
    String.format(Locale.US, "%,d", amount).replace(',', '.')
