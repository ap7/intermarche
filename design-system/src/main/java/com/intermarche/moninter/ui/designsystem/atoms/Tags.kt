@file:Suppress("TooManyFunctions")
package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.Palette

@Composable
fun TagDisabled(text: String, modifier: Modifier = Modifier) {
    Tag(
        text,
        backgroundColor = ItmColors.outline,
        textColor = ItmColors.grey700,
        modifier = modifier
    )
}

@Composable
fun TagAccent(text: String, modifier: Modifier = Modifier) {
    MonInterTheme {
        Tag(
            text,
            textColor = MaterialTheme.colorScheme.onPrimary,
            backgroundColor = MaterialTheme.colorScheme.primary,
            modifier = modifier
        )
    }
}

@Composable
fun TagError(text: String, modifier: Modifier = Modifier) {
    MonInterTheme {
        Tag(
            text,
            textColor = MaterialTheme.colorScheme.onError,
            backgroundColor = MaterialTheme.colorScheme.error,
            modifier = modifier
        )
    }
}

@Composable
fun TagPositive(text: String, modifier: Modifier = Modifier) {
    Tag(
        text,
        backgroundColor = ItmColors.positiveColor,
        textColor = ItmColors.white,
        modifier = modifier
    )
}

@Composable
fun TagWarning(text: String, modifier: Modifier = Modifier) {
    Tag(
        text,
        backgroundColor = ItmColors.warningColor,
        textColor = ItmColors.grey800,
        modifier = modifier
    )
}

@Composable
fun TagInformation(text: String, modifier: Modifier = Modifier) {
    Tag(
        text,
        backgroundColor = ItmColors.blueGrey,
        textColor = ItmColors.defaultTextColor,
        modifier = modifier
    )
}

@Composable
fun TagPromotions(text: String, modifier: Modifier = Modifier) {
    Tag(
        text,
        backgroundColor = ItmColors.benefitColor,
        textColor = ItmColors.defaultTextColor,
        modifier = modifier
    )
}

@Composable
fun TagLightenDisabled(text: String, modifier: Modifier = Modifier) {
    Tag(
        text,
        backgroundColor = ItmColors.grey50,
        textColor = ItmColors.grey600,
        modifier = modifier
    )
}

@Composable
fun TagLightenAccent(text: String, modifier: Modifier = Modifier) {
    MonInterTheme {
        Tag(
            text,
            textColor = ItmColors.white,
            backgroundColor = ItmColors.red400,
            modifier = modifier
        )
    }
}

@Composable
fun TagLightenError(text: String, modifier: Modifier = Modifier) {
    MonInterTheme {
        Tag(
            text,
            textColor = Palette.red600,
            backgroundColor = ItmColors.red50,
            modifier = modifier
        )
    }
}

@Composable
fun TagLightenPositive(text: String, modifier: Modifier = Modifier) {
    Tag(
        text,
        backgroundColor = ItmColors.green50,
        textColor = Palette.green600,
        modifier = modifier
    )
}

@Composable
fun TagLightenWarning(text: String, modifier: Modifier = Modifier) {
    Tag(
        text,
        backgroundColor = ItmColors.orange50,
        textColor = Palette.orange800,
        modifier = modifier
    )
}

@Composable
fun TagLightenInformation(text: String, modifier: Modifier = Modifier) {
    TagInformation(text = text, modifier = modifier)
}

@Composable
fun TagLightenPromotions(text: String, modifier: Modifier = Modifier) {
    TagPromotions(text = text, modifier = modifier)
}

@Composable
private fun Tag(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        color = textColor,
        style = ItmTextStyles.buttonS,
        modifier = modifier
            .background(color = backgroundColor, RoundedCornerShape(percent = 50))
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

@Preview
@Composable
private fun PreviewTagFilleds() {
    MonInterTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            TagPositive("Positive")
            TagWarning("Warning")
            TagError("Error")
            TagAccent("Accent")
            TagDisabled("Disabled")
            TagInformation("Information")
            TagPromotions("Promotions")
        }
    }
}

@Preview
@Composable
private fun PreviewTagLightens() {
    MonInterTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            TagLightenPositive("Positive")
            TagLightenWarning("Warning")
            TagLightenError("Error")
            TagLightenAccent("Accent")
            TagLightenDisabled("Disabled")
            TagLightenInformation("Information")
            TagLightenPromotions("Promotions")
        }
    }
}
