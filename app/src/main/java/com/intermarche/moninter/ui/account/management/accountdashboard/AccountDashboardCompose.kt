package com.intermarche.moninter.ui.account.management.accountdashboard

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.LiveData
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.LoyaltyStatus
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.account.management.AccountConnectedNewViewModel.AccountDashboardActions
import com.intermarche.moninter.ui.account.management.AccountConnectedNewViewModel.AccountDashboardEntry
import com.intermarche.moninter.ui.account.management.AccountConnectedNewViewModel.DashBoardEntryState
import com.intermarche.moninter.ui.account.management.AccountConnectedNewViewModel.DashBoardHeaderAccountDisplay
import com.intermarche.moninter.ui.shared.composable.ItmColors
import com.intermarche.moninter.ui.shared.composable.ItmColors.white
import com.intermarche.moninter.ui.shared.composable.Loader
import com.intermarche.moninter.ui.shared.composable.MonInterTheme
import com.intermarche.moninter.ui.shared.composable.intermarcheFont
import com.intermarche.moninter.ui.shared.composable.opensansFont

@Suppress("LongMethod")
@Composable
fun AccountDashboardCompose(
    accountHeaderState: LiveData<DashBoardHeaderAccountDisplay>,
    ordersState: LiveData<DashBoardEntryState>,
    loyaltyState: LiveData<DashBoardEntryState>,
    consoMieuxState: LiveData<DashBoardEntryState>,
    actionListener: (AccountDashboardActions) -> Unit
) {
    MonInterTheme {
        val headerStateObserver = accountHeaderState.observeAsState(
            DashBoardHeaderAccountDisplay()
        )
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
        val consoMieuxStateObserver =
            consoMieuxState.observeAsState(
                DashBoardEntryState.INIT(
                    AccountDashboardEntry.SMARTCONSO
                )
            )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ItmColors.blueGrey)
        ) {
            if (FeatureFlippingConfig.isCarteDeFideliteEnabled()) {
                AccountDashboardHeader(headerStateObserver, actionListener)
            }
            Column(
                modifier = Modifier
                    .weight(1f, true)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 0.dp)
            ) {
                DashboardEntryCompose(entryState = ordersStateObserver.value) {
                    actionListener(it)
                }
                Spacer(modifier = Modifier.height(24.dp))
                DashboardEntryCompose(entryState = loyaltyStateObserver.value) {
                    actionListener(it)
                }
                Spacer(modifier = Modifier.height(24.dp))
                DashboardEntryCompose(entryState = consoMieuxStateObserver.value) {
                    actionListener(it)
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
            }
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
}

@Composable
fun AccountDashboardHeader(
    headerStateObserver: State<DashBoardHeaderAccountDisplay>,
    actionListener: (AccountDashboardActions) -> Unit
) {
    Card(
        elevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .background(white)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(6.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = stringResource(
                    R.string.home_hello_title,
                    headerStateObserver.value.displayName
                ),
                fontFamily = intermarcheFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.padding(top = 16.dp)
            )
            if (headerStateObserver.value.loyaltyStatus is LoyaltyStatus.Card) {
                Box(
                    modifier = Modifier.clickable {
                        actionListener.invoke(
                            AccountDashboardActions.GoToCard
                        )
                    }
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_kiwi_itm),
                        contentDescription = "",
                        modifier = Modifier
                            .size(width = 80.dp, height = 70.dp)
                            .padding(bottom = 8.dp, top = 12.dp)
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_eye_black),
                        contentDescription = "",
                        modifier = Modifier.align(Alignment.BottomEnd)
                    )
                }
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
        elevation = 2.dp,
        backgroundColor = ItmColors.white,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clickable { action(entryState.accountDashboardEntry.action) }
    ) {
        ConstraintLayout {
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
                        start = image.end, end = state.start, startMargin = 16.dp,
                        endMargin = 8.dp, bias = 0f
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
                        fontWeight = FontWeight.Bold,
                        color = ItmColors.grey700
                    )
                    is DashBoardEntryState.SUCCESS -> {
                        Text(
                            text = buildAnnotatedString {
                                val desc = stringResource(
                                    id = entryState.accountDashboardEntry.descRes,
                                    entryState.lastUpdate
                                )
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
                    .width(64.dp)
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
                    is DashBoardEntryState.LOADING -> Loader(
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
                value = "16 €",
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
