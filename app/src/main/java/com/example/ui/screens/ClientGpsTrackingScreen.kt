package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.JobHandshakeSecurity
import com.example.data.model.LiveRouteState
import com.example.data.model.RequestStatus
import com.example.data.model.ServiceRequest
import com.example.ui.components.HirafiRealMap
import com.example.ui.components.LivePulseDot
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.hirafiStrings
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.UrgentCoral
import com.example.ui.theme.UrgentCoralSoft
import com.example.ui.theme.WepeEmerald
import com.example.ui.theme.WepeEmeraldDark
import com.example.ui.theme.WepeEmeraldSoft
import com.example.ui.theme.WepeHairline
import com.example.ui.theme.WepeSoftCard

private val TrackingLavender = Color(0xFFF4F3FB)

@Composable
fun ClientGpsTrackingScreen(
    request: ServiceRequest,
    liveRoute: LiveRouteState,
    userGpsLocation: Pair<Double, Double>?,
    onBack: () -> Unit,
    onCallClick: (String) -> Unit,
    onChatClick: () -> Unit,
    onCancel: () -> Unit
) {
    val s = hirafiStrings()
    val pinCode = JobHandshakeSecurity.deriveSecurityPin(request)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        // Top bar: back + live pill + avatar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                color = Color.White,
                shape = CircleShape,
                border = BorderStroke(1.dp, WepeHairline),
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { onBack() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = ObsidianBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Surface(
                color = Color.White,
                shape = RoundedCornerShape(99.dp),
                border = BorderStroke(1.dp, WepeHairline),
                shadowElevation = 2.dp
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    LivePulseDot(color = WepeEmerald, dotSize = 7.dp)
                    Spacer(Modifier.width(7.dp))
                    Text(
                        text = when (s.language) {
                            AppLanguage.ARABIC -> "تتبع GPS المباشر"
                            AppLanguage.FRENCH -> "Suivi GPS en direct"
                            AppLanguage.ENGLISH -> "LIVE GPS TRACKING"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        color = ObsidianBlack
                    )
                }
            }

            Surface(color = WepeEmerald, shape = CircleShape, modifier = Modifier.size(36.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        // Live map with floating cards
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
        ) {
            HirafiRealMap(
                centerLat = request.lat,
                centerLng = request.lng,
                cameraTarget = null,
                onCameraTargetConsumed = {},
                selectedCategoryId = request.categoryId,
                craftsmen = emptyList(),
                activeRequest = request,
                liveRoute = liveRoute,
                userGpsLocation = userGpsLocation,
                isCraftsmanMode = false,
                onMapCenterChanged = { _, _ -> },
                modifier = Modifier.fillMaxSize()
            )

            // Arrival card
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(10.dp)
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(26.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(WepeEmeraldSoft)
                    ) {
                        LivePulseDot(color = WepeEmerald, dotSize = 7.dp)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when (s.language) {
                            AppLanguage.ARABIC -> "الحرفي في الطريق إليك • يصل خلال ${liveRoute.etaMinutes.coerceAtLeast(1)} دقيقة (${liveRoute.remainingDistanceKm} كم)"
                            AppLanguage.FRENCH -> "Le pro arrive • ${liveRoute.etaMinutes.coerceAtLeast(1)} min (${liveRoute.remainingDistanceKm} km)"
                            AppLanguage.ENGLISH -> "Pro on the way • ${liveRoute.etaMinutes.coerceAtLeast(1)} min (${liveRoute.remainingDistanceKm} km)"
                        },
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ObsidianBlack,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Meeting point mini card
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 10.dp, bottom = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Home,
                        contentDescription = null,
                        tint = ObsidianBlack,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Column {
                        Text(
                            text = when (s.language) {
                                AppLanguage.ARABIC -> "نقطة اللقاء (الوجهة)"
                                AppLanguage.FRENCH -> "Point de rendez-vous"
                                AppLanguage.ENGLISH -> "Meeting point"
                            },
                            fontSize = 9.sp,
                            color = Color(0xFF98A2B3)
                        )
                        Text(
                            text = request.addressLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ObsidianBlack,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // GPS / recenter buttons
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 10.dp, bottom = 12.dp)
            ) {
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, WepeHairline),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = null,
                            tint = WepeEmeraldDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Surface(
                    color = WepeEmerald,
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier.padding(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (s.language == AppLanguage.ARABIC) "تحديد GPS" else "GPS",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.GpsFixed,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Bottom tracking sheet
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            shadowElevation = 10.dp,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(WepeHairline)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = when (s.language) {
                                AppLanguage.ARABIC -> "الوصول التقديري"
                                AppLanguage.FRENCH -> "Arrivée estimée"
                                AppLanguage.ENGLISH -> "Estimated arrival"
                            },
                            fontSize = 10.sp,
                            color = Color(0xFF98A2B3)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = WepeEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "${liveRoute.etaMinutes.coerceAtLeast(1)} ${s.unitMin}",
                                color = WepeEmerald,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = when (s.language) {
                                AppLanguage.ARABIC -> "السعر المتفق عليه"
                                AppLanguage.FRENCH -> "Prix convenu"
                                AppLanguage.ENGLISH -> "Agreed price"
                            },
                            fontSize = 10.sp,
                            color = Color(0xFF98A2B3)
                        )
                        Text(
                            text = "${request.acceptedPrice ?: request.proposedPrice} ${s.currencyDh}",
                            color = ObsidianBlack,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp
                        )
                    }
                }

                TrackingProgressBar(currentStatus = request.status)

                // Craftsman card
                Surface(color = TrackingLavender, shape = RoundedCornerShape(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(WepeEmerald)
                        ) {
                            Text(
                                text = request.assignedCraftsmanName?.trim()?.take(1)?.ifBlank { "ح" } ?: "ح",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = request.assignedCraftsmanName.orEmpty(),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = ObsidianBlack,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Verified,
                                    contentDescription = null,
                                    tint = WepeEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = request.categoryName,
                                fontSize = 10.sp,
                                color = Color(0xFF667085),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFF5B93C),
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = request.assignedCraftsmanRating?.let { "$it" } ?: "—",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ObsidianBlack
                                )
                            }
                        }
                        Surface(
                            color = WepeEmerald,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { onCallClick(request.assignedCraftsmanPhone.orEmpty()) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = Color(0xFFE3E1F5),
                            shape = CircleShape,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable { onChatClick() }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = null,
                                    tint = Color(0xFF4B4A7A),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // OTP card
                Surface(
                    color = TrackingLavender,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            pinCode.forEach { digit ->
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                        .border(1.dp, WepeHairline, RoundedCornerShape(8.dp))
                                ) {
                                    Text(
                                        text = digit.toString(),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 15.sp,
                                        color = WepeEmeraldDark
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (s.language) {
                                    AppLanguage.ARABIC -> "رمز التحقق لبدء الخدمة"
                                    AppLanguage.FRENCH -> "Code de démarrage"
                                    AppLanguage.ENGLISH -> "Service start code"
                                },
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = ObsidianBlack,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                text = when (s.language) {
                                    AppLanguage.ARABIC -> "أعط هذا الرمز للحرفي عند وصوله فقط"
                                    AppLanguage.FRENCH -> "Donnez ce code au pro à son arrivée"
                                    AppLanguage.ENGLISH -> "Give this code to the pro on arrival only"
                                },
                                fontSize = 9.sp,
                                color = Color(0xFF667085),
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = WepeSoftCard,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 11.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = ObsidianBlack,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = when (s.language) {
                                    AppLanguage.ARABIC -> "مشاركة التتبع الحي"
                                    AppLanguage.FRENCH -> "Partager le suivi"
                                    AppLanguage.ENGLISH -> "Share live tracking"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = ObsidianBlack
                            )
                        }
                    }
                    Surface(
                        color = WepeSoftCard,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onCancel() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(vertical = 11.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = UrgentCoral,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = when (s.language) {
                                    AppLanguage.ARABIC -> "إلغاء أو مساعدة"
                                    AppLanguage.FRENCH -> "Annuler ou aide"
                                    AppLanguage.ENGLISH -> "Cancel or help"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = UrgentCoral
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackingProgressBar(currentStatus: RequestStatus) {
    val s = hirafiStrings()
    val steps = listOf(
        when (s.language) {
            AppLanguage.ARABIC -> "تم التأكيد"
            AppLanguage.FRENCH -> "Confirmé"
            AppLanguage.ENGLISH -> "Confirmed"
        },
        when (s.language) {
            AppLanguage.ARABIC -> "في الطريق للمنزل"
            AppLanguage.FRENCH -> "En route"
            AppLanguage.ENGLISH -> "En route"
        },
        when (s.language) {
            AppLanguage.ARABIC -> "بدء الإصلاح"
            AppLanguage.FRENCH -> "Réparation"
            AppLanguage.ENGLISH -> "Repair started"
        },
        when (s.language) {
            AppLanguage.ARABIC -> "إكمال المهمة"
            AppLanguage.FRENCH -> "Terminé"
            AppLanguage.ENGLISH -> "Completed"
        }
    )
    val reachedIndex = when (currentStatus) {
        RequestStatus.ACCEPTED -> 0
        RequestStatus.EN_ROUTE -> 1
        RequestStatus.ARRIVED, RequestStatus.IN_PROGRESS -> 2
        RequestStatus.COMPLETED -> 3
        else -> 0
    }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            steps.forEachIndexed { index, _ ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (index <= reachedIndex) WepeEmerald else WepeHairline)
                )
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            steps.forEachIndexed { index, label ->
                Text(
                    text = label,
                    fontSize = 9.sp,
                    fontWeight = if (index <= reachedIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (index <= reachedIndex) WepeEmeraldDark else Color(0xFF98A2B3),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
