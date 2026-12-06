package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.CraftsmanPin
import com.example.data.model.HirafiCategories
import com.example.data.model.MoroccanLocations
import com.example.data.model.OfferSortOption
import com.example.data.model.PaymentMethod
import com.example.data.model.RequestStatus
import com.example.data.model.UserRole
import com.example.ui.components.ActiveJobSheet
import com.example.ui.components.CraftsmanDetailDialog
import com.example.ui.components.HirafiRealMap
import com.example.ui.components.IncomingOfferCard
import com.example.ui.components.SearchRadarWaitingScreen
import com.example.ui.components.LivePulseDot
import com.example.ui.components.NearbyCraftsmenSearchSheet
import com.example.ui.components.PriceProposalBar
import com.example.ui.components.RatingDialog
import com.example.ui.components.RealtimeBiddingBottomSheet
import com.example.ui.components.SheetDragHandleBar
import com.example.ui.components.SmartTriageCarousel
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.hirafiStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.i18n.localizedName
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.UrgentCoral
import com.example.ui.theme.WepeEmerald
import com.example.ui.theme.WepeEmeraldDark
import com.example.ui.theme.WepeEmeraldSoft
import com.example.ui.theme.WepeHairline
import com.example.ui.theme.WepeSoftCard
import com.example.ui.viewmodel.HirafiViewModel
import com.example.ui.viewmodel.RealtimeBiddingViewModel

@Composable
fun ClientHomeScreen(
    viewModel: HirafiViewModel,
    biddingViewModel: RealtimeBiddingViewModel,
    onOpenDrawer: () -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenSafety: () -> Unit
) {
    val context = LocalContext.current
    val s = hirafiStrings()
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val isSubmittingRequest by viewModel.isSubmittingRequest.collectAsStateWithLifecycle()
    val filteredCraftsmen by viewModel.filteredNearbyCraftsmen.collectAsStateWithLifecycle()
    val craftsmanSearchQuery by viewModel.craftsmanSearchQuery.collectAsStateWithLifecycle()
    val searchRadiusKm by viewModel.searchRadiusKm.collectAsStateWithLifecycle()
    val craftsmanSort by viewModel.craftsmanSort.collectAsStateWithLifecycle()
    val onlySelectedCategoryOnMap by viewModel.onlySelectedCategoryOnMap.collectAsStateWithLifecycle()
    val onlyCloudCraftsmen by viewModel.onlyCloudCraftsmen.collectAsStateWithLifecycle()
    val cloudCraftsmenCount by viewModel.cloudCraftsmenCount.collectAsStateWithLifecycle()
    val offerSort by viewModel.offerSort.collectAsStateWithLifecycle()
    val userGps by viewModel.userGpsLocation.collectAsStateWithLifecycle()
    val cameraTarget by viewModel.cameraTarget.collectAsStateWithLifecycle()
    val liveRoute by viewModel.liveRoute.collectAsStateWithLifecycle()
    val activeRequest by viewModel.activeClientRequest.collectAsStateWithLifecycle()
    val sortedOffers by viewModel.sortedActiveOffers.collectAsStateWithLifecycle()
    val nowMillis by viewModel.tickerMillis.collectAsStateWithLifecycle()
    val pendingReview by viewModel.pendingReviewRequest.collectAsStateWithLifecycle()
    val placeResults by viewModel.placeSearchResults.collectAsStateWithLifecycle()
    val isSearchingPlaces by viewModel.isSearchingPlaces.collectAsStateWithLifecycle()
    val previewedPortfolio by viewModel.previewedCraftsmanPortfolio.collectAsStateWithLifecycle()
    val runtimeConfig by viewModel.appRuntimeConfig.collectAsStateWithLifecycle()
    val currentSession by viewModel.userSession.collectAsStateWithLifecycle()
    val allRequests by viewModel.allRequests.collectAsStateWithLifecycle()
    val unreadChatCounts by viewModel.unreadChatCounts.collectAsStateWithLifecycle()
    val lastPastOrder = remember(allRequests, currentSession.userId) {
        allRequests.firstOrNull { req ->
            req.clientId == currentSession.userId &&
                (req.status == RequestStatus.COMPLETED || req.status == RequestStatus.CANCELLED)
        }
    }

    var showLocationPicker by remember { mutableStateOf(false) }
    var showCraftsmenSheet by remember { mutableStateOf(false) }
    var showRealtimeBiddingSheet by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedPinPreview by remember { mutableStateOf<CraftsmanPin?>(null) }
    var isDetailsExpanded by remember { mutableStateOf(false) }
    var isMapReady by remember { mutableStateOf(false) }
    var isPassengerSheetExpanded by remember { mutableStateOf(true) }
    var isSearchingSheetExpanded by remember { mutableStateOf(true) }
    var showGpsTracking by remember { mutableStateOf(false) }

    // Staggered entrance: top HUD lands first, the bottom order card 40ms behind it
    var hudRevealed by remember { mutableStateOf(false) }
    var sheetRevealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        hudRevealed = true
        delay(60L)
        sheetRevealed = true
    }
    val hudEnterSpec = tween<Float>(durationMillis = 300, easing = FastOutSlowInEasing)
    val hudAlpha by animateFloatAsState(if (hudRevealed) 1f else 0f, hudEnterSpec, label = "hudAlpha")
    val hudShift by animateFloatAsState(if (hudRevealed) 0f else -28f, hudEnterSpec, label = "hudShift")
    val sheetEnterSpec = tween<Float>(durationMillis = 320, delayMillis = 40, easing = FastOutSlowInEasing)
    val sheetAlpha by animateFloatAsState(if (sheetRevealed) 1f else 0f, sheetEnterSpec, label = "sheetAlpha")
    val sheetShift by animateFloatAsState(if (sheetRevealed) 0f else 44f, sheetEnterSpec, label = "sheetShift")

    val trackingRequest = activeRequest
    if (showGpsTracking && trackingRequest != null) {
        ClientGpsTrackingScreen(
            request = trackingRequest,
            liveRoute = liveRoute,
            userGpsLocation = userGps,
            onBack = { showGpsTracking = false },
            onCallClick = { phone ->
                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")))
            },
            onChatClick = { onOpenChat(trackingRequest.id) },
            onCancel = {
                viewModel.cancelActiveRequest(trackingRequest.id)
                showGpsTracking = false
            }
        )
        return
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.fetchCurrentGpsLocation(context)
        } else {
            viewModel.showMessage("يرجى السماح بصلاحية الموقع أو تحريك الخريطة لتحديد مكانك")
        }
    }

    LaunchedEffect(Unit) {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (granted && userGps == null) {
            viewModel.fetchCurrentGpsLocation(context, isAutoStartup = true)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        viewModel.setDraftPhotoUri(uri?.toString())
    }

    val selectedCategory = HirafiCategories.byId(draft.selectedCategoryId)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxSheetBodyHeight = (maxHeight * 0.45f).coerceAtLeast(220.dp)
        // 1. Live inDrive-speed real Mapbox map
        HirafiRealMap(
            centerLat = activeRequest?.lat ?: draft.lat,
            centerLng = activeRequest?.lng ?: draft.lng,
            cameraTarget = cameraTarget,
            onCameraTargetConsumed = { viewModel.consumeCameraTarget() },
            selectedCategoryId = draft.selectedCategoryId,
            craftsmen = filteredCraftsmen,
            activeRequest = activeRequest,
            liveRoute = liveRoute,
            userGpsLocation = userGps,
            isCraftsmanMode = false,
            onMapCenterChanged = { lat, lng -> viewModel.onMapPinMoved(context, lat, lng) },
            onCraftsmanPinClick = { pin -> selectedPinPreview = pin },
            onMapReady = { isMapReady = true },
            modifier = Modifier.fillMaxSize()
        )

        // Light emerald skeleton over the map until Mapbox reports its first loaded frame
        AnimatedVisibility(
            visible = !isMapReady,
            enter = EnterTransition.None,
            exit = fadeOut(animationSpec = tween(durationMillis = 320)),
            modifier = Modifier.matchParentSize()
        ) {
            HirafiMapSkeleton(modifier = Modifier.fillMaxSize())
        }
        // Safety net: never leave the skeleton up if the map stalls or fails to load
        LaunchedEffect(Unit) {
            delay(7000L)
            isMapReady = true
        }

        // Full-screen radar shown the moment a request is posted and hidden as soon as
        // the first craftsman offer lands.
        val showSearchRadar = activeRequest?.status == RequestStatus.SEARCHING && sortedOffers.isEmpty()
        if (showSearchRadar) {
            val req = activeRequest!!
            SearchRadarWaitingScreen(
                cityLabel = req.addressLabel.trim().ifBlank { req.categoryName },
                categoryLabel = HirafiCategories.byId(req.categoryId).localizedName(s),
                priceLabel = "${req.proposedPrice} ${s.currencyDh}",
                requestSummary = req.title.ifBlank { req.description },
                nearbyCraftsmen = filteredCraftsmen.size,
                createdAtMillis = req.createdAtMillis,
                nowMillis = nowMillis,
                raisedPriceLabel = "${req.proposedPrice + 10} ${s.currencyDh}",
                onOpenDrawer = onOpenDrawer,
                onLocate = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        viewModel.fetchCurrentGpsLocation(context)
                    } else {
                        locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    }
                },
                onCancel = { viewModel.cancelActiveRequest() },
                onRaisePrice = { viewModel.raiseActiveRequestPrice(10) }
            )
            // While the radar is up it owns the screen: the HUD and bottom sheets step aside
            // so nothing peeks out from underneath.
            return@BoxWithConstraints
        }

        // 2. Crisp White & Emerald Top Floating HUD (Screens 1 & 2 look)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .graphicsLayer {
                    alpha = hudAlpha
                    translationY = hudShift
                }
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, WepeHairline),
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Box(
                        modifier = Modifier.fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("open_drawer_button")
                        ) {
                            Icon(
                                Icons.Rounded.Menu,
                                contentDescription = "القائمة",
                                tint = ObsidianBlack,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                // Floating location card (address + change chip)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, WepeHairline),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { showLocationPicker = true }
                        .testTag("location_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(start = 14.dp, end = 10.dp, top = 8.dp, bottom = 8.dp)
                    ) {
                        LivePulseDot(color = WepeEmerald, dotSize = 10.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (s.language) {
                                    AppLanguage.ARABIC -> "موقع الخدمة الحالي"
                                    AppLanguage.FRENCH -> "Lieu d'intervention"
                                    AppLanguage.ENGLISH -> "Current service location"
                                },
                                fontSize = 10.sp,
                                color = Color(0xFF98A2B3)
                            )
                            val displayLocation = when {
                                activeRequest != null -> "${activeRequest!!.addressLabel}  →  ${activeRequest!!.categoryName}"
                                draft.isResolvingAddress -> s.loading
                                else -> draft.addressLabel
                            }
                            Text(
                                text = displayLocation,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = ObsidianBlack
                            )
                        }
                        Icon(
                            Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = Color(0xFF98A2B3),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Surface(
                            color = WepeEmeraldSoft,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, WepeEmerald.copy(alpha = 0.25f))
                        ) {
                            Text(
                                text = when (s.language) {
                                    AppLanguage.ARABIC -> "تغيير"
                                    AppLanguage.FRENCH -> "Changer"
                                    AppLanguage.ENGLISH -> "Change"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = WepeEmeraldDark,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // GPS Locate Pill & Nearby Pros Count Badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = Color.White.copy(alpha = 0.96f),
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(1.dp, WepeHairline),
                        shadowElevation = 6.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        ) {
                            LivePulseDot(color = WepeEmerald, dotSize = 8.dp)
                            Text(
                                text = when (s.language) {
                                    AppLanguage.ARABIC -> "${filteredCraftsmen.size} حِرفي متاح الآن بالقرب منك"
                                    AppLanguage.FRENCH -> "${filteredCraftsmen.size} artisans disponibles près de vous"
                                    AppLanguage.ENGLISH -> "${filteredCraftsmen.size} pros available near you"
                                },
                                color = Color(0xFF475467),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = WepeEmerald,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                    if (runtimeConfig.productionMode) {
                        Surface(
                            color = WepeEmerald,
                            shape = RoundedCornerShape(99.dp),
                            shadowElevation = 6.dp
                        ) {
                            Text(
                                text = when (s.language) {
                                    AppLanguage.ARABIC -> "مباشر"
                                    AppLanguage.FRENCH -> "En direct"
                                    AppLanguage.ENGLISH -> "Live"
                                },
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (currentSession.isSuspended) {
                        Surface(
                            color = UrgentCoral,
                            shape = RoundedCornerShape(99.dp),
                            shadowElevation = 6.dp
                        ) {
                            Text(
                                text = s.accountSuspendedMsg,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = BorderStroke(1.dp, WepeHairline),
                    shadowElevation = 8.dp
                ) {
                    IconButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                viewModel.fetchCurrentGpsLocation(context)
                            } else {
                                locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("gps_locate_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MyLocation,
                            contentDescription = "تحديد موقعي عبر GPS",
                            tint = WepeEmerald
                        )
                    }
                }
            }
        }

        // 3. Bottom Interactive White & Emerald Sheets
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = sheetAlpha
                    translationY = sheetShift
                }
        ) {
            when {
                activeRequest == null -> {
                    // STATE A: Crisp White & Emerald Client Service Sheet (Screens 1 & 2)
                    Card(
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 14.dp)
                        ) {
                            SheetDragHandleBar(
                                isExpanded = isPassengerSheetExpanded,
                                onToggle = { isPassengerSheetExpanded = !isPassengerSheetExpanded },
                                onExpandChange = { isPassengerSheetExpanded = it }
                            )

                            if (!isPassengerSheetExpanded) {
                                // Compact Peek Dock when collapsed
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = WepeSoftCard,
                                        shape = RoundedCornerShape(99.dp),
                                        border = BorderStroke(1.dp, WepeHairline),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(99.dp))
                                            .clickable { isPassengerSheetExpanded = true }
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                                        ) {
                                            Icon(
                                                imageVector = selectedCategory.icon,
                                                contentDescription = null,
                                                tint = WepeEmerald,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = selectedCategory.localizedName(s),
                                                color = ObsidianBlack,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }

                                    Button(
                                        onClick = { viewModel.submitServiceRequest() },
                                        enabled = !isSubmittingRequest,
                                        shape = RoundedCornerShape(99.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = WepeEmerald,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("collapsed_find_craftsman_button")
                                    ) {
                                        if (isSubmittingRequest) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                color = Color.White,
                                                strokeWidth = 2.dp
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = s.loading,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            )
                                        } else {
                                            Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "${s.search} • ${draft.proposedPrice} ${s.currencyDh}",
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = isPassengerSheetExpanded,
                                enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                                exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = s.clientWhereNeedCraftsman,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ObsidianBlack
                                        )
                                        Surface(
                                            color = if (isDetailsExpanded) WepeEmeraldSoft else WepeSoftCard,
                                            shape = RoundedCornerShape(99.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(99.dp))
                                                .clickable { isDetailsExpanded = !isDetailsExpanded }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = when (s.language) {
                                                        AppLanguage.ARABIC -> if (isDetailsExpanded) "إخفاء التفاصيل" else "تفاصيل إضافية"
                                                        AppLanguage.FRENCH -> if (isDetailsExpanded) "Masquer" else "Plus de détails"
                                                        AppLanguage.ENGLISH -> if (isDetailsExpanded) "Hide details" else "Details"
                                                    },
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isDetailsExpanded) WepeEmeraldDark else Color(0xFF475467)
                                                )
                                                Icon(
                                                    imageVector = if (isDetailsExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                                    contentDescription = null,
                                                    tint = if (isDetailsExpanded) WepeEmeraldDark else Color(0xFF475467),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }

                                    // Scrollable Body: Stacked Route & Issue Box, Option Cards, Triage, Price Proposal
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = maxSheetBodyHeight)
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Screen 1 Stacked Location + Issue Input Card
                                        Surface(
                                            color = WepeSoftCard.copy(alpha = 0.7f),
                                            shape = RoundedCornerShape(20.dp),
                                            border = BorderStroke(1.dp, WepeHairline),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .clickable { showLocationPicker = true }
                                                        .padding(horizontal = 4.dp, vertical = 6.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(9.dp)
                                                            .clip(CircleShape)
                                                            .background(WepeEmerald)
                                                    )
                                                    Spacer(Modifier.width(9.dp))
                                                    Text(
                                                        text = if (draft.isResolvingAddress) s.loading else draft.addressLabel,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = ObsidianBlack,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Rounded.Edit,
                                                        contentDescription = null,
                                                        tint = Color(0xFF98A2B3),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                }

                                                Spacer(Modifier.height(8.dp))

                                                OutlinedTextField(
                                                    value = draft.title,
                                                    onValueChange = { viewModel.updateDraftTitle(it) },
                                                    placeholder = {
                                                        Text(
                                                            s.clientIssueTitleHint,
                                                            fontSize = 13.sp,
                                                            color = Color(0xFF98A2B3)
                                                        )
                                                    },
                                                    trailingIcon = {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Search,
                                                            contentDescription = null,
                                                            tint = WepeEmerald,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                    },
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = WepeEmerald,
                                                        unfocusedBorderColor = WepeEmerald.copy(alpha = 0.65f),
                                                        focusedContainerColor = Color.White,
                                                        unfocusedContainerColor = Color.White
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("request_title_input")
                                                )

                                                Spacer(Modifier.height(8.dp))

                                                OutlinedTextField(
                                                    value = draft.description,
                                                    onValueChange = { viewModel.updateDraftDescription(it) },
                                                    placeholder = {
                                                        Text(
                                                            when (s.language) {
                                                                AppLanguage.ARABIC -> "تفاصيل إضافية للحرفي (اختياري)..."
                                                                AppLanguage.FRENCH -> "Détails supplémentaires (optionnel)..."
                                                                AppLanguage.ENGLISH -> "Extra details for the pro (optional)..."
                                                            },
                                                            fontSize = 13.sp,
                                                            color = Color(0xFF98A2B3)
                                                        )
                                                    },
                                                    maxLines = 1,
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = OutlinedTextFieldDefaults.colors(
                                                        focusedBorderColor = WepeEmerald,
                                                        unfocusedBorderColor = WepeHairline,
                                                        focusedContainerColor = Color.White,
                                                        unfocusedContainerColor = Color.White
                                                    ),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .testTag("request_description_input")
                                                )
                                            }
                                        }

                                        if (isDetailsExpanded && lastPastOrder != null) {
                                            Surface(
                                                color = Color.White,
                                                shape = RoundedCornerShape(14.dp),
                                                border = BorderStroke(1.dp, WepeEmerald.copy(alpha = 0.45f)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .clickable { viewModel.prefillDraftFromRequest(lastPastOrder) }
                                                    .testTag("reorder_last_service_chip")
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier
                                                                .size(34.dp)
                                                                .clip(CircleShape)
                                                                .background(WepeEmeraldSoft)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Replay,
                                                                contentDescription = null,
                                                                tint = WepeEmeraldDark,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                        }
                                                        Column {
                                                            Text(
                                                                text = "إعادة طلب: ${lastPastOrder.title}",
                                                                color = ObsidianBlack,
                                                                fontSize = 12.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                            Text(
                                                                text = "${lastPastOrder.categoryName} • ${lastPastOrder.acceptedPrice ?: lastPastOrder.proposedPrice} ${s.currencyDh}",
                                                                color = WepeEmeraldDark,
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        }
                                                    }
                                                    Surface(
                                                        color = WepeEmeraldSoft,
                                                        shape = RoundedCornerShape(8.dp)
                                                    ) {
                                                        Text(
                                                            text = "تكرار",
                                                            color = WepeEmeraldDark,
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        // Compact horizontal service chips — keeps the request card short
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            contentPadding = PaddingValues(horizontal = 2.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            items(HirafiCategories.all, key = { it.id }) { cat ->
                                                val selected = cat.id == draft.selectedCategoryId
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (selected) WepeEmeraldSoft else WepeSoftCard,
                                                    border = BorderStroke(
                                                        width = if (selected) 2.dp else 1.dp,
                                                        color = if (selected) WepeEmerald else WepeHairline
                                                    ),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .clickable { viewModel.selectCategory(cat.id) }
                                                        .testTag("category_${cat.id}")
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = cat.icon,
                                                            contentDescription = cat.localizedName(s),
                                                            tint = if (selected) WepeEmerald else cat.accentColor,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text(
                                                            text = cat.localizedName(s),
                                                            color = if (selected) WepeEmeraldDark else Color(0xFF475467),
                                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
                                                            fontSize = 12.sp,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        if (isDetailsExpanded) {
                                            SmartTriageCarousel(
                                                selectedCategoryId = draft.selectedCategoryId,
                                                currentTitle = draft.title,
                                                onSelectScenario = { scenario ->
                                                    viewModel.updateDraftTitle(scenario.titleAr)
                                                    viewModel.updateDraftDescription(scenario.descriptionAr)
                                                    viewModel.setDraftPrice(scenario.recommendedPriceDh)
                                                    viewModel.toggleUrgent(scenario.isUrgentSuggested)
                                                }
                                            )
                                        }

                                        AnimatedVisibility(visible = isDetailsExpanded) {
                                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    OutlinedButton(
                                                        onClick = {
                                                            photoPickerLauncher.launch(
                                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                            )
                                                        },
                                                        shape = RoundedCornerShape(12.dp),
                                                        border = BorderStroke(1.dp, WepeHairline),
                                                        modifier = Modifier.height(48.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = WepeEmerald, modifier = Modifier.size(18.dp))
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(
                                                            when (s.language) {
                                                                AppLanguage.ARABIC -> if (draft.photoUri == null) "إرفاق صورة" else "تغيير الصورة"
                                                                AppLanguage.FRENCH -> if (draft.photoUri == null) "Ajouter photo" else "Changer"
                                                                AppLanguage.ENGLISH -> if (draft.photoUri == null) "Add Photo" else "Change"
                                                            },
                                                            color = ObsidianBlack,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }

                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            Icons.Rounded.Bolt,
                                                            contentDescription = null,
                                                            tint = UrgentCoral,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text(s.filterUrgent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = ObsidianBlack)
                                                        Spacer(Modifier.width(6.dp))
                                                        Switch(
                                                            checked = draft.isUrgent,
                                                            onCheckedChange = { viewModel.toggleUrgent(it) },
                                                            colors = SwitchDefaults.colors(
                                                                checkedThumbColor = Color.White,
                                                                checkedTrackColor = WepeEmerald
                                                            )
                                                        )
                                                    }
                                                }

                                                if (draft.photoUri != null) {
                                                    AsyncImage(
                                                        model = draft.photoUri,
                                                        contentDescription = "Photo",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .height(100.dp)
                                                            .clip(RoundedCornerShape(14.dp))
                                                    )
                                                }
                                            }
                                        }

                                        PriceProposalBar(
                                            priceDh = draft.proposedPrice,
                                            recommendedMin = selectedCategory.minRecommendedDh,
                                            recommendedMax = selectedCategory.maxRecommendedDh,
                                            onAdjust = { viewModel.adjustDraftPrice(it) },
                                            onSetExact = { viewModel.setDraftPrice(it) }
                                        )
                                    }

                                    // Screen 2 Sticky Payment + Primary Pill CTA + Circular Nearby Browse Button
                                    HorizontalDivider(color = WepeHairline)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = when (s.language) {
                                                AppLanguage.ARABIC -> "طريقة الدفع:"
                                                AppLanguage.FRENCH -> "Paiement:"
                                                AppLanguage.ENGLISH -> "Payment:"
                                            },
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF475467)
                                        )
                                        Spacer(Modifier.weight(1f))
                                        PaymentMethod.entries.forEach { method ->
                                            val isSelected = draft.paymentMethod == method
                                            Surface(
                                                color = if (isSelected) WepeEmeraldSoft else Color.White,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(
                                                    width = if (isSelected) 2.dp else 1.dp,
                                                    color = if (isSelected) WepeEmerald else WepeHairline
                                                ),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable { viewModel.selectPaymentMethod(method) }
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                                ) {
                                                    if (isSelected && method == PaymentMethod.CASH) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Payments,
                                                            contentDescription = null,
                                                            tint = WepeEmeraldDark,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = method.localizedLabel(s),
                                                        fontSize = 11.sp,
                                                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                                        color = if (isSelected) WepeEmeraldDark else Color(0xFF475467)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            onClick = { viewModel.submitServiceRequest() },
                                            enabled = !isSubmittingRequest,
                                            shape = RoundedCornerShape(16.dp),
                                            color = Color.Transparent,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(56.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(WepeEmerald, Color(0xFF00A859), Color(0xFF10B981))
                                                    )
                                                )
                                                .testTag("find_craftsman_button")
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxSize(),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (isSubmittingRequest) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(20.dp),
                                                        color = Color.White,
                                                        strokeWidth = 2.5.dp
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = s.loading,
                                                        color = Color.White,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.ExtraBold
                                                    )
                                                } else {
                                                    Text(
                                                        text = "${s.clientPublishRequest} • ${draft.proposedPrice} ${s.currencyDh}",
                                                        color = Color.White,
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Spacer(Modifier.width(10.dp))
                                                    Icon(
                                                        Icons.Rounded.Search,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
                                        }

                                        val radiusText = if (searchRadiusKm >= 20) s.all else "$searchRadiusKm ${s.unitKm}"
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = WepeSoftCard,
                                            border = BorderStroke(1.dp, WepeHairline),
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .clickable { showCraftsmenSheet = true }
                                                .testTag("browse_nearby_craftsmen_button")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PersonSearch,
                                                    contentDescription = "تصفح ${filteredCraftsmen.size} حرفي ($radiusText)",
                                                    tint = Color(0xFF475467),
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                activeRequest?.status == RequestStatus.SEARCHING -> {
                    val req = activeRequest!!
                    val bestPriceId = sortedOffers.minByOrNull { it.offeredPrice }?.id
                    val fastestId = sortedOffers.minByOrNull { it.etaMinutes }?.id
                    val topRatedId = sortedOffers.maxByOrNull { it.craftsmanRating }?.id

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (sortedOffers.isNotEmpty()) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 310.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(sortedOffers, key = { it.id }) { offer ->
                                    val badge = when (offerSort) {
                                        OfferSortOption.BEST_PRICE -> if (offer.id == bestPriceId) OfferSortOption.BEST_PRICE.localizedLabel(s) else null
                                        OfferSortOption.FASTEST_ETA -> if (offer.id == fastestId) OfferSortOption.FASTEST_ETA.localizedLabel(s) else null
                                        OfferSortOption.TOP_RATED -> if (offer.id == topRatedId) OfferSortOption.TOP_RATED.localizedLabel(s) else null
                                    }
                                    IncomingOfferCard(
                                        offer = offer,
                                        clientProposedPrice = req.proposedPrice,
                                        nowMillis = nowMillis,
                                        onAccept = { viewModel.acceptOffer(offer) },
                                        onDecline = { viewModel.declineOffer(offer.id) },
                                        onCounterOffer = { price -> viewModel.counterOffer(offer, price) },
                                        highlightBadge = badge
                                    )
                                }
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(26.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                SheetDragHandleBar(
                                    isExpanded = isSearchingSheetExpanded,
                                    onToggle = { isSearchingSheetExpanded = !isSearchingSheetExpanded },
                                    onExpandChange = { isSearchingSheetExpanded = it }
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (sortedOffers.isEmpty())
                                                s.statusSearching
                                            else
                                                "${s.clientOffersIncoming} (${sortedOffers.size})",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = ObsidianBlack
                                        )
                                        val radiusLabel = if (searchRadiusKm >= 20) s.all else "$searchRadiusKm ${s.unitKm}"
                                        Text(
                                            text = "${HirafiCategories.byId(req.categoryId).localizedName(s)} • ${req.proposedPrice} ${s.currencyDh} • $radiusLabel",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF667085)
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewModel.cancelActiveRequest() },
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("cancel_searching_button")
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = s.cancel, tint = UrgentCoral)
                                    }
                                }

                                AnimatedVisibility(
                                    visible = isSearchingSheetExpanded,
                                    enter = expandVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeIn(),
                                    exit = shrinkVertically(spring(stiffness = Spring.StiffnessMediumLow)) + fadeOut()
                                ) {
                                    Column {
                                        Spacer(Modifier.height(8.dp))
                                        LazyRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            item {
                                                FilterChip(
                                                    selected = true,
                                                    onClick = { showRealtimeBiddingSheet = true },
                                                    leadingIcon = {
                                                        Icon(
                                                            Icons.Rounded.Gavel,
                                                            contentDescription = null,
                                                            modifier = Modifier.size(15.dp)
                                                        )
                                                    },
                                                    label = {
                                                        Text(
                                                            text = when (s.language) {
                                                                AppLanguage.ARABIC -> "غرفة المزايدة"
                                                                AppLanguage.FRENCH -> "Enchères"
                                                                AppLanguage.ENGLISH -> "Bidding Room"
                                                            },
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = WepeEmerald,
                                                        selectedLabelColor = Color.White,
                                                        selectedLeadingIconColor = Color.White
                                                    ),
                                                    modifier = Modifier.testTag("open_realtime_bidding_sheet")
                                                )
                                            }
                                            if (sortedOffers.size > 1) {
                                                items(OfferSortOption.entries) { sortOpt ->
                                                    FilterChip(
                                                        selected = offerSort == sortOpt,
                                                        onClick = { viewModel.setOfferSort(sortOpt) },
                                                        label = { Text(sortOpt.localizedLabel(s), fontSize = 11.sp) },
                                                        colors = FilterChipDefaults.filterChipColors(
                                                            selectedContainerColor = WepeEmerald,
                                                            selectedLabelColor = Color.White
                                                        ),
                                                        modifier = Modifier.testTag("offer_sort_${sortOpt.name.lowercase()}")
                                                    )
                                                }
                                            }
                                            if (searchRadiusKm < 20) {
                                                val nextRadius = if (searchRadiusKm < 10) 10 else 20
                                                val nextLabel = "+$nextRadius ${s.unitKm}"
                                                item {
                                                    FilterChip(
                                                        selected = false,
                                                        onClick = { viewModel.expandActiveSearchRadius(nextRadius) },
                                                        leadingIcon = {
                                                            Icon(
                                                                Icons.Rounded.NearMe,
                                                                contentDescription = null,
                                                                modifier = Modifier.size(15.dp),
                                                                tint = WepeEmerald
                                                            )
                                                        },
                                                        label = {
                                                            Text(
                                                                nextLabel,
                                                                fontSize = 11.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = WepeEmeraldDark
                                                            )
                                                        },
                                                        modifier = Modifier.testTag("expand_search_radius_button")
                                                    )
                                                }
                                            }
                                        }

                                        Spacer(Modifier.height(10.dp))

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { viewModel.raiseActiveRequestPrice(-10) },
                                                shape = RoundedCornerShape(99.dp),
                                                border = BorderStroke(1.dp, WepeHairline),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            ) {
                                                Text("-10 ${s.currencyDh}", fontWeight = FontWeight.Bold, color = ObsidianBlack)
                                            }
                                            Button(
                                                onClick = { viewModel.raiseActiveRequestPrice(10) },
                                                shape = RoundedCornerShape(99.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = WepeEmerald, contentColor = Color.White),
                                                modifier = Modifier
                                                    .weight(1.3f)
                                                    .height(48.dp)
                                                    .testTag("raise_fare_plus_10")
                                            ) {
                                                Text("+10 ${s.currencyDh}", fontWeight = FontWeight.ExtraBold)
                                            }
                                            Button(
                                                onClick = { viewModel.raiseActiveRequestPrice(20) },
                                                shape = RoundedCornerShape(99.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = WepeEmeraldDark, contentColor = Color.White),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            ) {
                                                Text("+20 ${s.currencyDh}", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                activeRequest != null -> {
                    val req = activeRequest!!
                    ActiveJobSheet(
                        request = req,
                        liveRoute = liveRoute,
                        unreadChatCount = unreadChatCounts[req.id] ?: 0,
                        onCallClick = { phone ->
                            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                            context.startActivity(dialIntent)
                        },
                        onChatClick = { onOpenChat(req.id) },
                        onSafetyClick = onOpenSafety,
                        onAdvanceStatus = { nextStatus -> viewModel.advanceJobStatus(req, nextStatus) },
                        onCancel = { viewModel.cancelActiveRequest(req.id) },
                        onOpenTracking = { showGpsTracking = true }
                    )
                }
            }
        }
    }

    if (showLocationPicker) {
        AlertDialog(
            onDismissRequest = {
                showLocationPicker = false
                viewModel.clearPlaceSearchResults()
            },
            containerColor = Color.White,
            title = { Text("ابحث عن عنوان أو اختر حياً", fontWeight = FontWeight.Bold, color = ObsidianBlack) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("ابحث عن شارع أو حي...") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = WepeEmerald,
                                unfocusedBorderColor = WepeHairline
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { viewModel.searchPlaces(context, searchQuery) }) {
                            Icon(Icons.Rounded.Search, contentDescription = "بحث", tint = WepeEmerald)
                        }
                    }

                    if (isSearchingPlaces) {
                        CircularProgressIndicator(
                            color = WepeEmerald,
                            modifier = Modifier.align(Alignment.CenterHorizontally).size(24.dp)
                        )
                    }

                    if (placeResults.isNotEmpty()) {
                        Text("نتائج البحث:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = WepeEmeraldDark)
                        placeResults.forEach { res ->
                            Surface(
                                color = WepeEmeraldSoft,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, WepeEmerald.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectNeighborhood(res.displayName, res.lat, res.lng)
                                        viewModel.clearPlaceSearchResults()
                                        showLocationPicker = false
                                    }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(10.dp)) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = WepeEmeraldDark)
                                    Spacer(Modifier.width(8.dp))
                                    Text(res.displayName, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = ObsidianBlack)
                                }
                            }
                        }
                        HorizontalDivider(color = WepeHairline)
                    }

                    Text("أحياء مشهورة:", fontSize = 12.sp, color = Color(0xFF667085))
                    MoroccanLocations.neighborhoods.forEach { n ->
                        Surface(
                            color = WepeSoftCard,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectNeighborhood(n.nameAr, n.lat, n.lng)
                                    showLocationPicker = false
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(11.dp)
                            ) {
                                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = WepeEmerald)
                                Spacer(Modifier.width(8.dp))
                                Text(n.nameAr, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = ObsidianBlack)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLocationPicker = false
                        viewModel.clearPlaceSearchResults()
                    }
                ) { Text("إغلاق", color = WepeEmeraldDark, fontWeight = FontWeight.Bold) }
            }
        )
    }

    if (showCraftsmenSheet) {
        NearbyCraftsmenSearchSheet(
            craftsmen = filteredCraftsmen,
            selectedCategoryId = draft.selectedCategoryId,
            searchQuery = craftsmanSearchQuery,
            searchRadiusKm = searchRadiusKm,
            selectedSort = craftsmanSort,
            onlySelectedCategory = onlySelectedCategoryOnMap,
            onlyCloudCraftsmen = onlyCloudCraftsmen,
            cloudCraftsmenCount = cloudCraftsmenCount,
            onSearchQueryChange = { viewModel.updateCraftsmanSearchQuery(it) },
            onSelectRadiusKm = { viewModel.setSearchRadiusKm(it) },
            onSelectSort = { viewModel.setCraftsmanSort(it) },
            onToggleOnlyCategory = { viewModel.toggleOnlyCategoryOnMap(it) },
            onToggleOnlyCloudCraftsmen = { viewModel.toggleOnlyCloudCraftsmen(it) },
            onPreviewCraftsman = { pin ->
                showCraftsmenSheet = false
                viewModel.focusCraftsmanOnMap(pin)
                selectedPinPreview = pin
            },
            onDirectRequestCraftsman = { pin ->
                showCraftsmenSheet = false
                viewModel.requestSpecificCraftsman(pin)
            },
            onDismiss = { showCraftsmenSheet = false }
        )
    }

    selectedPinPreview?.let { pin ->
        LaunchedEffect(pin.id) {
            viewModel.loadCraftsmanPortfolio(pin.id)
        }
        CraftsmanDetailDialog(
            pin = pin,
            portfolioItems = previewedPortfolio,
            onDirectRequest = { target ->
                selectedPinPreview = null
                viewModel.requestSpecificCraftsman(target)
            },
            onSelectSpecialtyOnly = { target ->
                viewModel.selectCategory(target.specialtyId)
                viewModel.setDraftPrice(target.basePriceDh)
                selectedPinPreview = null
            },
            onDismiss = { selectedPinPreview = null }
        )
    }

    val biddingRequest = activeRequest
    if (showRealtimeBiddingSheet && biddingRequest != null && biddingRequest.status == RequestStatus.SEARCHING) {
        RealtimeBiddingBottomSheet(
            viewModel = biddingViewModel,
            request = biddingRequest,
            roleOverride = UserRole.CLIENT,
            onDismiss = { showRealtimeBiddingSheet = false },
            onCompletedOrAccepted = { showRealtimeBiddingSheet = false }
        )
    }

    pendingReview?.let { completedReq ->
        RatingDialog(
            request = completedReq,
            onDismiss = { viewModel.dismissPendingReview() },
            onSubmit = { stars, tags, comment ->
                viewModel.submitReview(completedReq, stars, tags, comment)
            }
        )
    }
}

/**
 * Emerald skeleton shown over the map until Mapbox reports its first loaded frame.
 * Mirrors the real HUD pills so the switch to the live map is not jarring.
 */
@Composable
private fun HirafiMapSkeleton(modifier: Modifier = Modifier) {
    val shimmer = rememberInfiniteTransition(label = "mapSkeleton")
    val sweep by shimmer.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerSweep"
    )

    Box(
        modifier = modifier
            .background(Brush.verticalGradient(listOf(Color(0xFFE7F8EF), Color(0xFFF4F5F7))))
            .testTag("map_skeleton")
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val road = Color.White.copy(alpha = 0.8f)
            drawLine(road, Offset(0f, size.height * 0.30f), Offset(size.width, size.height * 0.34f), strokeWidth = 28f)
            drawLine(road, Offset(0f, size.height * 0.62f), Offset(size.width, size.height * 0.58f), strokeWidth = 34f)
            drawLine(road, Offset(size.width * 0.38f, 0f), Offset(size.width * 0.34f, size.height), strokeWidth = 24f)

            val bandX = size.width * sweep
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.6f), Color.Transparent),
                    start = Offset(bandX - size.width * 0.35f, 0f),
                    end = Offset(bandX + size.width * 0.35f, size.height * 0.45f)
                )
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 56.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MapSkeletonBar(width = 44.dp, height = 44.dp, circle = true)
                MapSkeletonBar(width = 210.dp, height = 44.dp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                MapSkeletonBar(width = 96.dp, height = 26.dp)
                MapSkeletonBar(width = 76.dp, height = 26.dp)
            }
        }
    }
}

@Composable
private fun MapSkeletonBar(width: Dp, height: Dp, circle: Boolean = false) {
    Box(
        modifier = Modifier
            .size(width = width, height = height)
            .clip(if (circle) CircleShape else RoundedCornerShape(percent = 50))
            .background(Color.White.copy(alpha = 0.85f))
    )
}
