package com.intermarche.moninter.ui.home.view

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmCard
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextSubtitle

@Composable
fun ReceiptHomePageBlocCompose(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    BaseTextLabelHomePageBlocCompose(
        modifier = modifier,
        label = R.string.home_receipt_bloc_item_title,
        icon = R.drawable.ic_contact_receipts,
        onClick = onClick

    )
}

@Composable
fun BaseTextLabelHomePageBlocCompose(
    modifier: Modifier = Modifier,
    @StringRes
    label: Int,
    @DrawableRes
    icon: Int,
    onClick: () -> Unit = {},
) {
    ItmCard(
        modifier = modifier,
        onClick = onClick,
        withElevation = true,
        containerColor = ItmColors.white
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            TextSubtitle(
                labelRes = label,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp),
                textAlign = TextAlign.Left,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview
@Composable
private fun ReceiptHomePageBlocComposePreview() {
    MonInterTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ItmColors.blueGrey)
                .padding(16.dp)
        ) {
            ReceiptHomePageBlocCompose(Modifier.fillMaxWidth())
        }
    }
}
