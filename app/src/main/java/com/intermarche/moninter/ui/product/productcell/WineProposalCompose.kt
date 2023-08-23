package com.intermarche.moninter.ui.product.productcell

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmFilledButton
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.SubtitleB
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.stringRes
import com.intermarche.moninter.ui.wine.BeverageConfigWorld.BEER
import com.intermarche.moninter.ui.wine.BeverageConfigWorld.WINE
import com.intermarche.moninter.ui.wine.WineShelfItem

@Composable
fun MatchaWineBlocCompose(
    modifier: Modifier = Modifier,
    data: WineProposalUiData,
    onClick: (WineShelfItem) -> Unit = { },
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ItmColors.blueGrey)
            .clickable {
                onClick(data.wineShelfItem)
            }
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            modifier = Modifier.size(48.dp),
            painter = painterResource(data.icon),
            contentDescription = null,
            tint = Color.Unspecified,
        )
        SubtitleB(stringResource(R.string.shelf_wine_proposal_title))
        ItmFilledButton(
            labelResData = data.actionLabel,
            onClick = { onClick(data.wineShelfItem) },
        )
    }
}

@Immutable
data class WineProposalUiData(
    val actionLabel: LabelHolder,
    @DrawableRes val icon: Int,
    val wineShelfItem: WineShelfItem,
)

@Preview
@Composable
private fun MatchaWineBlocComposePreview() {
    val fakeBeer = WineProposalUiData(
        actionLabel = stringRes(R.string.shelf_wine_proposal_beer_cta),
        icon = R.drawable.ic_wine_proposal_beer,
        wineShelfItem = WineShelfItem("test", BEER),
    )
    val fakeWine = fakeBeer.copy(
        actionLabel = stringRes(R.string.shelf_wine_proposal_wine_cta),
        icon = R.drawable.ic_wine_proposal_wine,
        wineShelfItem = WineShelfItem("test", WINE),
    )

    val fakeSpirit = WineProposalUiData(
        actionLabel = stringRes(R.string.shelf_wine_proposal_spirit_cta),
        icon = R.drawable.ic_wine_proposal_spirits,
        wineShelfItem = WineShelfItem("test", BEER),
    )

    MonInterTheme {
        val previewList = listOf(fakeWine, fakeSpirit, fakeBeer)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ItmColors.white),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            previewList.forEach {
                MatchaWineBlocCompose(data = it)
            }
        }
    }
}
