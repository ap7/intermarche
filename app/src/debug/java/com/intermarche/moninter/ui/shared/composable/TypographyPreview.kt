package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
fun PresentTypography() {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextDisplay("Display")

        TextTitle1("Title1")
        TextTitle2("Title2")

        TextContentLR("Content Large Regular")
        TextContentLSB("Content Large Semi-Bold")
        TextContentLB("Content Large Bold")

        TextContentMR("Content Medium Regular")
        TextContentMSB("Content Medium Semi-Bold")
        TextContentMB("Content Medium Bold")

        TextContentSR("Content Small Regular")
        TextContentSSB("Content Small Semi-Bold")
        TextContentSB("Content Small Bold")
    }
}

@Composable
@Preview
fun PreviewTypography() {
    MonInterTheme {
        PresentTypography()
    }
}
