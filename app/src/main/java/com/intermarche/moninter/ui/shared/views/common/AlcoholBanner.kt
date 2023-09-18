package com.intermarche.moninter.ui.shared.views.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

@Composable
fun AlcoholBanner() {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 16.dp),
    ) {
        Image(painterResource(drawable.illu_alcohol_shelf), null)
    }
}

@Preview
@Composable
private fun PreviewAlcoholBanner() {
    MonInterTheme {
        AlcoholBanner()
    }
}
