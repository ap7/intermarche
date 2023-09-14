package com.intermarche.moninter.ui.home.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.core.analytics.SCREEN_IMPRESSION_BLOC_HOME_ORDER_CARD
import com.intermarche.moninter.core.analytics.SCREEN_IMPRESSION_BLOC_HOME_STORE_CARD
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.tools.analytics.LocalTagManager
import com.intermarche.moninter.tools.analytics.impression
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.utils.DP_16
import com.intermarche.moninter.ui.home.HomeLoyaltyUiData
import com.intermarche.moninter.ui.home.HomeUiState
import com.intermarche.moninter.ui.home.view.bloc.HomeLoyaltyAndReceiptBlocCompose
import com.intermarche.moninter.ui.home.view.bloc.HomeLoyaltyPortugalBlocCompose
import com.intermarche.moninter.ui.home.view.bloc.HomePromotionItemAction
import com.intermarche.moninter.ui.home.view.bloc.HomePromotionProspectusSliderBlocCompose
import kotlinx.coroutines.flow.StateFlow

val HOME_HORIZONTAL_PADDING = 16.dp
private val HOME_GRADIENT_BG_OVERLAY_SIZE = 128.dp

@Composable
fun StoreAndLastOrderCompose(
    modifier: Modifier = Modifier,
    state: StateFlow<HomeUiState>,
    onOrderClick: (OrderPlaced) -> Unit,
    onClickStoreDetails: () -> Unit,
    onClickChangeStore: () -> Unit,
    onClickTimeSlots: () -> Unit,
    onPortugalLoyaltyClicked: (hasValidLoyaltyCard: Boolean) -> Unit,
    onLoyaltyBlockClicked: (HomeLoyaltyUiData) -> Unit,
    onReceiptClick: () -> Unit = {},
    onItemClicked: (HomePromotionItemAction) -> Unit = { _ -> },
) {
    val currentState = state.collectAsStateWithLifecycle()
    val tagManager = LocalTagManager.current
    currentState.value.run {
        MonInterTheme {
            Column(
                modifier = modifier
                    .fillMaxWidth()
                    .background(ItmColors.blueGrey)
                    .drawWithCache {
                        val gradientHeight = HOME_GRADIENT_BG_OVERLAY_SIZE.toPx()
                        val gradient = Brush.verticalGradient(
                            colors = listOf(ItmColors.white, Color.Transparent),
                            endY = gradientHeight,
                        )
                        onDrawBehind {
                            drawRect(
                                brush = gradient,
                                size = Size(
                                    width = size.width,
                                    height = gradientHeight,
                                ),
                            )
                        }
                    }
                    .padding(vertical = DP_16),
                verticalArrangement = Arrangement.spacedBy(HOME_HORIZONTAL_PADDING),
            ) {
                // Welcome message
                val welcomeMessage =
                    "${stringResource(headerState.messagePrefixRes)} ${headerState.userName}".trim()
                Text(
                    style = ItmTextStyles.subtitleR,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = HOME_HORIZONTAL_PADDING),
                    text = welcomeMessage,
                    textAlign = TextAlign.Center,
                )
                // Last Order
                orderInfo?.let {
                    LastOrderSection(
                        modifier = Modifier
                            .padding(horizontal = HOME_HORIZONTAL_PADDING)
                            .impression(SCREEN_IMPRESSION_BLOC_HOME_ORDER_CARD) {
                                tagManager?.tagScreenBlocView(it)
                            },
                        orderInfo = it,
                        onOrderClick = onOrderClick,
                    )
                }
                // Store Information
                StoreInformationView(
                    modifier = Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING)
                        .impression(SCREEN_IMPRESSION_BLOC_HOME_STORE_CARD) {
                            tagManager?.tagScreenBlocView(it)
                        },
                    store = store,
                    ladTimeSlot = ladTimeSlot,
                    showTimeSlots = showTimeSlots,
                    onClick = onClickStoreDetails,
                    onClickChangeStore = onClickChangeStore,
                    onClickTimeSlots = onClickTimeSlots,
                )
                // LoyalTy Fr bloc.
                HomeLoyaltyAndReceiptBlocCompose(
                    modifier = Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING),
                    loyaltyUiData = loyaltyUiData,
                    onLoyaltyClick = onLoyaltyBlockClicked,
                    onReceiptClick = onReceiptClick,
                )
                // PORTUGAL Loyalty.
                HomeLoyaltyPortugalBlocCompose(
                    modifier = Modifier.padding(horizontal = HOME_HORIZONTAL_PADDING),
                    portugalLoyaltyUiData = portugalLoyaltyUiData,
                    onPortugalLoyaltyClicked = onPortugalLoyaltyClicked,
                )
                // PROMOTIONS SLIDER
                consumerPromotionProductUiData?.let {
                    HomePromotionProspectusSliderBlocCompose(
                        modifier = Modifier.fillMaxWidth(),
                        it,
                        onItemClicked = onItemClicked,
                    )
                }
            }
        }
    }
}
