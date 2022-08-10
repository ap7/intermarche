package com.intermarche.moninter.ui.designsystem.atoms

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.LocalTextStyle
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.utils.AutoSizeText
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.toAnnotatedString
import com.intermarche.moninter.ui.designsystem.utils.toString

@Composable
fun PrimaryButton(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDesc: String = toString(labelString, labelRes, labelAnnotatedString, labelResData),
    isLoading: Boolean = false,
    withAutoSizeText: Boolean = false,
    textStyle: TextStyle? = null
) {
    Button(
        onClick = onClick ?: {},
        modifier = modifier,
        enabled = enabled,
        elevation = null
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = ItmColors.white,
                strokeWidth = 2.dp
            )
        } else {
            if (withAutoSizeText) {
                AutoSizeText(
                    text = toAnnotatedString(labelString, labelRes, labelAnnotatedString, labelResData),
                    textStyle = textStyle ?: LocalTextStyle.current,
                    modifier = Modifier.semantics { contentDescription = contentDesc }
                )
            } else Text(
                text = toAnnotatedString(labelString, labelRes, labelAnnotatedString, labelResData),
                style = textStyle ?: LocalTextStyle.current,
                modifier = Modifier.semantics { contentDescription = contentDesc }
            )
        }
    }
}

@Suppress("MagicNumber")
@Composable
fun SecondaryButton(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDesc: String = toString(labelString, labelRes, labelAnnotatedString, labelResData)
) {
    TextButton(
        modifier = modifier.alpha(if (enabled) 1F else 0.5F),
        onClick = onClick,
        enabled = enabled
    ) {
        Text(
            text = toAnnotatedString(labelString, labelRes, labelAnnotatedString, labelResData),
            modifier = Modifier.semantics { contentDescription = contentDesc }
        )
    }
}
@Suppress("MagicNumber")
@OptIn(ExperimentalMaterialApi::class)
@Composable
fun TextButtonS(
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    modifier: Modifier = Modifier,
    textColor: Color = ItmColors.grey900,
    onClick: () -> Unit,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
    enabled: Boolean = true
) {
    TextButton(
        modifier = modifier.then(Modifier.alpha(if (enabled) 1F else 0.5F)),
        onClick = onClick,
        contentPadding = contentPadding,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = Color.Transparent
        )

    ) {
        Text(
            style = ItmTextStyles.buttonS,
            text = toAnnotatedString(labelString, labelRes, labelAnnotatedString, labelResData),
            color = textColor,
        )
    }
}

@Composable
fun SecondaryOutlinedIconButton(
    @DrawableRes iconRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        modifier = Modifier.size(48.dp),
        onClick = onClick,
        colors = ButtonDefaults.outlinedButtonColors(
            backgroundColor = ItmColors.white,
            contentColor = ItmColors.grey900
        )
    ) {
        Icon(painterResource(id = iconRes), null)
    }
}
