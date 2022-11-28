package com.intermarche.moninter.ui.offers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.TabRow
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TabRowDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.google.accompanist.pager.ExperimentalPagerApi
import com.google.accompanist.pager.HorizontalPager
import com.google.accompanist.pager.PagerState
import com.google.accompanist.pager.pagerTabIndicatorOffset
import com.google.accompanist.pager.rememberPagerState
import com.intermarche.moninter.R
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.management.discount.AccountAdvantagesPlaceholderActivityCompose
import com.intermarche.moninter.ui.account.management.smartconso.questions.ALPHA_DISABLED
import com.intermarche.moninter.ui.account.management.smartconso.questions.ALPHA_ENABLED
import com.intermarche.moninter.ui.designsystem.ItmTab
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey50
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey500
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.primary
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.shadeBlack90
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextDisplay
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateFromModel
import com.intermarche.moninter.ui.designsystem.organisms.EmptyStateModel
import com.intermarche.moninter.ui.designsystem.organisms.ErrorState
import com.intermarche.moninter.ui.designsystem.utils.OnBottomReached
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource
import com.intermarche.moninter.ui.utils.CollectMessagesForGenericSnackbar
import com.intermarche.moninter.ui.utils.ItmSnackbarHost
import kotlinx.coroutines.launch

const val DashStrokeOffset = 10f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomOffersScreen(
    viewModel: CustomOffersViewModel,
    listenerCustomOffers: (action: CustomOffersAction) -> Unit,
    listenerTracking: (action: CustomOffersTracking) -> Unit
) {
    val customOffersState = viewModel.customOffers.collectAsState()
    val favCustomOffersState = viewModel.customFavOffers.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        modifier = Modifier,
        snackbarHost = { ItmSnackbarHost(snackbarHostState) }

    ) {
        CollectMessagesForGenericSnackbar(viewModel.wordingFeedback, snackbarHostState)
        CustomOffersPager(
            customOffersState.value,
            favCustomOffersState.value,
            listenerCustomOffers,
            listenerTracking
        )
    }
}

@OptIn(ExperimentalPagerApi::class)
@Composable
fun CustomOffersPager(
    offers: State<CustomOffersUIData>,
    favOffers: State<CustomOffersUIData>,
    listenerCustomOffers: (action: CustomOffersAction) -> Unit,
    listenerTracking: (action: CustomOffersTracking) -> Unit
) {
    val pages = arrayListOf(
        stringResource(
            id = R.string.custom_offers_tab_all,
            (offers as? State.Success)?.data?.maxNbOffers ?: 0
        ),
        stringResource(
            id = R.string.custom_offers_tab_fav,
            (favOffers as? State.Success)?.data?.maxNbOffers ?: 0
        )
    )

    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState()

    TrackOffersContent(offers, favOffers, listenerTracking, pagerState)
    Column {
        TabRow(
            selectedTabIndex = pagerState.currentPage,
            backgroundColor = white,
            contentColor = primary,
            indicator = { tabPositions ->
                TabRowDefaults.Indicator(
                    Modifier.pagerTabIndicatorOffset(pagerState, tabPositions)
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            pages.forEachIndexed { index, title ->
                ItmTab(
                    text = title,
                    selected = pagerState.currentPage == index,
                    onClick = {
                        scope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    }
                )
            }
        }
        HorizontalPager(
            count = pages.size,
            state = pagerState
        ) { page ->
            when (page) {
                0 -> {
                    when (offers) {
                        is State.Success -> {
                            CustomOffersList(offers.data, listenerCustomOffers)
                        }
                        is State.Loading -> ItmLoaderLarge()
                        is State.Error -> ErrorState(
                            onClickPrimaryAction = {
                                listenerCustomOffers.invoke(
                                    CustomOffersAction.RetryOffers
                                )
                            },
                            throwable = offers.throwable
                        )
                    }
                }
                1 -> {
                    when (favOffers) {
                        is State.Success -> {
                            CustomOffersFavoriteList(favOffers.data, listenerCustomOffers)
                        }
                        is State.Loading -> ItmLoaderLarge()
                        is State.Error -> ErrorState(
                            onClickPrimaryAction = {
                                listenerCustomOffers.invoke(
                                    CustomOffersAction.RetryFavOffers
                                )
                            },
                            throwable = favOffers.throwable
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalPagerApi::class)
@Composable
fun TrackOffersContent(
    offers: State<CustomOffersUIData>,
    favOffers: State<CustomOffersUIData>,
    listenerTracking: (action: CustomOffersTracking) -> Unit,
    pagerState: PagerState
) {
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collect { page ->
            val trackingType = if (page == 0) {
                (offers as? State.Success)?.data?.listOffers?.let {
                    if (it.isNotEmpty()) {
                        CustomOffersTracking.AllOffers
                    } else {
                        CustomOffersTracking.NoOffers
                    }
                }
            } else {
                (favOffers as? State.Success)?.data?.listOffers?.let {
                    if (it.isNotEmpty()) {
                        CustomOffersTracking.FavOffers
                    } else {
                        CustomOffersTracking.NoFavOffers
                    }
                }
            }
            trackingType?.let {
                listenerTracking.invoke(it)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CustomOffersList(
    offers: CustomOffersUIData,
    listenerCustomOffers: (action: CustomOffersAction) -> Unit
) {
    val listState = rememberLazyListState()
    if (offers.listOffers.isNotEmpty()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(grey50)
        ) {
            stickyHeader {
                HeaderCustomOffer(true)
            }
            items(offers.listOffers) { item ->
                CustomOfferCell(item, listenerCustomOffers)
            }
        }
        listState.OnBottomReached {
            listenerCustomOffers.invoke(CustomOffersAction.SeenLastOffer)
        }
    } else {
        if (FeatureFlippingConfig.isMatEnVacancesEnabled()) {
            AccountAdvantagesPlaceholderActivityCompose(offers, {
                listenerCustomOffers.invoke(CustomOffersAction.ChangedPrefs)
            }, {
                listenerCustomOffers.invoke(CustomOffersAction.SeePromotions)
            })
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                val redirectWording =
                    if (offers.onlineStore) R.string.custom_offers_empty_cta_message else null
                EmptyStateFromModel(
                    EmptyStateModel(
                        titleRes = R.string.custom_offers_empty_title,
                        descRes = R.string.custom_offers_empty_message,
                        imageRef = R.drawable.ic_custom_offers_empty,
                        primaryActionLabelRes = redirectWording,
                        primaryAction = {
                            listenerCustomOffers.invoke(
                                CustomOffersAction.SeePromotions
                            )
                        }
                    )
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CustomOffersFavoriteList(
    offers: CustomOffersUIData,
    listenerCustomOffers: (action: CustomOffersAction) -> Unit
) {
    val listState = rememberLazyListState()
    if (offers.listOffers.isNotEmpty()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(grey50)
        ) {
            stickyHeader {
                HeaderCustomOffer(true)
            }
            items(offers.listOffers) { item ->
                CustomOfferCell(item, listenerCustomOffers)
            }
        }
        listState.OnBottomReached {
            listenerCustomOffers.invoke(CustomOffersAction.SeenLastFavOffer)
        }
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            EmptyStateFromModel(
                EmptyStateModel(
                    titleRes = R.string.custom_offers_fav_empty_title,
                    descRes = R.string.custom_offers_fav_empty_message,
                    imageRef = R.drawable.ic_custom_offers_empty
                )
            )
        }
    }
}

@Composable
fun HeaderCustomOffer(warning: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(white)
            .padding(vertical = 8.dp, horizontal = 24.dp)
    ) {
        TextContentSB(
            labelString = stringResource(
                if (warning) R.string.custom_offers_store_warning_uses
                else R.string.custom_offers_store_warning
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun CustomOfferCell(
    offer: CustomOfferUIData,
    listenerCustomOffers: (action: CustomOffersAction) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(144.dp)
            .padding(horizontal = 12.dp, vertical = 16.dp)
            .clickable {
                if (offer.isAvailable()) {
                    listenerCustomOffers.invoke(CustomOffersAction.ClickOffer(offer))
                }
            }
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .width(116.dp)
                .fillMaxHeight()
        ) {
            Column(
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
            ) {
                if (offer.availabilityType != CustomOfferUnavailabilityType.AVAILABLE) {
                    TextContentSB(
                        labelRes = R.string.custom_offers_offers_remaining_uses_max_reached,
                        textAlign = TextAlign.Center,
                        color = grey500,
                        modifier = Modifier.width(64.dp)
                    )
                } else {
                    TextDisplay(
                        labelString = stringResource(
                            id = offer.discountValue.second,
                            offer.discountValue.first
                        ),
                        color = if (offer.isAvailable()) primary else grey500,
                        textAlign = TextAlign.Center
                    )
                    val discountType = when {
                        offer.freeBundleQty > 0 -> {
                            quantityStringResource(offer.discountType, offer.freeBundleQty)
                        }
                        offer.discountQuantity > 1 -> {
                            stringResource(id = offer.discountType, offer.discountQuantity)
                        }
                        else -> {
                            stringResource(id = offer.discountType)
                        }
                    }
                    TextContentSB(
                        labelString = discountType.uppercase(),
                        textAlign = TextAlign.Center,
                        color = if (offer.isAvailable()) Color.Unspecified else grey500,
                    )
                }
            }
        }
        val stroke = Stroke(
            width = 0.5f,
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(
                    DashStrokeOffset,
                    DashStrokeOffset
                ),
                0f
            )
        )
        Canvas(
            Modifier
                .width(1.dp)
                .fillMaxHeight()
                .padding(vertical = 16.dp)
        ) {
            drawRoundRect(color = shadeBlack90, style = stroke)
        }
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .width(48.dp)
                        .height(80.dp)
                        .alpha(if (offer.isAvailable()) ALPHA_ENABLED else ALPHA_DISABLED)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LoadImage(
                        imageUrl = offer.image,
                        placeHolder = R.drawable.bg_product_placeholder,
                        error = R.drawable.ic_product_error,
                        modifier = Modifier.width(48.dp),
                        previewPlaceHolder = R.drawable.ic_product_error
                    )
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .padding(start = 8.dp, end = 8.dp, top = 8.dp)
                ) {
                    ConstraintLayout(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    ) {
                        val (imgRef, textRef) = createRefs()
                        TextContentLB(
                            labelString = offer.title,
                            color = if (offer.isAvailable()) ItmColors.defaultTextColor else grey500,
                            modifier = Modifier.constrainAs(textRef) {
                                top.linkTo(parent.top)
                                start.linkTo(parent.start)
                                end.linkTo(imgRef.start)
                                width = Dimension.fillToConstraints
                            }
                        )
                        if (offer.availabilityType == CustomOfferUnavailabilityType.AVAILABLE) {
                            val favIcon = if (offer.favorite) R.drawable.ic_offers_fav_on
                            else R.drawable.ic_offers_fav
                            Image(
                                painter = painterResource(id = favIcon),
                                contentDescription = null,
                                modifier = Modifier
                                    .clickable {
                                        listenerCustomOffers.invoke(
                                            CustomOffersAction.ClickFavorite(offer)
                                        )
                                    }
                                    .constrainAs(imgRef) {
                                        top.linkTo(parent.top)
                                        end.linkTo(parent.end)
                                    }
                            )
                        }
                    }
                    if (!offer.isAvailable()) {
                        val value = if (offer.maxUsesReachedDate != null) {
                            stringResource(
                                R.string.custom_offers_offers_all_uses_max_reached,
                                offer.maxUsesReachedDate
                            )
                        } else {
                            stringResource(R.string.custom_offers_offers_uses_max_reached)
                        }
                        TextContentSR(value, color = grey500)
                    } else {
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_offers_ticket),
                                contentDescription = null,
                                modifier = Modifier
                                    .size(16.dp)
                            )
                            TextContentSR(
                                labelString = stringResource(
                                    id = R.string.custom_offers_offers_remaining,
                                    offer.offersRemaining,
                                    offer.maxAvailableOffers
                                ),
                                modifier = Modifier.padding(start = 8.dp),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        TextContentSB(
                            labelString = quantityStringResource(
                                id = R.plurals.custom_offers_products_offers,
                                offer.totalProducts,
                                offer.totalProducts
                            ),
                            color = primary,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, end = 12.dp)
                        )
                    }
                }
            }
        }
    }
}
