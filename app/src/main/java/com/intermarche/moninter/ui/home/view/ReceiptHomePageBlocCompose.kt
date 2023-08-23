package com.intermarche.moninter.ui.home.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
    ItmCard(
        modifier = modifier,
        onClick = onClick,
        withElevation = true,
        containerColor = ItmColors.white,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .defaultMinSize(minHeight = 80.dp)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_contact_receipts),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = ItmColors.primary,
            )
            Spacer(modifier = Modifier.size(4.dp))
            TextSubtitle(
                labelRes = R.string.home_receipt_bloc_item_title,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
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
                .padding(16.dp),
        ) {
            ReceiptHomePageBlocCompose(Modifier.fillMaxWidth())
        }
    }
}
