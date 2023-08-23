package com.intermarche.moninter.ui.designsystem.molecules.store

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2

@Composable
fun StoreNameCompose(storeName: String, storeVocation: String, modifier: Modifier = Modifier) {
    TextTitle2(
        labelAnnotatedString = buildAnnotatedString {
            append(storeName)
            addStyle(
                SpanStyle(color = ItmColors.primary),
                start = storeName.indexOf(storeVocation),
                end = storeName.indexOf(storeVocation) + storeVocation.length,
            )
        },
        modifier = modifier,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        color = ItmColors.defaultTextColor,
    )
}
