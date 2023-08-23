@file:Suppress("TooManyFunctions")

package com.intermarche.moninter.ui.designsystem.atoms

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.design_system.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.Palette

@Composable
fun TagDisabled(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        backgroundColor = ItmColors.outline,
        textColor = ItmColors.grey700,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagAccent(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        textColor = MaterialTheme.colorScheme.onPrimary,
        backgroundColor = MaterialTheme.colorScheme.primary,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagError(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        textColor = MaterialTheme.colorScheme.onError,
        backgroundColor = MaterialTheme.colorScheme.error,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagPositive(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        backgroundColor = ItmColors.positiveColor,
        textColor = ItmColors.white,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagWarning(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        backgroundColor = ItmColors.warningColor,
        textColor = ItmColors.grey800,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagInformation(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        backgroundColor = ItmColors.blueGrey,
        textColor = ItmColors.defaultTextColor,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagPromotions(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        backgroundColor = ItmColors.benefitColor,
        textColor = ItmColors.defaultTextColor,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagLightenDisabled(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        backgroundColor = ItmColors.grey50,
        textColor = ItmColors.grey600,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagLightenAccent(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        textColor = ItmColors.white,
        backgroundColor = ItmColors.red400,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagLightenError(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        textColor = Palette.red600,
        backgroundColor = ItmColors.red50,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagLightenPositive(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        backgroundColor = ItmColors.green50,
        textColor = Palette.green600,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagLightenWarning(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text,
        backgroundColor = ItmColors.orange50,
        textColor = Palette.orange800,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagLightenInformation(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    TagInformation(
        text = text,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagLightenPromotions(
    text: String,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    TagPromotions(
        text = text,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
    )
}

@Composable
fun TagGasPrice(
    text: String,
    color: Color,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
) {
    Tag(
        text = text,
        backgroundColor = color,
        textColor = ItmColors.white,
        modifier = modifier,
        hasMoreInfos = hasMoreInfos,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun Tag(
    text: String,
    backgroundColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    hasMoreInfos: Boolean = false,
    textAlign: TextAlign? = null,
) {
    val shape = RoundedCornerShape(percent = 50)
    val tagModifier = Modifier
        .wrapContentWidth()
        .background(color = backgroundColor, shape = shape)
        .clip(shape = shape)
        .then(modifier)
        .padding(vertical = 4.dp)

    if (hasMoreInfos) {
        Box(
            modifier = tagModifier.padding(start = 8.dp, end = 4.dp),
        ) {
            Text(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(end = 24.dp),
                text = text,
                color = textColor,
                style = ItmTextStyles.buttonM,
            )
            Icon(
                painterResource(id = R.drawable.ic_information_filled),
                contentDescription = null,
                tint = textColor,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(16.dp),
            )
        }
    } else {
        Text(
            text = text,
            color = textColor,
            style = ItmTextStyles.buttonM,
            textAlign = textAlign,
            modifier = tagModifier.padding(horizontal = 12.dp),
        )
    }
}

@Preview
@Composable
private fun PreviewTagFilleds() {
    MonInterTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp),
        ) {
            TagPositive("Positive", hasMoreInfos = true)
            TagWarning("Warning", hasMoreInfos = true)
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
            modifier = Modifier.padding(16.dp),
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
