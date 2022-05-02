package com.intermarche.moninter.ui.designsystem.molecules

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSSB
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString

@OptIn(ExperimentalComposeUiApi::class)
@Suppress("ComplexMethod")
@Composable
fun ItmOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: Any? = null,
    placeholder: Any? = null,
    isError: Boolean = false,
    helpText: Any? = null,
    errorMessage: Any? = null,
    maxChars: Int? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Done,
    singleLine: Boolean = false,
    maxLines: Int = Int.MAX_VALUE
) {
    val colors = TextFieldDefaults.textFieldColors(
        textColor = ItmColors.grey900,
        disabledTextColor = ItmColors.grey400,
        backgroundColor = ItmColors.white,
        errorCursorColor = ItmColors.red600,
        focusedIndicatorColor = ItmColors.grey900,
        unfocusedIndicatorColor = ItmColors.grey200,
        disabledIndicatorColor = ItmColors.grey200,
        errorIndicatorColor = ItmColors.red600,
        unfocusedLabelColor = ItmColors.grey900,
        focusedLabelColor = ItmColors.grey900,
        disabledLabelColor = ItmColors.grey400,
        errorLabelColor = ItmColors.red600,
        placeholderColor = ItmColors.grey600,
        disabledPlaceholderColor = ItmColors.grey400,
    )

    val bottomLabel = toNullableAnnotatedString(
        if (isError && errorMessage != null) errorMessage else helpText
    )

    val counterLabel = maxChars?.let { "${value.length} / $it" }
    val maxCountError = maxChars?.let { value.length > it } ?: false

    val keyboardController = LocalSoftwareKeyboardController.current

    val interactionSource = remember { MutableInteractionSource() }

    if (onClick != null) {
        interactionSource.also { interactionSource ->
            LaunchedEffect(interactionSource) {
                interactionSource.interactions.collect {
                    if (it is PressInteraction.Release) {
                        onClick()
                    }
                }
            }
        }
    }

    Column(
        modifier = modifier
            .width(IntrinsicSize.Min)
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            label = { toNullableAnnotatedString(label = label)?.let { TextContentSSB(it) } },
            placeholder = { toNullableAnnotatedString(label = placeholder)?.let { Text(it) } },
            isError = isError || maxCountError,
            colors = colors,
            textStyle = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = opensansFont,
                lineHeight = 24.sp
            ),
            trailingIcon = trailingIcon,
            interactionSource = interactionSource,
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = imeAction),
            keyboardActions = KeyboardActions(onDone = { keyboardController?.hide() }),
            singleLine = singleLine,
            maxLines = maxLines,
            modifier = Modifier.fillMaxWidth()
        )
        if (bottomLabel != null || counterLabel != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 2.dp)
            ) {
                bottomLabel?.let {
                    TextContentSR(
                        it,
                        color = if (isError) ItmColors.red600 else ItmColors.grey600
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                counterLabel?.let {
                    TextContentSR(
                        it,
                        color = if (maxCountError) ItmColors.red600 else ItmColors.grey600
                    )
                }
            }
        }
    }
}

@Composable
fun ItmFilledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    label: Any? = null,
    placeholder: Any? = null,
    isError: Boolean = false,
    helpText: Any? = null,
    errorMessage: Any? = null,
    maxChars: Int? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    val colors = TextFieldDefaults.textFieldColors(
        textColor = ItmColors.grey900,
        disabledTextColor = ItmColors.grey400,
        backgroundColor = ItmColors.white,
        errorCursorColor = ItmColors.red600,
        focusedIndicatorColor = ItmColors.grey900,
        unfocusedIndicatorColor = ItmColors.grey200,
        disabledIndicatorColor = ItmColors.grey200,
        errorIndicatorColor = ItmColors.red600,
        unfocusedLabelColor = ItmColors.grey900,
        focusedLabelColor = ItmColors.grey900,
        disabledLabelColor = ItmColors.grey400,
        errorLabelColor = ItmColors.red600,
        placeholderColor = ItmColors.grey600,
        disabledPlaceholderColor = ItmColors.grey400,
    )

    val bottomLabel = toNullableAnnotatedString(
        if (isError && errorMessage != null) errorMessage else helpText
    )

    val counterLabel = maxChars?.let { "${value.length} / $it" }

    Column(
        modifier = modifier
            .width(IntrinsicSize.Min)
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            label = { toNullableAnnotatedString(label = label)?.let { TextContentSSB(it) } },
            placeholder = { toNullableAnnotatedString(label = placeholder)?.let { Text(it) } },
            isError = isError,
            colors = colors,
            textStyle = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                fontFamily = opensansFont,
                lineHeight = 24.sp
            ),
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = trailingIcon,
        )
        if (bottomLabel != null || counterLabel != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 2.dp)
            ) {
                bottomLabel?.let {
                    TextContentSR(
                        it,
                        color = if (isError) ItmColors.red600 else ItmColors.grey600
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                counterLabel?.let {
                    TextContentSR(it, color = ItmColors.grey600)
                }
            }
        }
    }
}
