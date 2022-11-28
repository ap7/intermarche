package com.intermarche.moninter.ui.account.consomieux

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.atoms.ItmOutlineCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.green50
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2
import com.intermarche.moninter.ui.smartconsoDesignSystem.SmartConsoTheme

@Composable
fun AccountConsoMieuxComposeActivity(
    viewModel: AccountConsoMieuxViewModel,
    listenerConsoMieux: (ConsoMieuxActions) -> Unit
) {
    val hasCustomScore = viewModel.customScore.collectAsState().value
    AccountConsoMieuxCompose(hasCustomScore, listenerConsoMieux)
}

@Composable
fun AccountConsoMieuxCompose(
    hasCustomScore: Boolean,
    listenerConsoMieux: (ConsoMieuxActions) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ItmColors.blueGrey)
    ) {
        Image(
            painter = painterResource(id = R.drawable.fruits),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .background(ItmColors.blueGrey)
                .align(Alignment.BottomCenter)
        )
        Column(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.verticalScroll(rememberScrollState())
        ) {
            if (!hasCustomScore) {
                ItmOutlineCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 24.dp),
                    containerColor = green50
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_idea_conso),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                TextContentMR(
                                    labelRes = R.string.account_consomieux_incentive_title
                                )
                                TextContentSR(labelRes = R.string.account_consomieux_incentive_desc)
                            }
                        }
                        ItmFilledButton(
                            labelRes = R.string.account_consomieux_incentive_cta,
                            onClick = {
                                listenerConsoMieux.invoke(ConsoMieuxActions.PreferencesAction)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }
            AccountConsoMieuxMenuEntry(
                R.drawable.ic_conso_savings,
                R.string.conso_mieux_saved,
                R.string.conso_mieux_saved_desc
            ) { listenerConsoMieux.invoke(ConsoMieuxActions.SavingsAction) }
            AccountConsoMieuxMenuEntry(
                R.drawable.ic_conso_reports,
                R.string.conso_mieux_products,
                R.string.conso_mieux_products_details
            ) { listenerConsoMieux.invoke(ConsoMieuxActions.ReportsAction) }
            AccountConsoMieuxMenuEntry(
                R.drawable.ic_conso_prefs,
                R.string.conso_mieux_prefs,
                R.string.conso_mieux_prefs_details
            ) { listenerConsoMieux.invoke(ConsoMieuxActions.PreferencesAction) }
            Spacer(modifier = Modifier.height(64.dp))
        }
    }
}

@Composable
fun AccountConsoMieuxMenuEntry(
    @DrawableRes iconID: Int,
    @StringRes stringID: Int,
    @StringRes descStringID: Int,
    listener: () -> Unit
) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        ItmCard(
            modifier = Modifier
                .fillMaxWidth(),
            onClick = {
                listener.invoke()
            },
            withElevation = true
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(start = 16.dp)
            ) {
                Image(painter = painterResource(id = iconID), null)
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                ) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextTitle2(labelRes = stringID)
                    TextContentSR(labelRes = descStringID)
                }
            }
        }
    }
}

@Preview
@Composable
fun AccountConsoMieuxComposeActivityScorePreview() {
    SmartConsoTheme {
        AccountConsoMieuxCompose(false) {
        }
    }
}

@Preview
@Composable
fun AccountConsoMieuxComposeActivityNoScorePreview() {
    SmartConsoTheme {
        AccountConsoMieuxCompose(true) {
        }
    }
}
