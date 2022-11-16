package com.intermarche.moninter.ui.account.management.accountdashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.LiveData
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.ui.State
import com.intermarche.moninter.ui.account.management.AccountConnectedNewViewModel.AccountDashboardActions
import com.intermarche.moninter.ui.account.management.AccountConnectedNewViewModel.AccountDashboardEntry
import com.intermarche.moninter.ui.account.management.AccountConnectedNewViewModel.DashBoardEntryState
import com.intermarche.moninter.ui.account.management.AccountConnectedNewViewModel.DashBoardHeaderAccountDisplay
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderLarge
import com.intermarche.moninter.ui.designsystem.atoms.ItmLoaderSmall
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.grey900
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.red500
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource
import kotlin.math.min
import kotlinx.coroutines.flow.StateFlow

const val HeaderScrollOffsetTrigger = 200
const val HeaderHeightNoFidOffset = 40
const val HeaderHeightFirstElem = 80
const val HeaderCollapseWeight = 4f

@Suppress("LongMethod")
@Composable
fun AccountDashboardCompose(
    accountHeaderState: StateFlow<State<DashBoardHeaderAccountDisplay>>,
    ordersState: LiveData<DashBoardEntryState>,
    loyaltyState: LiveData<DashBoardEntryState>,
    consoMieuxData: Pair<Boolean, LiveData<DashBoardEntryState>>,
    actionListener: (AccountDashboardActions) -> Unit
) {
    MonInterTheme {
        val headerStateObserver = accountHeaderState.collectAsState()
        val ordersStateObserver =
            ordersState.observeAsState(
                DashBoardEntryState.INIT(
                    AccountDashboardEntry.ORDERS
                )
            )
        val loyaltyStateObserver =
            loyaltyState.observeAsState(
                DashBoardEntryState.INIT(
                    AccountDashboardEntry.LOYALTY
                )
            )
        val scrollState = rememberLazyListState()
        ConstraintLayout(
            modifier = Modifier
                .fillMaxSize()
                .background(ItmColors.blueGrey)
        ) {
            val (headerSmallRef, listRef) = createRefs()
            Card(
                elevation = CardDefaults.cardElevation(16.dp),
                shape = RoundedCornerShape(0),
                modifier = Modifier
                    .constrainAs(headerSmallRef) {
                        top.linkTo(parent.top)
                    }
                    .height(80.dp)
                    .background(white)
            ) {
                AccountDashboardCollapsedHeader(headerStateObserver.value, actionListener)
            }
            val heightOffset = when (val headerData = headerStateObserver.value) {
                is State.Success -> if (headerData.data.loyaltyStatus !is LoyaltyStatus.Card) {
                    HeaderHeightNoFidOffset
                } else 0
                else -> 0
            }
            val heightFirstElem = when (val headerData = headerStateObserver.value) {
                is State.Success -> if (headerData.data.loyaltyStatus !is LoyaltyStatus.Pro) {
                    HeaderHeightFirstElem
                } else 0
                else -> 0
            }
            LazyColumn(
                state = scrollState,
                modifier = Modifier
                    .constrainAs(listRef) {
                        top.linkTo(headerSmallRef.bottom)
                        start.linkTo(parent.start)
                        end.linkTo(parent.end)
                        bottom.linkTo(parent.bottom)
                        height = Dimension.fillToConstraints
                        width = Dimension.fillToConstraints
                    }
            ) {
                item {
                    Spacer(modifier = Modifier.height(heightFirstElem.dp + heightOffset.dp))
                    DashboardEntryCompose(entryState = ordersStateObserver.value) {
                        actionListener(it)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    DashboardEntryCompose(entryState = loyaltyStateObserver.value) {
                        actionListener(it)
                    }
                    if (consoMieuxData.first) {
                        Spacer(modifier = Modifier.height(24.dp))
                        val consoMieuxStateObserver =
                            consoMieuxData.second.observeAsState(
                                DashBoardEntryState.INIT(
                                    AccountDashboardEntry.SMARTCONSO
                                )
                            )
                        DashboardEntryCompose(entryState = consoMieuxStateObserver.value) {
                            actionListener(it)
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    AccountClickableEntryText(
                        textRes = R.string.account_dashboard_entry_infos_title,
                        action = {
                            actionListener(AccountDashboardActions.GoToAccountInformation)
                        }
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    AccountClickableEntryText(
                        textRes = R.string.account_dashboard_entry_sav_title,
                        action = {
                            actionListener(AccountDashboardActions.GoToSAV)
                        }
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    AccountClickableEntryText(
                        textRes = R.string.account_dashboard_entry_legal_notice,
                        action = {
                            actionListener(AccountDashboardActions.GoToLegalNotice)
                        }
                    )
                    Spacer(modifier = Modifier.height(72.dp))
                    Image(
                        painterResource(id = R.drawable.fruits),
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(),
                        contentDescription = null
                    )
                }
            }
            AccountDashboardHeader(
                headerStateObserver.value,
                actionListener,
                scrollState,
                heightOffset
            )
        }
    }
}

@Composable
fun AccountDashboardCollapsedHeader(
    headerStateObserver: State<DashBoardHeaderAccountDisplay>,
    actionListener: (AccountDashboardActions) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(start = 24.dp)
    ) {
        when (headerStateObserver) {
            is State.Success -> {
                val nameAlignment =
                    if (headerStateObserver.data.loyaltyStatus is LoyaltyStatus.Pro) {
                        Alignment.Center
                    } else Alignment.CenterStart
                Divider(modifier = Modifier.width(24.dp))
                Text(
                    text = headerStateObserver.data.displayName,
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    modifier = Modifier
                        .align(nameAlignment)
                )
                if (headerStateObserver.data.loyaltyStatus is LoyaltyStatus.Card) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .clickable {
                                actionListener.invoke(AccountDashboardActions.GoToCard)
                            }
                            .padding(end = 24.dp)
                            .height(60.dp)
                            .width(72.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_card_loyalty_kiwi),
                            contentDescription = "",
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(width = 60.dp, height = 48.dp)
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_eye_black),
                            contentDescription = "",
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                        )
                    }
                }
            }
            else -> ItmLoaderLarge()
        }
    }
}

@Suppress("LongMethod")
@Composable
fun AccountDashboardHeader(
    headerStateObserver: State<DashBoardHeaderAccountDisplay>,
    actionListener: (AccountDashboardActions) -> Unit,
    scrollState: LazyListState,
    heightOffset: Int
) {
    val alphaModifier =
        min(
            1f,
            1f - (
                scrollState.firstVisibleItemScrollOffset /
                    HeaderScrollOffsetTrigger.toFloat()
                )
        )
    AnimatedVisibility(
        visible = scrollState.firstVisibleItemScrollOffset < HeaderScrollOffsetTrigger &&
            (headerStateObserver as? State.Success)?.data?.headerExpandedVisible ?: false,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Card(
            elevation = CardDefaults.cardElevation(8.dp),
            shape = RoundedCornerShape(0.dp),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    alpha = alphaModifier
                }
                .background(white)
                .height(140.dp + heightOffset.dp)
        ) {
            when (headerStateObserver) {
                is State.Success -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .padding(6.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            text = stringResource(
                                R.string.home_hello_title,
                                headerStateObserver.data.displayName
                            ),
                            fontFamily = intermarcheFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                        if (headerStateObserver.data.loyaltyStatus is LoyaltyStatus.Card) {
                            Spacer(modifier = Modifier.height(20.dp))
                            Box(
                                modifier = Modifier
                                    .clickable {
                                        actionListener.invoke(AccountDashboardActions.GoToCard)
                                    }
                                    .height(58.dp)
                                    .width(86.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_card_loyalty_kiwi),
                                    contentDescription = "",
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .size(width = 74.dp, height = 46.dp)
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.ic_eye_black),
                                    contentDescription = "",
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(24.dp)
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .width(IntrinsicSize.Max)
                                    .padding(horizontal = 8.dp)
                            ) {
                                val isNotPro =
                                    headerStateObserver.data.loyaltyStatus !is LoyaltyStatus.Pro
                                val isActivating =
                                    headerStateObserver.data.loyaltyStatus is LoyaltyStatus.Activating
                                Spacer(modifier = Modifier.height(12.dp))
                                Box(
                                    contentAlignment = Alignment.BottomCenter,
                                    modifier = Modifier.height(60.dp)
                                ) {
                                    Image(
                                        painter = painterResource(
                                            id = R.drawable.img_card_loyalty_kiwi
                                        ),
                                        contentDescription = "",
                                        modifier = Modifier
                                            .size(width = 74.dp, height = 46.dp)
                                            .align(Alignment.TopCenter)
                                    )
                                    if (isNotPro && !isActivating) {
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.BottomCenter)
                                                .clickable {
                                                    actionListener.invoke(
                                                        AccountDashboardActions.GoToCreateCard
                                                    )
                                                }
                                        ) {
                                            Text(
                                                stringResource(id = R.string.loyalty_create_card),
                                                fontFamily = opensansFont,
                                                color = white,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                fontSize = 12.sp,
                                                modifier = Modifier
                                                    .background(red500)
                                                    .padding(8.dp)
                                            )
                                        }
                                    }
                                }
                                when {
                                    (isActivating) -> {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            stringResource(id = R.string.loyalty_setup_activating),
                                            fontFamily = opensansFont,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            fontSize = 12.sp,
                                            modifier = Modifier
                                                .padding(8.dp)
                                        )
                                    }
                                    (isNotPro) -> {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Card(
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, grey900),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 8.dp)
                                                .clickable {
                                                    actionListener.invoke(
                                                        AccountDashboardActions.GoToLinkCard
                                                    )
                                                }
                                        ) {
                                            TextContentSB(
                                                stringResource(
                                                    id = R.string.loyalty_setup_linking_cta
                                                ),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> ItmLoaderLarge()
            }
        }
    }
}

@Suppress("LongMethod")
@Composable
fun DashboardEntryCompose(
    entryState: DashBoardEntryState,
    action: (AccountDashboardActions) -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = ItmColors.white),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .padding(horizontal = 24.dp)
            .clickable { action(entryState.accountDashboardEntry.action) }
    ) {
        ConstraintLayout(Modifier.fillMaxWidth().wrapContentHeight()) {
            val (image, state) = createRefs()
            Image(
                painter = painterResource(id = entryState.accountDashboardEntry.iconRes),
                contentDescription = stringResource(
                    id = entryState.accountDashboardEntry.titleRes
                ),
                modifier = Modifier
                    .constrainAs(image) {
                        start.linkTo(parent.start, 16.dp)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
            )

            Column(
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.constrainAs(createRef()) {
                    top.linkTo(parent.top)
                    linkTo(
                        start = image.end,
                        end = state.start,
                        startMargin = 16.dp,
                        endMargin = 8.dp,
                        bias = 0f
                    )
                    bottom.linkTo(parent.bottom)
                }
            ) {
                Text(
                    text = stringResource(id = entryState.accountDashboardEntry.titleRes),
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ItmColors.grey900
                )
                when (entryState) {
                    is DashBoardEntryState.INIT, is DashBoardEntryState.ERROR,
                    is DashBoardEntryState.LOADING -> Text(
                        text = stringResource(
                            id = entryState.accountDashboardEntry.defaultDescRes
                        ),
                        fontFamily = opensansFont,
                        fontWeight = entryState.accountDashboardEntry.defaultDescResStyle,
                        color = ItmColors.grey700
                    )
                    is DashBoardEntryState.SUCCESS -> {
                        Text(
                            text = buildAnnotatedString {
                                val desc = if (
                                    entryState.accountDashboardEntry == AccountDashboardEntry.ORDERS
                                ) {
                                    val intValue = kotlin.runCatching { entryState.value.toInt() }
                                        .getOrDefault(0)
                                    quantityStringResource(
                                        id = entryState.accountDashboardEntry.descRes,
                                        quantity = intValue,
                                        formatArgs = arrayOf(entryState.lastUpdate)
                                    )
                                } else {
                                    stringResource(
                                        id = entryState.accountDashboardEntry.descRes,
                                        entryState.lastUpdate
                                    )
                                }
                                val styledDesc = stringResource(
                                    id = R.string.account_dashboard_entry_time,
                                    entryState.lastUpdate
                                )
                                append(desc)
                                addStyle(
                                    SpanStyle(
                                        fontFamily = opensansFont,
                                        fontWeight = FontWeight.Normal
                                    ),
                                    start = desc.indexOf(styledDesc),
                                    end = desc.indexOf(styledDesc) + styledDesc.length
                                )
                            },
                            fontFamily = opensansFont,
                            fontWeight = FontWeight.Bold,
                            color = ItmColors.grey700
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .constrainAs(state) {
                        end.linkTo(parent.end)
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
                    .width(80.dp)
                    .fillMaxHeight()
            ) {
                when (entryState) {
                    is DashBoardEntryState.INIT, is DashBoardEntryState.ERROR -> Text(
                        text = stringResource(
                            id = entryState.accountDashboardEntry.defaultValueRes
                        ),
                        fontFamily = intermarcheFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = entryState.accountDashboardEntry.color,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    is DashBoardEntryState.SUCCESS -> Text(
                        text = entryState.value,
                        fontFamily = intermarcheFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = entryState.accountDashboardEntry.color,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    is DashBoardEntryState.LOADING -> ItmLoaderSmall(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Composable
fun AccountClickableEntryText(textRes: Int, action: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .clickable { action() }
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(id = textRes),
            fontFamily = intermarcheFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = ItmColors.grey900
        )
        Spacer(modifier = Modifier.height(8.dp))
        Divider(color = ItmColors.grey200)
    }
}

@Preview
@Composable
fun PreviewAccountClickableEntryText() {
    Box(modifier = Modifier.padding(16.dp)) {
        AccountClickableEntryText(
            textRes = R.string.account_dashboard_entry_sav_title,
            action = { }
        )
    }
}

@Preview
@Composable
fun PreviewDashboardEntryCompose() {
    Column(modifier = Modifier.padding(16.dp)) {
        DashboardEntryCompose(
            entryState = DashBoardEntryState.INIT(
                accountDashboardEntry = AccountDashboardEntry.LOYALTY
            )
        ) {}
        Spacer(modifier = Modifier.height(16.dp))
        DashboardEntryCompose(
            entryState = DashBoardEntryState.SUCCESS(
                accountDashboardEntry = AccountDashboardEntry.LOYALTY,
                value = "16,00 €",
                lastUpdate = "10/02"
            )
        ) {}
        Spacer(modifier = Modifier.height(16.dp))
        DashboardEntryCompose(
            entryState = DashBoardEntryState.SUCCESS(
                accountDashboardEntry = AccountDashboardEntry.ORDERS,
                value = "5",
                lastUpdate = "10/02"
            )
        ) {}
        Spacer(modifier = Modifier.height(16.dp))
        DashboardEntryCompose(
            entryState = DashBoardEntryState.SUCCESS(
                accountDashboardEntry = AccountDashboardEntry.SMARTCONSO,
                value = "20 €",
                lastUpdate = "10/02"
            )
        ) {}
    }
}
