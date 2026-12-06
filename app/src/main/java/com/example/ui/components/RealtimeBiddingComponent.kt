package com.example.ui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.BiddingSessionSummary
import com.example.data.model.CraftsmanBidDraft
import com.example.data.model.FairPriceAssessment
import com.example.data.model.JobPriceProposal
import com.example.data.model.OfferSortOption
import com.example.data.model.OfferStatus
import com.example.data.model.RequestStatus
import com.example.data.model.ServiceOffer
import com.example.data.model.ServiceRequest
import com.example.data.model.UserRole
import com.example.ui.i18n.AppLanguage
import com.example.ui.i18n.hirafiStrings
import com.example.ui.i18n.localizedLabel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.StarAmber
import com.example.ui.theme.UrgentCoral
import com.example.ui.theme.VerifiedEmerald
import com.example.ui.theme.VerifiedEmeraldSoft
import com.example.ui.theme.WepeEmerald
import com.example.ui.theme.WepeEmeraldDark
import com.example.ui.theme.WepeEmeraldSoft
import com.example.ui.theme.WepeHairline
import com.example.ui.theme.WepeSoftCard
import com.example.ui.theme.UrgentCoralSoft
import com.example.ui.screens.WalletAcceptGateDialog
import com.example.ui.viewmodel.AcceptGateDialog
import com.example.ui.viewmodel.BiddingUiState
import com.example.ui.viewmodel.RealtimeBiddingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RealtimeBiddingBottomSheet(
    viewModel: RealtimeBiddingViewModel,
    request: ServiceRequest,
    roleOverride: UserRole? = null,
    onDismiss: () -> Unit,
    onCompletedOrAccepted: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        RealtimeBiddingComponent(
            viewModel = viewModel,
            request = request,
            roleOverride = roleOverride,
            onCompletedOrAccepted = onCompletedOrAccepted,
            onDismiss = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        )
    }
}

@Composable
fun RealtimeBiddingComponent(
    viewModel: RealtimeBiddingViewModel,
    request: ServiceRequest,
    modifier: Modifier = Modifier,
    roleOverride: UserRole? = null,
    onCompletedOrAccepted: () -> Unit = {},
    onDismiss: (() -> Unit)? = null
) {
    val s = hirafiStrings()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(request.id) {
        viewModel.bindRequest(request)
    }

    DisposableEffect(request.id) {
        onDispose {
            viewModel.unbindRequest()
        }
    }

    LaunchedEffect(uiState) {
        val active = uiState as? BiddingUiState.Active ?: return@LaunchedEffect
        if (active.request.status != RequestStatus.SEARCHING) {
            onCompletedOrAccepted()
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "live_bidding_pulse")
    val liveDotColor by pulseTransition.animateColor(
        initialValue = WepeEmerald,
        targetValue = Color(0xFF00D962),
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "live_dot"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("realtime_bidding_component"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Live radar header: back + Arabic title + live subtitle + cancel + avatar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = WepeSoftCard,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable { onDismiss?.invoke() }
                        .testTag("close_bidding_sheet_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = s.close,
                            tint = ObsidianBlack,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (s.language) {
                            AppLanguage.ARABIC -> "عروض الحرفيين المتاحة"
                            AppLanguage.FRENCH -> "Offres des artisans disponibles"
                            AppLanguage.ENGLISH -> "Available craftsman offers"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = ObsidianBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(liveDotColor)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = when (s.language) {
                                AppLanguage.ARABIC -> "جاري استقبال العروض..."
                                AppLanguage.FRENCH -> "Réception des offres..."
                                AppLanguage.ENGLISH -> "Receiving offers..."
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = WepeEmeraldDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                val syncing = (uiState as? BiddingUiState.Active)?.isSyncingRealtime == true
                if (onDismiss != null) {
                    Surface(
                        color = UrgentCoralSoft.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onDismiss() }
                            .testTag("cancel_bidding_request_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = UrgentCoral,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = when (s.language) {
                                    AppLanguage.ARABIC -> "إلغاء"
                                    AppLanguage.FRENCH -> "Annuler"
                                    AppLanguage.ENGLISH -> "Cancel"
                                },
                                color = UrgentCoral,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.width(6.dp))
                Surface(
                    color = WepeEmerald,
                    shape = CircleShape,
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (syncing) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Request Brief Card
        Surface(
            color = WepeSoftCard,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, WepeHairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.title,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium,
                        color = ObsidianBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${request.clientName} • ${request.addressLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF667085),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    color = WepeEmerald,
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = "${(uiState as? BiddingUiState.Active)?.request?.proposedPrice ?: request.proposedPrice} ${s.currencyDh}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        val acceptGate by viewModel.acceptGate.collectAsStateWithLifecycle()
        WalletAcceptGateDialog(
            dialog = acceptGate?.let { AcceptGateDialog(gate = it.gate, requestId = it.requestId) },
            onProceed = viewModel::proceedAcceptAfterGate,
            onOpenWallet = viewModel::dismissAcceptGate,
            onDismiss = viewModel::dismissAcceptGate
        )

        when (val state = uiState) {
            is BiddingUiState.Idle, is BiddingUiState.Loading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp)
                ) {
                    CircularProgressIndicator(color = WepeEmerald)
                }
            }

            is BiddingUiState.Error -> {
                Text(
                    text = state.message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            is BiddingUiState.Active -> {
                val effectiveRole = roleOverride ?: state.session.role
                if (effectiveRole == UserRole.CRAFTSMAN) {
                    CraftsmanBidSubmissionView(
                        request = state.request,
                        priceProposal = state.priceProposal,
                        draft = state.bidDraft,
                        myOffer = state.mySubmittedOffer,
                        nowMillis = state.nowMillis,
                        onAdjustPrice = viewModel::adjustDraftPrice,
                        onSetPrice = viewModel::setDraftPrice,
                        onSelectEta = viewModel::setDraftEtaMinutes,
                        onNoteChange = viewModel::updateDraftNote,
                        onSubmitBid = viewModel::submitCraftsmanBid,
                        onAcceptAtClientPrice = viewModel::acceptAtClientPrice,
                        onAcceptCounterOffer = viewModel::acceptCounterOfferAsCraftsman
                    )
                } else {
                    ClientRealtimeOffersView(
                        request = state.request,
                        priceProposal = state.priceProposal,
                        summary = state.summary,
                        offers = state.offers,
                        sortOption = state.sortOption,
                        nowMillis = state.nowMillis,
                        onSelectSort = viewModel::setOfferSort,
                        onAcceptOffer = viewModel::acceptOffer,
                        onDeclineOffer = viewModel::declineOffer,
                        onCounterOffer = viewModel::counterOffer,
                        onAdjustClientPrice = viewModel::adjustClientProposedPrice,
                        onSetClientPrice = viewModel::setClientProposedPrice,
                        onCancel = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun CraftsmanBidSubmissionView(
    request: ServiceRequest,
    priceProposal: JobPriceProposal,
    draft: CraftsmanBidDraft,
    myOffer: ServiceOffer?,
    nowMillis: Long,
    onAdjustPrice: (Int) -> Unit,
    onSetPrice: (Int) -> Unit,
    onSelectEta: (Int) -> Unit,
    onNoteChange: (String) -> Unit,
    onSubmitBid: () -> Unit,
    onAcceptAtClientPrice: () -> Unit,
    onAcceptCounterOffer: (ServiceOffer) -> Unit
) {
    val s = hirafiStrings()
    var showCustomCraftsmanPriceDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (myOffer != null) {
            val remainingSec = ((myOffer.expiresAtMillis - nowMillis) / 1000L).coerceAtLeast(0L)
            val isCountered = myOffer.status == OfferStatus.COUNTERED
            Surface(
                color = if (isCountered) StarAmber.copy(alpha = 0.14f) else WepeEmeraldSoft,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = if (isCountered) 1.5.dp else 1.2.dp,
                        color = if (isCountered) StarAmber else WepeEmerald.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .testTag(if (isCountered) "craftsman_counter_offer_card" else "craftsman_submitted_offer_card")
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when (s.language) {
                                    AppLanguage.ARABIC -> if (isCountered) "عرض مضاد من الزبون: ${myOffer.offeredPrice} ${s.currencyDh}" else "عرضك المرسل حالياً: ${myOffer.offeredPrice} ${s.currencyDh}"
                                    AppLanguage.FRENCH -> if (isCountered) "Contre-offre client : ${myOffer.offeredPrice} ${s.currencyDh}" else "Votre offre envoyée : ${myOffer.offeredPrice} ${s.currencyDh}"
                                    AppLanguage.ENGLISH -> if (isCountered) "Client counter-offer: ${myOffer.offeredPrice} ${s.currencyDh}" else "Your active offer: ${myOffer.offeredPrice} ${s.currencyDh}"
                                },
                                fontWeight = FontWeight.Bold,
                                color = ObsidianBlack,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "${myOffer.status.localizedLabel(s)} • ${myOffer.etaMinutes} ${s.unitMin} • ${remainingSec}s",
                                fontSize = 11.sp,
                                color = WepeEmeraldDark
                            )
                        }
                        Surface(
                            color = WepeEmerald,
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text(
                                text = if (isCountered) s.offerCountered else when (s.language) {
                                    AppLanguage.ARABIC -> "عرضك الخاص"
                                    AppLanguage.FRENCH -> "Votre offre"
                                    AppLanguage.ENGLISH -> "Your Offer"
                                },
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (isCountered) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onAcceptCounterOffer(myOffer) },
                                enabled = !draft.isSubmitting,
                                shape = RoundedCornerShape(99.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = WepeEmerald,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .height(48.dp)
                                    .testTag("accept_client_counter_offer_button")
                            ) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "${s.confirm} (${myOffer.offeredPrice} ${s.currencyDh})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    onSetPrice(priceProposal.clampedPrice(myOffer.offeredPrice + 10))
                                },
                                shape = RoundedCornerShape(99.dp),
                                border = BorderStroke(1.dp, WepeHairline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("counter_back_button")
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = null, tint = ObsidianBlack, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = when (s.language) {
                                        AppLanguage.ARABIC -> "عرض آخر"
                                        AppLanguage.FRENCH -> "Autre offre"
                                        AppLanguage.ENGLISH -> "Counter"
                                    },
                                    color = ObsidianBlack,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Price Stepper Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = WepeSoftCard),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, WepeHairline, RoundedCornerShape(18.dp))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (s.language) {
                            AppLanguage.ARABIC -> "حدّد سعر عرضك المضاد"
                            AppLanguage.FRENCH -> "Fixez votre offre"
                            AppLanguage.ENGLISH -> "Set your bid price"
                        },
                        fontWeight = FontWeight.Bold,
                        color = ObsidianBlack
                    )
                    Text(
                        text = "${s.roleClient}: ${request.proposedPrice} ${s.currencyDh}",
                        fontSize = 12.sp,
                        color = WepeEmeraldDark,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onAdjustPrice(-10) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, WepeHairline),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = ObsidianBlack),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bidding_minus_10")
                    ) {
                        Icon(Icons.Rounded.Remove, contentDescription = "-10", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("10", fontWeight = FontWeight.Bold)
                    }

                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.6.dp, WepeEmerald),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { showCustomCraftsmanPriceDialog = true }
                            .testTag("craftsman_price_display_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        ) {
                            Text(
                                text = "${draft.offeredPrice} ${s.currencyDh}",
                                color = ObsidianBlack,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = s.save,
                                tint = WepeEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { onAdjustPrice(10) },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, WepeHairline),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = ObsidianBlack),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("bidding_plus_10")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "+10", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("10", fontWeight = FontWeight.Bold)
                    }
                }

                val bidProposal = priceProposal.copy(proposedPriceDh = draft.offeredPrice)
                FairPriceIndicatorPill(priceProposal = bidProposal)

                // Quick Price Presets
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val presets = listOf(
                        request.proposedPrice to "${s.roleClient} (${request.proposedPrice})",
                        (request.proposedPrice + 15) to "+15 ${s.currencyDh}",
                        (request.proposedPrice + 30) to "+30 ${s.currencyDh}",
                        (request.proposedPrice + 50) to "+50 ${s.currencyDh}"
                    )
                    items(presets) { (price, label) ->
                        FilterChip(
                            selected = draft.offeredPrice == price,
                            onClick = { onSetPrice(price) },
                            label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = WepeEmeraldSoft,
                                selectedLabelColor = WepeEmeraldDark
                            )
                        )
                    }
                }
            }
        }

        // ETA Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Schedule,
                contentDescription = null,
                tint = WepeEmerald,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = when (s.language) {
                    AppLanguage.ARABIC -> "وقت الوصول:"
                    AppLanguage.FRENCH -> "Arrivée :"
                    AppLanguage.ENGLISH -> "ETA:"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = ObsidianBlack
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf(5, 10, 15, 20, 30)) { mins ->
                    FilterChip(
                        selected = draft.etaMinutes == mins,
                        onClick = { onSelectEta(mins) },
                        label = { Text("$mins ${s.unitMin}", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = WepeEmerald,
                            selectedLabelColor = Color.White
                        ),
                        modifier = Modifier.testTag("eta_chip_$mins")
                    )
                }
            }
        }

        OutlinedTextField(
            value = draft.note,
            onValueChange = onNoteChange,
            label = {
                Text(
                    when (s.language) {
                        AppLanguage.ARABIC -> "ملاحظة أو تفاصيل للزبون (اختياري)"
                        AppLanguage.FRENCH -> "Note pour le client (optionnel)"
                        AppLanguage.ENGLISH -> "Note for client (optional)"
                    }
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = WepeEmerald,
                unfocusedBorderColor = WepeHairline
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("craftsman_bid_note_input")
        )

        Button(
            onClick = onSubmitBid,
            enabled = !draft.isSubmitting,
            shape = RoundedCornerShape(99.dp),
            colors = ButtonDefaults.buttonColors(containerColor = WepeEmerald, contentColor = Color.White),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_craftsman_bid_button")
        ) {
            Icon(Icons.Rounded.Bolt, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (draft.isSubmitting) s.loading else "${s.craftsmanSendOffer} (${draft.offeredPrice} ${s.currencyDh})",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        OutlinedButton(
            onClick = onAcceptAtClientPrice,
            enabled = !draft.isSubmitting,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("bidding_accept_client_price_button")
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = VerifiedEmerald, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            val acceptNowLabel = when (s.language) {
                AppLanguage.ARABIC -> "قبول فوري بسعر الزبون"
                AppLanguage.FRENCH -> "Accepter au prix client"
                AppLanguage.ENGLISH -> "Accept at client price"
            }
            Text(
                text = "$acceptNowLabel (${request.proposedPrice} ${s.currencyDh})",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }

    if (showCustomCraftsmanPriceDialog) {
        CustomPriceInputDialog(
            title = s.craftsmanSendOffer,
            initialPrice = draft.offeredPrice,
            onDismiss = { showCustomCraftsmanPriceDialog = false },
            onConfirm = { newPrice ->
                onSetPrice(newPrice)
                showCustomCraftsmanPriceDialog = false
            }
        )
    }
}

@Composable
private fun ClientRealtimeOffersView(
    request: ServiceRequest,
    priceProposal: JobPriceProposal,
    summary: BiddingSessionSummary,
    offers: List<ServiceOffer>,
    sortOption: OfferSortOption,
    nowMillis: Long,
    onSelectSort: (OfferSortOption) -> Unit,
    onAcceptOffer: (ServiceOffer) -> Unit,
    onDeclineOffer: (String) -> Unit,
    onCounterOffer: (ServiceOffer, Int) -> Unit,
    onAdjustClientPrice: (Int) -> Unit,
    onSetClientPrice: (Int) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    val s = hirafiStrings()
    var showCustomClientPriceDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LiveOffersMapHero(
            connectedCount = offers.size,
            addressLabel = request.addressLabel
        )

        ClientRequestSummaryCard(request = request, nowMillis = nowMillis)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = when (s.language) {
                        AppLanguage.ARABIC -> "العروض الواردة"
                        AppLanguage.FRENCH -> "Offres reçues"
                        AppLanguage.ENGLISH -> "Incoming offers"
                    },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = ObsidianBlack
                )
                Spacer(Modifier.width(6.dp))
                Surface(color = WepeEmerald, shape = RoundedCornerShape(99.dp)) {
                    Text(
                        text = "${offers.size}",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 1.dp)
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = null,
                    tint = WepeEmeraldDark,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = when (s.language) {
                        AppLanguage.ARABIC -> "بحث مستمر"
                        AppLanguage.FRENCH -> "Recherche continue"
                        AppLanguage.ENGLISH -> "Live search"
                    },
                    color = Color(0xFF667085),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (offers.size > 1) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(OfferSortOption.entries) { opt ->
                    val selected = sortOption == opt
                    Surface(
                        shape = RoundedCornerShape(99.dp),
                        color = if (selected) Color(0xFF006E2E) else Color.White,
                        border = if (selected) null else BorderStroke(1.dp, WepeHairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .clickable { onSelectSort(opt) }
                            .testTag("bidding_sort_${opt.name.lowercase()}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text(
                                text = opt.localizedLabel(s),
                                color = if (selected) Color.White else ObsidianBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        if (offers.isEmpty()) {
            Surface(
                color = WepeSoftCard,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = WepeEmerald,
                        modifier = Modifier.size(36.dp)
                    )
                    Text(
                        text = when (s.language) {
                            AppLanguage.ARABIC -> "في انتظار عروض الحرفيين المباشرة..."
                            AppLanguage.FRENCH -> "En attente des offres en direct..."
                            AppLanguage.ENGLISH -> "Waiting for live craftsman offers..."
                        },
                        fontWeight = FontWeight.Bold,
                        color = ObsidianBlack,
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = when (s.language) {
                            AppLanguage.ARABIC -> "ستظهر العروض فور وصولها ويمكنك قبولها أو إرسال عرض مضاد."
                            AppLanguage.FRENCH -> "Les offres apparaîtront ici dès leur réception."
                            AppLanguage.ENGLISH -> "Offers appear immediately so you can accept or counter."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF667085)
                    )
                }
            }
        } else {
            val bestPriceId = offers.minByOrNull { it.offeredPrice }?.id
            val fastestId = offers.minByOrNull { it.etaMinutes }?.id
            val topRatedId = offers.maxByOrNull { it.craftsmanRating }?.id

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(offers, key = { it.id }) { offer ->
                    val badge = when (sortOption) {
                        OfferSortOption.BEST_PRICE -> if (offer.id == bestPriceId) OfferSortOption.BEST_PRICE.localizedLabel(s) else null
                        OfferSortOption.FASTEST_ETA -> if (offer.id == fastestId) OfferSortOption.FASTEST_ETA.localizedLabel(s) else null
                        OfferSortOption.TOP_RATED -> if (offer.id == topRatedId) OfferSortOption.TOP_RATED.localizedLabel(s) else null
                    }
                    IncomingOfferCard(
                        offer = offer,
                        clientProposedPrice = request.proposedPrice,
                        nowMillis = nowMillis,
                        onAccept = { onAcceptOffer(offer) },
                        onDecline = { onDeclineOffer(offer.id) },
                        onCounterOffer = { price -> onCounterOffer(offer, price) },
                        highlightBadge = badge
                    )
                }
            }
        }

        ClientOfferFooterBar(
            currentPrice = request.proposedPrice,
            onEditPrice = { showCustomClientPriceDialog = true },
            onRaisePrice = {
                val bump = (request.proposedPrice * 0.10f).roundToInt().coerceAtLeast(10)
                onSetClientPrice(request.proposedPrice + bump)
            },
            onCancel = onCancel
        )
    }

    if (showCustomClientPriceDialog) {
        CustomPriceInputDialog(
            title = s.clientYourProposedPrice,
            initialPrice = request.proposedPrice,
            onDismiss = { showCustomClientPriceDialog = false },
            onConfirm = { newPrice ->
                onSetClientPrice(newPrice)
                showCustomClientPriceDialog = false
            }
        )
    }
}

@Composable
private fun LiveOffersMapHero(
    connectedCount: Int,
    addressLabel: String
) {
    val s = hirafiStrings()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(132.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFF8FBF8), Color(0xFFE7F2E9))))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawLine(
                color = Color(0xFFD7E3D9),
                start = Offset(0f, h * 0.74f),
                end = Offset(w, h * 0.26f),
                strokeWidth = h * 0.13f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFE3EDE5),
                start = Offset(0f, h * 0.16f),
                end = Offset(w, h * 0.96f),
                strokeWidth = h * 0.07f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFE7F0E9),
                start = Offset(w * 0.62f, 0f),
                end = Offset(w * 0.22f, h),
                strokeWidth = h * 0.05f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFE7F0E9),
                start = Offset(w * 0.88f, 0f),
                end = Offset(w * 0.98f, h),
                strokeWidth = h * 0.04f,
                cap = StrokeCap.Round
            )
            drawCircle(color = Color(0xFFDCF0DE), radius = h * 0.46f, center = Offset(w * 0.12f, h * 0.08f))
            drawCircle(color = Color(0xFFD8EFDC), radius = h * 0.30f, center = Offset(w * 0.95f, h * 0.94f))
            drawCircle(color = WepeEmerald.copy(alpha = 0.10f), radius = h * 0.62f, center = Offset(w / 2f, h / 2f))
            drawCircle(color = WepeEmerald.copy(alpha = 0.13f), radius = h * 0.36f, center = Offset(w / 2f, h / 2f))
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0xFF006E2E))
                .border(3.dp, Color.White, CircleShape)
        ) {
            Icon(
                imageVector = Icons.Rounded.Navigation,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }

        Surface(
            color = Color.White.copy(alpha = 0.96f),
            shape = RoundedCornerShape(99.dp),
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .widthIn(max = 168.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Place,
                    contentDescription = null,
                    tint = WepeEmerald,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = addressLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianBlack,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Surface(
            color = Color.White.copy(alpha = 0.96f),
            shape = RoundedCornerShape(99.dp),
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
            ) {
                repeat(3) { index ->
                    if (index > 0) Spacer(Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(WepeEmerald)
                    )
                }
                Spacer(Modifier.width(5.dp))
                Text(
                    text = when (s.language) {
                        AppLanguage.ARABIC -> "$connectedCount متاحين متصلين"
                        AppLanguage.FRENCH -> "$connectedCount pros en ligne"
                        AppLanguage.ENGLISH -> "$connectedCount pros online"
                    },
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ObsidianBlack,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ClientRequestSummaryCard(
    request: ServiceRequest,
    nowMillis: Long = System.currentTimeMillis()
) {
    val s = hirafiStrings()
    val agoMinutes = ((nowMillis - request.createdAtMillis) / 60_000L).coerceAtLeast(0L)
    val agoLabel = when {
        agoMinutes < 1L -> when (s.language) {
            AppLanguage.ARABIC -> "الآن"
            AppLanguage.FRENCH -> "À l'instant"
            AppLanguage.ENGLISH -> "Just now"
        }
        agoMinutes < 60L -> when (s.language) {
            AppLanguage.ARABIC -> "منذ $agoMinutes دقيقة"
            AppLanguage.FRENCH -> "Il y a $agoMinutes min"
            AppLanguage.ENGLISH -> "$agoMinutes min ago"
        }
        else -> when (s.language) {
            AppLanguage.ARABIC -> "منذ ${agoMinutes / 60L} ساعة"
            AppLanguage.FRENCH -> "Il y a ${agoMinutes / 60L} h"
            AppLanguage.ENGLISH -> "${agoMinutes / 60L} h ago"
        }
    }

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, WepeHairline),
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Surface(color = WepeEmeraldSoft, shape = RoundedCornerShape(12.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Handyman,
                        contentDescription = null,
                        tint = WepeEmeraldDark,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = request.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ObsidianBlack,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${request.categoryName} • ${request.description}",
                        fontSize = 10.sp,
                        color = Color(0xFF667085),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = WepeEmeraldDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${request.proposedPrice} ${s.currencyDh}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = WepeEmeraldDark
                    )
                }
                Surface(color = WepeSoftCard, shape = RoundedCornerShape(99.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = Color(0xFF667085),
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = agoLabel,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF667085)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ClientOfferFooterBar(
    currentPrice: Int,
    onEditPrice: () -> Unit,
    onRaisePrice: () -> Unit,
    onCancel: (() -> Unit)?
) {
    val s = hirafiStrings()
    val bump = (currentPrice * 0.10f).roundToInt().coerceAtLeast(10)

    Surface(
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, WepeHairline),
        shadowElevation = 6.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (s.language) {
                        AppLanguage.ARABIC -> "عرضك الحالي"
                        AppLanguage.FRENCH -> "Votre offre"
                        AppLanguage.ENGLISH -> "Your offer"
                    },
                    fontSize = 10.sp,
                    color = Color(0xFF667085),
                    fontWeight = FontWeight.SemiBold
                )
                Surface(
                    color = WepeSoftCard,
                    shape = RoundedCornerShape(99.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .clickable { onEditPrice() }
                        .testTag("bidding_client_price_pill")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "$currentPrice ${s.currencyDh}",
                            color = ObsidianBlack,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = s.clientYourProposedPrice,
                            tint = WepeEmerald,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onCancel != null) {
                    Surface(
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.4.dp, UrgentCoral),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .height(50.dp)
                            .clickable { onCancel() }
                            .testTag("cancel_offer_footer_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = UrgentCoral,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = when (s.language) {
                                    AppLanguage.ARABIC -> "إلغاء العرض"
                                    AppLanguage.FRENCH -> "Annuler"
                                    AppLanguage.ENGLISH -> "Cancel"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = UrgentCoral,
                                maxLines = 1
                            )
                        }
                    }
                }

                Button(
                    onClick = onRaisePrice,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WepeEmerald, contentColor = Color.White),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("bidding_client_raise_price")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = when (s.language) {
                            AppLanguage.ARABIC -> "زيادة العرض (+$bump ${s.currencyDh})"
                            AppLanguage.FRENCH -> "Augmenter (+$bump ${s.currencyDh})"
                            AppLanguage.ENGLISH -> "Raise (+$bump ${s.currencyDh})"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun FairPriceIndicatorPill(
    priceProposal: JobPriceProposal,
    modifier: Modifier = Modifier
) {
    val s = hirafiStrings()
    val assessment = priceProposal.assessFairness()
    val (bg, fg) = when (assessment) {
        FairPriceAssessment.LOW -> UrgentCoral.copy(alpha = 0.12f) to UrgentCoral
        FairPriceAssessment.FAIR -> VerifiedEmeraldSoft to WepeEmeraldDark
        FairPriceAssessment.GENEROUS -> WepeEmeraldSoft to WepeEmeraldDark
    }

    val assessmentLabel = when (s.language) {
        AppLanguage.ARABIC -> "${assessment.labelAr} • ${assessment.hintAr}"
        AppLanguage.FRENCH -> when (assessment) {
            FairPriceAssessment.LOW -> "Prix bas • Augmentez pour plus d'offres"
            FairPriceAssessment.FAIR -> "Prix équitable • Bon taux d'acceptation"
            FairPriceAssessment.GENEROUS -> "Prix attractif • Réponse rapide"
        }
        AppLanguage.ENGLISH -> when (assessment) {
            FairPriceAssessment.LOW -> "Low offer • Raise price for faster bids"
            FairPriceAssessment.FAIR -> "Fair price • Balanced market range"
            FairPriceAssessment.GENEROUS -> "Great offer • Fast craftsman response"
        }
    }
    val marketPrefix = when (s.language) {
        AppLanguage.ARABIC -> "السوق"
        AppLanguage.FRENCH -> "Marché"
        AppLanguage.ENGLISH -> "Market"
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("fair_price_indicator")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = assessmentLabel,
                color = fg,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "$marketPrefix: ${priceProposal.recommendedMinDh}–${priceProposal.recommendedMaxDh} ${s.currencyDh}",
                color = fg.copy(alpha = 0.85f),
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun BiddingSessionSummaryStrip(
    summary: BiddingSessionSummary,
    modifier: Modifier = Modifier
) {
    val s = hirafiStrings()
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("bidding_session_summary_strip")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val offersWord = when (s.language) {
                AppLanguage.ARABIC -> "${summary.activeOfferCount} عروض متاحة"
                AppLanguage.FRENCH -> "${summary.activeOfferCount} offres"
                AppLanguage.ENGLISH -> "${summary.activeOfferCount} offers"
            }
            Text(
                text = offersWord,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            summary.lowestPriceDh?.let { lowest ->
                Text(
                    text = "${s.sortLowestPrice}: $lowest ${s.currencyDh}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = VerifiedEmerald
                )
            }
            summary.fastestEtaMinutes?.let { fastest ->
                Text(
                    text = "${s.sortFastestEta}: $fastest ${s.unitMin}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CustomPriceInputDialog(
    title: String,
    initialPrice: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    val s = hirafiStrings()
    var input by remember { mutableStateOf(initialPrice.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = { Text(title, fontWeight = FontWeight.Bold, color = ObsidianBlack) },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { if (it.all { ch -> ch.isDigit() }) input = it },
                label = { Text("${s.clientYourProposedPrice} (${s.currencyDh})") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = WepeEmerald,
                    unfocusedBorderColor = WepeHairline
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("custom_price_input_field")
            )
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = input.toIntOrNull()
                    if (parsed != null) {
                        onConfirm(parsed)
                    } else {
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(99.dp),
                colors = ButtonDefaults.buttonColors(containerColor = WepeEmerald, contentColor = Color.White),
                modifier = Modifier.testTag("confirm_custom_price_button")
            ) {
                Text(s.confirm, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(s.cancel, color = Color(0xFF475467)) }
        }
    )
}

