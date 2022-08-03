package com.intermarche.moninter.ui.product.details

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles

@Composable
fun MDDProductShopButton(name: String, shopId: String, onShopClick: (shopId: String) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = ItmColors.blueGrey)
            .clickable {
                onShopClick.invoke(shopId)
            }
    ) {
        Text(
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
            text = buildAnnotatedString {
                withStyle(
                    ItmTextStyles.textStyleHug.copy(color = ItmColors.grey900)
                        .toSpanStyle()
                ) {
                    append(stringResource(R.string.see_all_mdd_products))
                    withStyle(
                        ItmTextStyles.textStyleHug.copy(
                            color = ItmColors.grey900,
                            fontWeight = FontWeight.W700
                        )
                            .toSpanStyle()
                    ) {
                        append(" $name")
                    }
                }
            }
        )
    }
}
