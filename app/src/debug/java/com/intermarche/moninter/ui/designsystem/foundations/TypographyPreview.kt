package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TextDisplay("Display")
        TextContentSR("TextDisplay")
        Spacer(modifier = Modifier.height(8.dp))
        TextTitle1("Title1")
        TextContentSR("TextTitle1")
        Spacer(modifier = Modifier.height(8.dp))
        TextTitle2("Title2")
        TextContentSR("TextTitle2")
        Spacer(modifier = Modifier.height(8.dp))

        TextContentLR("Content Large Regular")
        TextContentSR("TextContentLR")
        Spacer(modifier = Modifier.height(8.dp))

        TextContentLSB("Content Large Semi-Bold")
        TextContentSR("TextContentLSB")
        Spacer(modifier = Modifier.height(8.dp))
        TextContentLB("Content Large Bold")
        TextContentSR("TextContentLB")
        Spacer(modifier = Modifier.height(8.dp))

        TextContentMR("Content Medium Regular")
        TextContentSR("TextContentSR")
        Spacer(modifier = Modifier.height(8.dp))
        TextContentMSB("Content Medium Semi-Bold")
        TextContentSR("TextContentMSB")
        Spacer(modifier = Modifier.height(8.dp))
        TextContentMB("Content Medium Bold")
        TextContentSR("TextContentMB")
        Spacer(modifier = Modifier.height(8.dp))

        TextContentSR("Content Small Regular")
        TextContentSR("TextContentSR")
        Spacer(modifier = Modifier.height(8.dp))
        TextContentSSB("Content Small Semi-Bold")
        TextContentSR("TextContentSSB")
        Spacer(modifier = Modifier.height(8.dp))
        TextContentSB("Content Small Bold")
        TextContentSR("TextContentSB")
    }
}

@Composable
@Preview
fun PreviewTypography() {
    MonInterTheme {
        PresentTypography()
    }
}
