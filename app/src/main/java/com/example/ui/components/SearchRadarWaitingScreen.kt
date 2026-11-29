package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.UrgentCoral
import com.example.ui.theme.WepeEmerald
import com.example.ui.theme.WepeEmeraldSoft
import com.example.ui.theme.WepeHairline
import com.example.ui.theme.WepeSoftCard
import java.util.Locale

private const val SEARCH_WINDOW_SECONDS = 60f

/**
 * Full-screen searching state shown to the client right after posting a request.
 * It stays on top of the live map until the first craftsman offer arrives.
 */
@Composable
fun SearchRadarWaitingScreen(
    cityLabel: String,
    categoryLabel: String,
    priceLabel: String,
    requestSummary: String,
    nearbyCraftsmen: Int,
    createdAtMillis: Long,
    nowMillis: Long,
    raisedPriceLabel: String,
    onOpenDrawer: () -> Unit,
    onLocate: () -> Unit,
    onCancel: () -> Unit,
    onRaisePrice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val elapsedSec = ((nowMillis - createdAtMillis) / 1000L).coerceAtLeast(0L)
    val cycleSec = (elapsedSec % 60L).toFloat()
    val progress = (cycleSec / SEARCH_WINDOW_SECONDS).coerceIn(0f, 1f)
    val remainingSec = (SEARCH_WINDOW_SECONDS - cycleSec).toInt().coerceAtLeast(1)

    Box(modifier = modifier.fillMaxSize()) {
        RadarPulseCenter(modifier = Modifier.align(Alignment.Center))

        MapControlsColumn(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 96.dp, end = 14.dp)
        )

        Surface(
            shape = CircleShape,
            color = Color.White,
            border = BorderStroke(1.dp, WepeHairline),
            shadowElevation = 8.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .statusBarsPadding()
                .padding(top = 96.dp, start = 14.dp)
        ) {
            IconButton(onClick = onLocate, modifier = Modifier.size(44.dp)) {
                Icon(
                    Icons.Rounded.MyLocation,
                    contentDescription = "تحديد موقعي",
                    tint = WepeEmerald,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        SearchHeaderCapsule(
            cityLabel = cityLabel,
            categoryLabel = categoryLabel,
            onOpenDrawer = onOpenDrawer,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )

        SearchWaitingCard(
            priceLabel = priceLabel,
            requestSummary = requestSummary,
            nearbyCraftsmen = nearbyCraftsmen,
            remainingSec = remainingSec,
            progress = progress,
            raisedPriceLabel = raisedPriceLabel,
            onCancel = onCancel,
            onRaisePrice = onRaisePrice,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
        )
    }
}

@Composable
private fun RadarPulseCenter(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "search_radar")
    val ring1 by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
        label = "radar_ring_1"
    )
    val ring2 by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2400, delayMillis = 1200, easing = LinearEasing), RepeatMode.Restart),
        label = "radar_ring_2"
    )

    Canvas(modifier = modifier.size(260.dp)) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxRadius = size.minDimension / 2f

        listOf(ring1, ring2).forEach { p ->
            drawCircle(
                color = WepeEmerald.copy(alpha = (1f - p) * 0.12f),
                radius = maxRadius * p,
                center = center
            )
        }
        drawCircle(
            color = WepeEmerald.copy(alpha = 0.55f),
            radius = maxRadius * 0.46f,
            center = center,
            style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f)))
        )
        drawCircle(
            color = WepeEmerald.copy(alpha = 0.25f),
            radius = 20.dp.toPx(),
            center = center
        )
        drawCircle(color = Color.White, radius = 13.dp.toPx(), center = center)
        drawCircle(color = WepeEmerald, radius = 9.dp.toPx(), center = center)
    }
}

@Composable
private fun MapControlsColumn(modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(1.dp, WepeHairline),
        shadowElevation = 8.dp,
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(vertical = 2.dp)
        ) {
            IconButton(onClick = {}, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = "تكبير", tint = ObsidianBlack, modifier = Modifier.size(22.dp))
            }
            Box(Modifier.width(26.dp).height(1.dp).background(WepeHairline))
            IconButton(onClick = {}, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Rounded.Remove, contentDescription = "تصغير", tint = ObsidianBlack, modifier = Modifier.size(22.dp))
            }
            Box(Modifier.width(26.dp).height(1.dp).background(WepeHairline))
            IconButton(onClick = {}, modifier = Modifier.size(44.dp)) {
                Icon(Icons.Rounded.Map, contentDescription = "الطبقات", tint = ObsidianBlack, modifier = Modifier.size(22.dp))
            }
        }
    }
}

@Composable
private fun SearchHeaderCapsule(
    cityLabel: String,
    categoryLabel: String,
    onOpenDrawer: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, WepeHairline),
        shadowElevation = 10.dp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            IconButton(onClick = onOpenDrawer, modifier = Modifier.size(42.dp)) {
                Icon(Icons.Rounded.Menu, contentDescription = "القائمة", tint = ObsidianBlack, modifier = Modifier.size(22.dp))
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 6.dp)
            ) {
                Text(
                    text = cityLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = ObsidianBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Box(Modifier.size(6.dp).background(WepeEmerald, CircleShape))
                Text(
                    text = categoryLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = WepeEmerald,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                color = WepeEmeraldSoft,
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(1.dp, WepeEmerald.copy(alpha = 0.25f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Box(Modifier.size(7.dp).background(WepeEmerald, CircleShape))
                    Text("متاح", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WepeEmerald)
                }
            }
        }
    }
}

@Composable
private fun SearchWaitingCard(
    priceLabel: String,
    requestSummary: String,
    nearbyCraftsmen: Int,
    remainingSec: Int,
    progress: Float,
    raisedPriceLabel: String,
    onCancel: () -> Unit,
    onRaisePrice: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = Color.White,
        shadowElevation = 24.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(WepeSoftCard)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                        .height(4.dp)
                        .background(WepeEmerald)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 16.dp)
            ) {
                Box(
                    Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .background(Color(0xFFD0D5DD), RoundedCornerShape(99.dp))
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PulsingRadarDot()
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "جارٍ البحث عن حرفي...",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = ObsidianBlack
                        )
                        Text(
                            text = "طلبك: $priceLabel • $requestSummary",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF667085),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Surface(color = WepeSoftCard, shape = RoundedCornerShape(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = String.format(Locale.US, "%d", remainingSec),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = WepeEmerald
                            )
                            Spacer(Modifier.width(3.dp))
                            Text("ث", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF667085))
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(WepeEmeraldSoft.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Box(Modifier.size(7.dp).background(Color(0xFFFDB022), CircleShape))
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = "$nearbyCraftsmen حرفي متاح • في انتظار أول عرض",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF475467),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(color = Color.White, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = "مباشر",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = WepeEmerald,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Surface(
                        onClick = onRaisePrice,
                        shape = RoundedCornerShape(18.dp),
                        color = WepeEmerald,
                        shadowElevation = 8.dp,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 14.dp)
                        ) {
                            Text(
                                text = "رفع العرض ($raisedPriceLabel)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Rounded.ArrowUpward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    Surface(
                        onClick = onCancel,
                        shape = RoundedCornerShape(18.dp),
                        color = WepeSoftCard,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 14.dp)
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = null,
                                tint = UrgentCoral,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "إلغاء البحث",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF475467)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PulsingRadarDot() {
    val transition = rememberInfiniteTransition(label = "radar_badge")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(tween(1100, easing = LinearEasing), RepeatMode.Reverse),
        label = "radar_badge_pulse"
    )
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
        Box(Modifier.size(34.dp * pulse).background(WepeEmerald.copy(alpha = 0.18f), CircleShape))
        Box(Modifier.size(34.dp).background(WepeEmeraldSoft, CircleShape))
        Box(Modifier.size(13.dp).background(WepeEmerald, CircleShape))
    }
}
