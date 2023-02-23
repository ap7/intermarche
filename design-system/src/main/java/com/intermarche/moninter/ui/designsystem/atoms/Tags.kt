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
fun PreviewTags() {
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
