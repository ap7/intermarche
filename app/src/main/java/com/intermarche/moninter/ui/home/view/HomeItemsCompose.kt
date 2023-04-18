package com.intermarche.moninter.ui.home.view

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.loyalty.LoyaltyState
import com.intermarche.moninter.domain.order.OrderPlaced
import com.intermarche.moninter.ui.ImageLoadingOptions
import com.intermarche.moninter.ui.ImageLoadingPlaceholders
import com.intermarche.moninter.ui.LoadImage
import com.intermarche.moninter.ui.account.management.discount.HomeLoyaltyNoCard
import com.intermarche.moninter.ui.account.management.discount.HomeLoyaltyVisitCounter
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.TagAccent
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmLoyaltyTheme
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.home.HomeUiState
import com.intermarche.moninter.ui.home.LoyaltyBalanceUiState
import com.intermarche.moninter.ui.home.LoyaltyPortugalUiState
import kotlinx.coroutines.flow.StateFlow

@Composable
@Suppress("ComplexMethod")
fun StoreAndLastOrderCompose(
    state: StateFlow<HomeUiState>,
    onRedoOrderClick: () -> Unit,
    onOrderClick: (OrderPlaced) -> Unit,
    onClickStoreDetails: () -> Unit,
    onClickChangeStore: () -> Unit,
    onClickTimeSlots: () -> Unit,
    onClickNoLoyalty: () -> Unit,
    onClickLoyatyOk: () -> Unit
) {
    val currentState = state.collectAsState()

    currentState.value.run {
        MonInterTheme {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ItmColors.white)
            ) {
                // Background Image
                LoadImage(
                    imageUrl = headerState.backgroundUrl.orEmpty(),
                    imagePlaceholders = ImageLoadingPlaceholders(
                        error = R.drawable.ic_home_background_image
                    ),
                    imageOptions = ImageLoadingOptions(contentScale = ContentScale.FillWidth),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 142.dp)
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        text = buildAnnotatedString {
                            withStyle(
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = intermarcheFont,
                                    color = ItmColors.grey800
                                ).toSpanStyle()
                            ) {
                                append(stringResource(headerState.titlePrefixRes))
                            }
                            headerState.titleText?.let {
                                withStyle(
                                    style = SpanStyle(color = ItmColors.grey800)
                                ) {
                                    append(" $it")
                                }
                            }
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )

                    when (isRedoOrder) {
                        true -> RedoOrderCompose(
                            onRedoOrderClick = onRedoOrderClick
                        )
                        false -> orderInfo?.let {
                            LastOrderSection(
                                orderInfo = it,
                                onOrderClick = onOrderClick
                            )
                        }
                        else -> Unit
                    }

                    NextTimeSlotView(
                        store = store,
                        driveTimeSlot = driveTimeSlot,
                        ladTimeSlot = ladTimeSlot,
                        onClick = onClickStoreDetails,
                        onClickChangeStore = onClickChangeStore,
                        onClickTimeSlots = onClickTimeSlots
                    )

                    storeMessage?.let {
                        StoreMessageCompose(message = it)
                    }

                    loyaltyState?.let { (loyaltyState, uiData, loyaltyPortugalUiState) ->
                        loyaltyState?.status?.let { status ->
                            when (status) {
                                LoyaltyState.Status.NO_LOYALTY, LoyaltyState.Status.NOT_CONNECTED -> {
                                    HomeLoyaltyNoCard {
                                        onClickNoLoyalty()
                                    }
                                }
                                LoyaltyState.Status.OK -> {
                                    uiData?.let {
                                        HomeLoyaltyVisitCounter(it) {
                                            onClickLoyatyOk()
                                        }
                                    }
                                    if (loyaltyPortugalUiState != null) {
                                        HomeLoyaltyPortugal(
                                            loyaltyPortugalUiState =
                                            loyaltyPortugalUiState
                                        ) {
                                            onClickLoyatyOk()
                                        }
                                    }
                                }
                                else -> {
                                    // Display nothing
                                }
                            }
                        } ?: kotlin.run {
                            HomeLoyaltyNoCard {
                                onClickNoLoyalty()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StoreMessageCompose(message: String) {
    var numberLines by remember { mutableStateOf(1) }
    MonInterTheme {
        ItmCard(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            withElevation = true
        ) {
            Row(
                modifier = Modifier
                    .clickable {
                        numberLines = if (numberLines == 1) Int.MAX_VALUE else 1
                    }
                    .padding(vertical = 16.dp)
                    .padding(end = 16.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_store_message),
                    contentDescription = null,
                    modifier = Modifier.padding(horizontal = 13.dp)
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            style = ItmTextStyles.contentMB,
                            text = stringResource(id = R.string.store_message_title)
                        )
                        Icon(
                            painter = painterResource(
                                id = if (numberLines != 1) {
                                    R.drawable.ic_keyboard_arrow_up
                                } else R.drawable.ic_keyboard_arrow_down
                            ),
                            contentDescription = "",
                            Modifier.align(Alignment.CenterVertically)
                        )
                    }
                    Text(
                        text = message,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = numberLines
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RedoOrderCompose(onRedoOrderClick: () -> Unit) {
    MonInterTheme {
        ItmCard(
            containerColor = ItmColors.blueGrey,
            modifier = Modifier
                .fillMaxWidth(),
            withElevation = true
        ) {
            ConstraintLayout(
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight()
                    .clickable { onRedoOrderClick.invoke() }
            ) {
                val (image, newFeature) = createRefs()

                Image(
                    painterResource(R.drawable.ic_quick_shopping),
                    modifier = Modifier.constrainAs(image) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                    },
                    contentDescription = null
                )

                Column(
                    verticalArrangement = Arrangement.SpaceAround,
                    modifier = Modifier.constrainAs(createRef()) {
                        top.linkTo(parent.top, margin = 8.dp)
                        bottom.linkTo(parent.bottom, margin = 8.dp)
                        start.linkTo(image.end, margin = 8.dp)
                        end.linkTo(newFeature.start)
                        width = Dimension.fillToConstraints
                    }
                ) {
                    Text(
                        text = stringResource(id = string.home_redo_order_title),
                        style = ItmTextStyles.contentMB
                    )
                    Text(
                        text = stringResource(id = string.home_redo_order_action),
                        style = ItmTextStyles.buttonM,
                        color = ItmColors.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                NewFeatureCompose(
                    modifier = Modifier.constrainAs(newFeature) {
                        top.linkTo(parent.top, margin = 8.dp)
                        end.linkTo(parent.end, margin = 16.dp)
                    }
                )
            }
        }
    }
}

@Composable
fun LoyaltyBalanceItem(loyaltyBalanceUiState: LoyaltyBalanceUiState) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = loyaltyBalanceUiState.description,
            style = ItmTextStyles.contentSR
        )
        Text(
            text = loyaltyBalanceUiState.balance,
            style = ItmTextStyles.contentSB
        )
    }
}

@Composable
fun HomeLoyaltyPortugal(loyaltyPortugalUiState: LoyaltyPortugalUiState, onClick: () -> Unit) {
    ItmLoyaltyTheme {
        ItmCard(
            modifier = Modifier.fillMaxWidth(),
            withElevation = false,
            containerColor = ItmColors.loyaltyColor,
            onClick = onClick
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(
                        painter = painterResource(id = R.drawable.img_fid_card),
                        contentDescription = "",
                        Modifier.width(width = 40.dp)
                    )
                    Column(
                        Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(id = R.string.loyalty_balance_title),
                            style = ItmTextStyles.subtitleB
                        )
                        LoyaltyBalanceItem(loyaltyPortugalUiState.mainBalanceUiState)
                    }
                }
                if (loyaltyPortugalUiState.loyaltyBalancesUiState.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider(color = ItmColors.white)
                    Spacer(modifier = Modifier.height(16.dp))

                    loyaltyPortugalUiState.loyaltyBalancesUiState.forEachIndexed { index, loyaltyBalanceUiState ->
                        LoyaltyBalanceItem(loyaltyBalanceUiState)
                        if (index != loyaltyPortugalUiState.loyaltyBalancesUiState.lastIndex) {
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewRedoOrderCompose() {
    MonInterTheme {
        RedoOrderCompose {}
    }
}

@ExperimentalAnimationApi
@Preview
@Composable
fun PreviewMessagePdv() {
    MonInterTheme {
        StoreMessageCompose("tessdalpdzplds lqmldmalzd;dla; ldzad")
    }
}

@Composable
fun NewFeatureCompose(modifier: Modifier = Modifier) {
    TagAccent(
        stringResource(
            id = R.string.new_feature_section_title
        ),
        modifier
    )
}

@Preview
@Composable
fun PreviewPortugalLoyaty() {
    HomeLoyaltyPortugal(
        loyaltyPortugalUiState = LoyaltyPortugalUiState(
            mainBalanceUiState = LoyaltyBalanceUiState(
                "Saldo disponivel",
                "1,32 $"
            ),
            listOf(
                LoyaltyBalanceUiState("Disponível loja de 18/03/2023 a 19/03/2023", "12,0 $"),
                LoyaltyBalanceUiState("Disponível loja de 17/03/2023 a 11/03/2023", "13,0 $")
            )
        )
    ) {
    }
}
