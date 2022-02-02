package com.intermarche.moninter.ui.account.management.discount

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.ui.shared.composable.ItmColors.white
import com.intermarche.moninter.ui.shared.composable.intermarcheFont
import com.intermarche.moninter.ui.shared.composable.opensansFont
import com.intermarche.moninter.ui.shared.composable.quantityStringResource

const val VerticalGridMaxRow = 2

@Composable
fun AdvantagesGridTiles(type: AdvantageTileTypeUI, listenerFidelity: (FidelityActions) -> Unit) {
    when (type) {
        is AdvantageTileTypeUI.Stickers -> {
            AccountAdvantageTile(
                stickerTile(type),
                Modifier.clickable {
                    listenerFidelity.invoke(FidelityActions.StickersLink)
                }
            )
        }
    }
}

@Composable
private fun stickerTile(
    type: AdvantageTileTypeUI.Stickers
): AccountTileData {
    return type.data?.let {
        val titleId = if (it.stickerStatus == StickersOperation.Status.BURN_ONLY) {
            R.plurals.advantages_tile_sticker_number
        } else {
            R.plurals.advantages_tile_sticker_operation
        }
        val subTitle = if (it.endDateClosestSticker.isNotEmpty()) {
            val subTitleId = if (it.stickerStatus == StickersOperation.Status.BURN_ONLY) {
                R.string.advantages_generic_use_before_subtitle
            } else {
                R.string.advantages_generic_earn_before_subtitle
            }
            stringResource(
                id = subTitleId,
                it.endDateClosestSticker
            )
        } else {
            ""
        }
        AccountTileData(
            quantityStringResource(
                titleId,
                it.nbStickers,
                it.nbStickers
            ),
            subTitle,
            R.drawable.ic_tile_stickers
        )
    } ?: run {
        AccountTileData(
            stringResource(id = R.string.advantages_tile_vouchers_title_empty),
            "",
            R.drawable.ic_tile_stickers
        )
    }
}

@Composable
fun AccountAdvantageTile(tile: AccountTileData, modifier: Modifier) {
    Box(modifier = Modifier.padding(12.dp)) {
        Card(
            modifier = modifier,
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .background(white)
                    .width(150.dp)
                    .padding(12.dp)
            ) {
                Image(
                    painter = painterResource(id = tile.icon),
                    contentDescription = "",
                    modifier = Modifier.size(64.dp)
                )
                Text(
                    text = tile.title.uppercase(),
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
                if (tile.subtitle.isNotEmpty()) {
                    Text(
                        text = tile.subtitle,
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        }
    }
}

data class AccountTileData(val title: String, val subtitle: String, val icon: Int)
