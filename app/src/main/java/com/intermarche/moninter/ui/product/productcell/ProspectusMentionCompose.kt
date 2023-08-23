package com.intermarche.moninter.ui.product.productcell

import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles

@Composable
fun ProspectusMentionCompose() {
    Text(
        text = stringResource(string.mention_prospectus_product),
        color = ItmColors.grey500,
        style = ItmTextStyles.contentSR,
        fontStyle = FontStyle.Italic,
    )
}
