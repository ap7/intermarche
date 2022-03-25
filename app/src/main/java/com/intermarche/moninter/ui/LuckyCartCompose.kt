package com.intermarche.moninter.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.ui.designsystem.utils.LoadImage

const val LUCK_BANNER_RATIO_LIST = 0.38

@Composable
fun LuckyCartBannerCompose(
    luckyCartAd: LuckyCartAd?,
    inList: Boolean,
    onLuckyCartAdCLick: (LuckyCartAd) -> Unit
) {
    if (luckyCartAd != null) {
        val modifier = Modifier
            .fillMaxWidth()
            .clickable(true, onClick = {
                onLuckyCartAdCLick(luckyCartAd)
            })
        if (inList) {
            modifier.aspectRatio(LUCK_BANNER_RATIO_LIST.toFloat())
        }
        LoadImage(modifier = modifier, url = luckyCartAd.imageUrl)
    }
}
