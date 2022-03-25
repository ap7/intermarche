package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentLSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSB
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSSB
import com.intermarche.moninter.ui.designsystem.foundations.TextDisplay
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle1
import com.intermarche.moninter.ui.designsystem.foundations.TextTitle2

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
