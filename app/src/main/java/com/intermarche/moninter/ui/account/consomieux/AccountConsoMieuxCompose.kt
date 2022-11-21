package com.intermarche.moninter.ui.account.consomieux

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2

@Composable
fun AccountConsoMieuxComposeActivity(listenerConsoMieux: (ConsoMieuxActions) -> Unit) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .fillMaxHeight()
            .background(ItmColors.blueGrey)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            AccountConsoMieuxMenuEntry(
                R.drawable.ic_conso_savings,
                R.string.conso_mieux_saved
            ) { listenerConsoMieux.invoke(ConsoMieuxActions.SavingsAction) }
            AccountConsoMieuxMenuEntry(
                R.drawable.ic_conso_reports,
                R.string.conso_mieux_products
            ) { listenerConsoMieux.invoke(ConsoMieuxActions.ReportsAction) }
            AccountConsoMieuxMenuEntry(
                R.drawable.ic_conso_prefs,
                R.string.conso_mieux_prefs
            ) { listenerConsoMieux.invoke(ConsoMieuxActions.PreferencesAction) }
        }
        Image(
            painter = painterResource(id = R.drawable.fruits),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            modifier = Modifier
                .fillMaxWidth()
                .background(ItmColors.blueGrey)
        )
    }
}

@Composable
fun AccountConsoMieuxMenuEntry(
    @DrawableRes iconID: Int,
    @StringRes stringID: Int,
    listener: () -> Unit
) {
    ItmCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { listener.invoke() },
        true
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(128.dp)
        ) {
            Image(painter = painterResource(id = iconID), null)
            Spacer(modifier = Modifier.height(8.dp))
            TextTitle2(labelRes = stringID)
        }
    }
}
