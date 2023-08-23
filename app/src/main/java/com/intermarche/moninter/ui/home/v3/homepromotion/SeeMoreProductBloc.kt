package com.intermarche.moninter.ui.home.v3.homepromotion

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR

@Composable
fun SliderSeeMoreProductBloc(modifier: Modifier = Modifier, onClick: () -> Unit) {
    ItmCard(
        modifier = modifier,
        withElevation = true,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onClick = onClick)
                .padding(8.dp),
        ) {
            TextContentSR(
                labelString = stringResource(string.home_promo_shops_card_see_more_products),
                textAlign = TextAlign.Center,
                modifier = Modifier.align(Alignment.Center),
                color = ItmColors.primary,
                overflow = TextOverflow.Ellipsis,
                maxLines = 3,
            )
        }
    }
}
