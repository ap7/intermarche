package com.intermarche.moninter.ui.account.management.discount

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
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
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors.white
import com.intermarche.moninter.ui.designsystem.foundations.intermarcheFont
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.utils.quantityStringResource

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
        is AdvantageTileTypeUI.Vouchers -> {
            AccountAdvantageTile(
                voucherTile(type),
                Modifier.clickable {
                    listenerFidelity.invoke(FidelityActions.VouchersLink)
                }
            )
        }
        is AdvantageTileTypeUI.WinningChallenges -> {
            AccountAdvantageTile(
                winningChallengesTile(),
                Modifier.clickable {
                    listenerFidelity.invoke(FidelityActions.WinningChallengesLink)
                }
            )
        }
        is AdvantageTileTypeUI.CustomOffers -> {
            AccountAdvantageTile(
                customOffersTile(type),
                Modifier.clickable {
                    listenerFidelity.invoke(FidelityActions.CustomOffersLink)
                }
            )
        }
        AdvantageTileTypeUI.CommunityBudget -> {
            AccountAdvantageTile(
                lowBudgetTile(),
                Modifier.clickable {
                    listenerFidelity.invoke(FidelityActions.SeeCommunityLowBudgetLink)
                }
            )
        }
        AdvantageTileTypeUI.Communities -> {
            AccountAdvantageTile(
                communitiesTile(),
                Modifier.clickable {
                    listenerFidelity.invoke(FidelityActions.SeeCommunitiesLink)
                }
            )
        }
        is AdvantageTileTypeUI.DiscountCode ->
            AccountAdvantageTile(
                discountTile(type),
                Modifier.clickable {
                    listenerFidelity.invoke(FidelityActions.DiscountLink)
                }
            )
    }
}

@Composable
private fun stickerTile(
    type: AdvantageTileTypeUI.Stickers
): AccountTileData {
    val nbVouchers = type.data?.nbStickers ?: 0
    val title = if (nbVouchers > 0) {
        val stickerTypeTitle = if (type.data?.stickerStatus == StickersOperation.Status.BURN_ONLY) {
            R.plurals.advantages_tile_sticker_number
        } else {
            R.plurals.advantages_tile_sticker_operation
        }
        quantityStringResource(
            stickerTypeTitle,
            nbVouchers,
            nbVouchers
        )
    } else stringResource(id = R.string.advantages_tile_sticker_none)
    return type.data?.let {
        val subTitle = if (it.endDateClosestSticker.isNotBlank()) {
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
            title,
            subTitle,
            R.drawable.ic_tile_stickers
        )
    } ?: run {
        AccountTileData(
            title,
            "",
            R.drawable.ic_tile_stickers
        )
    }
}

@Composable
private fun voucherTile(
    type: AdvantageTileTypeUI.Vouchers
): AccountTileData {
    val nbVouchers = type.data?.nbVouchers ?: 0
    val title = if (nbVouchers > 0) quantityStringResource(
        R.plurals.advantages_tile_voucher_number,
        nbVouchers,
        nbVouchers
    ) else stringResource(id = R.string.advantages_tile_voucher_none)
    return type.data?.let {
        val subTitle = if (it.endDateClosestVoucher.isNotBlank()) {
            quantityStringResource(
                R.plurals.advantages_tiles_voucher_use_before,
                it.endDateVoucherQuantity,
                it.endDateVoucherQuantity,
                it.endDateClosestVoucher
            )
        } else {
            ""
        }
        AccountTileData(
            title,
            subTitle,
            R.drawable.ic_tile_vouchers
        )
    } ?: run {
        AccountTileData(
            title,
            "",
            R.drawable.ic_tile_vouchers
        )
    }
}

@Composable
private fun discountTile(
    type: AdvantageTileTypeUI.DiscountCode
): AccountTileData {
    val nbVouchers = type.data?.nbVouchers ?: 0
    val title = if (nbVouchers > 0) quantityStringResource(
        R.plurals.advantages_tile_discount_number,
        nbVouchers,
        nbVouchers
    ) else stringResource(id = R.string.advantages_tile_discount_none)
    return type.data?.let {
        val subTitle = if (it.endDateClosestVoucher.isNotBlank()) {
            quantityStringResource(
                R.plurals.advantages_tiles_voucher_use_before,
                it.endDateVoucherQuantity,
                it.endDateVoucherQuantity,
                it.endDateClosestVoucher
            )
        } else {
            ""
        }
        AccountTileData(
            title,
            subTitle,
            R.drawable.ic_tile_discount
        )
    } ?: run {
        AccountTileData(
            title,
            "",
            R.drawable.ic_tile_discount
        )
    }
}

@Composable
private fun customOffersTile(
    type: AdvantageTileTypeUI.CustomOffers
): AccountTileData {
    val nbVouchers = type.data?.nbOffers ?: 0
    val title = if (nbVouchers > 0) quantityStringResource(
        R.plurals.advantages_tiles_custom_offers,
        nbVouchers,
        nbVouchers
    ) else stringResource(id = R.string.advantages_tiles_custom_offers_none)
    return type.data?.let {
        AccountTileData(
            title,
            "",
            R.drawable.ic_tile_custom_offers
        )
    } ?: run {
        AccountTileData(
            title,
            "",
            R.drawable.ic_tile_custom_offers
        )
    }
}

@Composable
private fun lowBudgetTile(): AccountTileData {
    return AccountTileData(
        stringResource(id = R.string.advantages_tile_low_budget),
        "",
        R.drawable.ic_tile_low_budget
    )
}

@Composable
private fun winningChallengesTile(): AccountTileData {
    return AccountTileData(
        stringResource(id = R.string.advantages_tile_challenges),
        stringResource(id = R.string.advantages_tile_challenges_text),
        R.drawable.ic_winning_challenges
    )
}

@Composable
private fun communitiesTile(): AccountTileData {
    return AccountTileData(
        stringResource(id = R.string.advantages_tile_communities),
        "",
        R.drawable.ic_community_family
    )
}

@Composable
fun AccountAdvantageTile(tile: AccountTileData, modifier: Modifier) {
    Box(
        modifier = Modifier
            .size(150.dp)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxSize(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly,
                modifier = modifier
                    .background(white)
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                Image(
                    painter = painterResource(id = tile.icon),
                    contentDescription = "",
                    modifier = Modifier.size(40.dp)
                )
                Text(
                    text = tile.title.uppercase(),
                    fontFamily = intermarcheFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                if (tile.subtitle.isNotBlank()) {
                    Text(
                        text = tile.subtitle,
                        fontFamily = opensansFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 10.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 12.sp,
                    )
                }
            }
        }
    }
}

data class AccountTileData(val title: String, val subtitle: String, val icon: Int)
