package com.intermarche.moninter.ui.designsystem.atoms

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.design_system.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.utils.AutoSizeText
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import com.intermarche.moninter.ui.designsystem.utils.toString

@Composable
fun ItmFilledButton(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    @DrawableRes drawableRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    onClick: (() -> Unit),
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDesc: String = toString(labelString, labelRes, labelAnnotatedString, labelResData),
    isLoading: Boolean = false,
    isLarge: Boolean = false,
    withAutoSize: Boolean = false,
) {
    Button(
        onClick = {
            if (!isLoading) {
                onClick()
            }
        },
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            disabledContainerColor = ItmColors.outline,
            disabledContentColor = ItmColors.grey700,
        ),
        shape = buttonShape,
        elevation = null,
    ) {
        if (!isLoading) {
            if (drawableRes != null) {
                Image(
                    painterResource(drawableRes),
                    null,
                    modifier = Modifier
                        .size(18.dp)
                        .padding(end = 8.dp),
                )
            }
            if (withAutoSize) {
                AutoSizeText(
                    text = toAnnotatedString(
                        labelString,
                        labelRes,
                        labelAnnotatedString,
                        labelResData,
                    ),
                    color = ItmColors.white,
                    textStyle = getButtonTextStyle(isLarge),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { contentDescription = contentDesc },
                )
            } else {
                Text(
                    text = toAnnotatedString(
                        labelString,
                        labelRes,
                        labelAnnotatedString,
                        labelResData,
                    ),
                    style = getButtonTextStyle(isLarge),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { contentDescription = contentDesc },
                )
            }
        } else {
            ItmLoaderWhiteSmall(withContaner = false)
        }
    }
}

@Suppress("MagicNumber")
@Composable
fun ItmTextButton(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    contentDesc: String = toString(labelString, labelRes, labelAnnotatedString, labelResData),
    isLarge: Boolean = false,
) {
    TextButton(
        modifier = modifier,
        colors = ButtonDefaults.textButtonColors(disabledContentColor = ItmColors.grey500),
        onClick = {
            if (!isLoading) onClick.invoke()
        },
        shape = buttonShape,
        enabled = enabled,
    ) {
        AnimatedVisibility(isLoading) {
            ItmLoaderSmall(withContaner = false)
        }
        if (!isLoading) {
            Text(
                text = toAnnotatedString(
                    labelString,
                    labelRes,
                    labelAnnotatedString,
                    labelResData,
                ),
                modifier = Modifier.semantics { contentDescription = contentDesc },
                style = getButtonTextStyle(isLarge),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Suppress("MagicNumber")
@Composable
fun ItmTextButtonBlack(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    contentDesc: String = toString(labelString, labelRes, labelAnnotatedString, labelResData),
    isLarge: Boolean = false,
    noMargins: Boolean = false,
    @DrawableRes drawableEndRes: Int? = null,
) {
    TextButton(
        modifier = modifier,
        colors = ButtonDefaults.textButtonColors(
            contentColor = ItmColors.grey900,
            disabledContentColor = ItmColors.grey500,
        ),
        onClick = {
            if (!isLoading) onClick.invoke()
        },
        shape = buttonShape,
        contentPadding = if (noMargins) {
            PaddingValues(
                start = 2.dp,
                top = ButtonDefaults.ContentPadding.calculateTopPadding(),
                end = 2.dp,
                bottom = ButtonDefaults.ContentPadding.calculateBottomPadding(),
            )
        } else {
            ButtonDefaults.TextButtonContentPadding
        },
        enabled = enabled,
    ) {
        AnimatedVisibility(isLoading) {
            ItmLoaderSmall(withContaner = false)
        }
        if (!isLoading) {
            Text(
                text = toAnnotatedString(
                    labelString,
                    labelRes,
                    labelAnnotatedString,
                    labelResData,
                ),
                modifier = Modifier.semantics { contentDescription = contentDesc },
                style = getButtonTextStyle(isLarge),
            )
            if (drawableEndRes != null) {
                Image(
                    painterResource(drawableEndRes),
                    null,
                    modifier = Modifier
                        .size(18.dp)
                        .padding(start = 8.dp),
                )
            }
        }
    }
}

@Composable
fun SecondaryOutlinedIconButton(
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        modifier = modifier.size(48.dp),
        onClick = onClick,
        shape = buttonShape,
        border = BorderStroke(1.dp, ItmColors.defaultTextColor),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = ItmColors.grey900,
            disabledContentColor = ItmColors.grey500,
        ),
        contentPadding = PaddingValues(15.dp),
    ) {
        Image(
            painterResource(id = iconRes),
            null,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
fun SecondaryOutlinedButtonAccent(
    label: String,
    onClick: () -> Unit,
    isLoading: Boolean = false,
    isLarge: Boolean = false,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        shape = buttonShape,
        colors = ButtonDefaults.outlinedButtonColors(disabledContentColor = ItmColors.grey500),
        enabled = enabled,
        border = BorderStroke(
            1.dp,
            if (!enabled) ItmColors.grey500 else ItmColors.primary,
        ),
        modifier = modifier.semantics { contentDescription = label },
    ) {
        if (isLoading) {
            ItmLoaderSmall(withContaner = false)
        } else {
            Text(
                label,
                style = getButtonTextStyle(isLarge),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun SecondaryOutlinedButtonBlack(
    label: String,
    onClick: () -> Unit,
    isLoading: Boolean = false,
    isLarge: Boolean = false,
    enabled: Boolean = true,
    @DrawableRes iconRes: Int? = null,
    ignoreDrawableTint: Boolean = false,
    isTransparentContainer: Boolean = true,
    shape: Shape = buttonShape,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = {
            if (!isLoading) onClick.invoke()
        },
        shape = shape,
        border = BorderStroke(1.dp, if (enabled) ItmColors.defaultTextColor else ItmColors.grey500),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isTransparentContainer) Color.Transparent else ItmColors.white,
            contentColor = Color.Black,
            disabledContentColor = ItmColors.grey500,
        ),
        enabled = enabled,
        modifier = modifier.semantics { contentDescription = label },

    ) {
        if (isLoading) {
            ItmLoaderBlackSmall(withContaner = false)
        } else {
            iconRes?.let {
                Icon(
                    painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                    tint = if (ignoreDrawableTint) Color.Unspecified else LocalContentColor.current,
                )
            }
            Text(
                label,
                style = getButtonTextStyle(isLarge),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun SecondaryOutlinedButtonWhite(
    label: String,
    onClick: () -> Unit,
    isLoading: Boolean = false,
    isLarge: Boolean = false,
    enabled: Boolean = true,
    @DrawableRes iconRes: Int? = null,
    ignoreDrawableTint: Boolean = false,
    isTransparentContainer: Boolean = true,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = {
            if (!isLoading) onClick.invoke()
        },
        shape = buttonShape,
        border = BorderStroke(1.dp, if (enabled) ItmColors.white else ItmColors.grey500),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (isTransparentContainer) Color.Transparent else ItmColors.white,
            contentColor = ItmColors.white,
            disabledContentColor = ItmColors.grey500,
        ),
        enabled = enabled,
        modifier = modifier.semantics { contentDescription = label },

    ) {
        if (isLoading) {
            ItmLoaderBlackSmall(withContaner = false)
        } else {
            iconRes?.let {
                Icon(
                    painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.padding(end = 8.dp),
                    tint = if (ignoreDrawableTint) Color.Unspecified else LocalContentColor.current,
                )
            }
            Text(
                label,
                style = getButtonTextStyle(isLarge),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun <T> SegmentedButtons(
    firstButton: SegmentedButtonConfig<T>,
    secondButton: SegmentedButtonConfig<T>,
    onButtonClick: (T) -> Unit,
    isTransparentContainer: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier,
    ) {
        SecondaryOutlinedButtonBlack(
            label = firstButton.label,
            iconRes = firstButton.image,
            shape = semiLeftButtonShape,
            isTransparentContainer = isTransparentContainer,
            onClick = { onButtonClick(firstButton.action) },
            modifier = Modifier.weight(1f),
        )
        SecondaryOutlinedButtonBlack(
            label = secondButton.label,
            iconRes = secondButton.image,
            shape = semiRightButtonShape,
            isTransparentContainer = isTransparentContainer,
            onClick = { onButtonClick(secondButton.action) },
            modifier = Modifier.weight(1f),
        )
    }
}

@Keep
data class SegmentedButtonConfig<T>(
    val label: String,
    val image: Int?,
    val action: T,
)

fun getButtonTextStyle(isLarge: Boolean): TextStyle {
    return if (isLarge) ItmTextStyles.buttonL else ItmTextStyles.buttonM
}

val buttonShape = RoundedCornerShape(8.dp)
val semiLeftButtonShape = RoundedCornerShape(
    topStart = 8.dp,
    bottomStart = 8.dp,
    topEnd = 0.dp,
    bottomEnd = 0.dp,
)
val semiRightButtonShape = RoundedCornerShape(
    topStart = 0.dp,
    bottomStart = 0.dp,
    topEnd = 8.dp,
    bottomEnd = 8.dp,
)

@Preview
@Composable
fun PreviewButton() {
    MonInterTheme {
        val isLoading = remember {
            mutableStateOf(false)
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.verticalScroll(
                rememberScrollState(),
            ),
        ) {
            ItmFilledButton(
                "Button",
                isLoading = isLoading.value,
                onClick = { isLoading.value = !isLoading.value },
            )
            ItmFilledButton(
                "Button Large",
                isLarge = true,
                isLoading = isLoading.value,
                onClick = { isLoading.value = !isLoading.value },
            )
            ItmFilledButton("Button", onClick = {}, isLoading = true)
            ItmFilledButton("Button", onClick = {}, enabled = false)

            SecondaryOutlinedButtonAccent(
                "Secondary Outlined Button",
                {},
            )
            SecondaryOutlinedButtonAccent("Secondary Outlined Button Large", {}, isLarge = true)
            SecondaryOutlinedButtonAccent(
                "Secondary Outlined Button Loading",
                {},
                isLarge = true,
                isLoading = true,
            )

            SecondaryOutlinedButtonAccent(
                "Secondary Outlined Button Loading",
                {},
                isLarge = true,
                isLoading = false,
                enabled = false,
            )

            SecondaryOutlinedButtonBlack(
                "outline Black Button",
                {},
                modifier = Modifier.fillMaxWidth(),
            )
            SecondaryOutlinedButtonBlack("outline Black Button Large", {}, isLarge = true)
            SecondaryOutlinedButtonBlack(
                "outline Black Button Loading",
                {},
                isLarge = true,
                isLoading = true,
            )

            SecondaryOutlinedButtonBlack(
                "outline Black Button Loading",
                {},
                isLarge = true,
                isLoading = false,
                enabled = false,
            )

            SegmentedButtons(
                firstButton = SegmentedButtonConfig(
                    "first button",
                    R.drawable.ic_information_system,
                    String,
                ),
                secondButton = SegmentedButtonConfig(
                    "second button",
                    null,
                    String,
                ),
                onButtonClick = {},
            )

            ItmTextButton(labelString = "Secondary Button", onClick = {})
            ItmTextButton(labelString = "Secondary Button", onClick = {}, enabled = false)
            ItmTextButton(
                labelString = "Secondary Button",
                isLoading = isLoading.value,
                onClick = { isLoading.value = !isLoading.value },
            )
            SecondaryOutlinedIconButton(
                iconRes = R.drawable.ic_chevron_down,
                onClick = {},
            )

            ItmTextButtonBlack(onClick = {}, labelString = "Black")
        }
    }
}
