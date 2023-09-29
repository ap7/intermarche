package com.intermarche.moninter.ui.designsystem.molecules

import androidx.annotation.StringRes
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.utils.LabelHolder
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Suppress("CyclomaticComplexMethod")
@Composable
fun ItmOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    placeholderString: String? = null,
    @StringRes placeholderRes: Int? = null,
    placeholderAnnotatedString: AnnotatedString? = null,
    placeholderResData: LabelHolder? = null,
    isError: Boolean = false,
    helpTextString: String? = null,
    @StringRes helpTextRes: Int? = null,
    helpTextAnnotatedString: AnnotatedString? = null,
    helpTextResData: LabelHolder? = null,
    errorMessageString: String? = null,
    @StringRes errorMessageRes: Int? = null,
    errorMessageAnnotatedString: AnnotatedString? = null,
    errorMessageResData: LabelHolder? = null,
    maxChars: Int? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Done,
    singleLine: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardActions: KeyboardActions? = null,
) {
    val colors = TextFieldDefaults.colors(
        disabledTextColor = ItmColors.grey400,
        focusedContainerColor = ItmColors.white,
        unfocusedContainerColor = ItmColors.white,
        errorCursorColor = ItmColors.errorColor,
        focusedIndicatorColor = ItmColors.defaultTextColor,
        unfocusedIndicatorColor = ItmColors.outline,
        disabledIndicatorColor = ItmColors.outline,
        errorIndicatorColor = ItmColors.errorColor,
        unfocusedLabelColor = ItmColors.grey600,
        focusedLabelColor = ItmColors.defaultTextColor,
        disabledLabelColor = ItmColors.grey400,
        errorLabelColor = ItmColors.errorColor,
        unfocusedTextColor = ItmColors.grey600,
        disabledPlaceholderColor = ItmColors.grey400,
        cursorColor = ItmColors.grey600,
    )

    val errorMessage = toNullableAnnotatedString(
        errorMessageString,
        errorMessageRes,
        errorMessageAnnotatedString,
        errorMessageResData,
    )

    val bottomLabel = if (isError && errorMessage != null) {
        errorMessage
    } else {
        toNullableAnnotatedString(
            helpTextString,
            helpTextRes,
            helpTextAnnotatedString,
            helpTextResData,
        )
    }

    val counterLabel = maxChars?.let { "${value.length} / $it" }
    val maxCountError = maxChars?.let { value.length > it } ?: false

    val keyboardController = LocalSoftwareKeyboardController.current

    val interactionSource = remember { MutableInteractionSource() }

    if (onClick != null) {
        interactionSource.also { interactionSource ->
            LaunchedEffect(interactionSource) {
                interactionSource.interactions.conflate().onEach {
                    if (it is PressInteraction.Release) {
                        onClick()
                    }
                }.launchIn(this)
            }
        }
    }

    Column(
        modifier = modifier
            .width(IntrinsicSize.Min),
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            label = {
                toNullableAnnotatedString(
                    labelString,
                    labelRes,
                    labelAnnotatedString,
                    labelResData,
                )?.let { Text(it) }
            },
            placeholder = {
                toNullableAnnotatedString(
                    placeholderString,
                    placeholderRes,
                    placeholderAnnotatedString,
                    placeholderResData,
                )?.let { Text(it) }
            },
            isError = isError || maxCountError,
            colors = colors,
            textStyle = ItmTextStyles.contentLR,
            trailingIcon = trailingIcon,
            interactionSource = interactionSource,
            keyboardOptions = KeyboardOptions.Default.copy(
                imeAction = imeAction,
                keyboardType = keyboardType,
            ),
            keyboardActions = keyboardActions
                ?: KeyboardActions(onDone = { keyboardController?.hide() }),
            singleLine = singleLine,
            maxLines = maxLines,
            visualTransformation = visualTransformation,
            modifier = Modifier.fillMaxWidth(),
        )
        if (bottomLabel != null || counterLabel != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
                    .padding(top = 2.dp),
            ) {
                bottomLabel?.let {
                    TextContentSR(
                        labelAnnotatedString = it,
                        color = if (isError) ItmColors.errorColor else ItmColors.grey600,
                    )
                } ?: counterLabel?.let {
                    Spacer(modifier = Modifier.weight(1f))
                    TextContentSR(
                        labelString = it,
                        color = if (maxCountError) ItmColors.errorColor else ItmColors.grey600,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItmFilledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    labelString: String? = null,
    @StringRes labelRes: Int? = null,
    labelAnnotatedString: AnnotatedString? = null,
    labelResData: LabelHolder? = null,
    placeholderString: String? = null,
    @StringRes placeholderRes: Int? = null,
    placeholderAnnotatedString: AnnotatedString? = null,
    placeholderResData: LabelHolder? = null,
    isError: Boolean = false,
    helpTextString: String? = null,
    @StringRes helpTextRes: Int? = null,
    helpTextAnnotatedString: AnnotatedString? = null,
    helpTextResData: LabelHolder? = null,
    errorMessageString: String? = null,
    @StringRes errorMessageRes: Int? = null,
    errorMessageAnnotatedString: AnnotatedString? = null,
    errorMessageResData: LabelHolder? = null,
    maxChars: Int? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
) {
    val colors = TextFieldDefaults.colors(
        disabledTextColor = ItmColors.grey400,
        focusedTextColor = ItmColors.white,
        errorCursorColor = ItmColors.errorColor,
        focusedIndicatorColor = ItmColors.defaultTextColor,
        unfocusedIndicatorColor = ItmColors.outline,
        disabledIndicatorColor = ItmColors.outline,
        errorIndicatorColor = ItmColors.errorColor,
        unfocusedLabelColor = ItmColors.grey600,
        focusedLabelColor = ItmColors.defaultTextColor,
        disabledLabelColor = ItmColors.grey400,
        errorLabelColor = ItmColors.errorColor,
        unfocusedPlaceholderColor = ItmColors.grey600,
        focusedPlaceholderColor = ItmColors.grey600,
        disabledPlaceholderColor = ItmColors.grey400,
        cursorColor = ItmColors.grey600,
    )
    val errorMessage = toNullableAnnotatedString(
        errorMessageString,
        errorMessageRes,
        errorMessageAnnotatedString,
        errorMessageResData,
    )

    val bottomLabel = if (isError && errorMessage != null) {
        errorMessage
    } else {
        toNullableAnnotatedString(
            helpTextString,
            helpTextRes,
            helpTextAnnotatedString,
            helpTextResData,
        )
    }

    val counterLabel = maxChars?.let { "${value.length} / $it" }

    Column(
        modifier = modifier
            .width(IntrinsicSize.Min),
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            label = {
                toNullableAnnotatedString(
                    labelString,
                    labelRes,
                    labelAnnotatedString,
                    labelResData,
                )?.let { Text(it) }
            },
            placeholder = {
                toNullableAnnotatedString(
                    placeholderString,
                    placeholderRes,
                    placeholderAnnotatedString,
                    placeholderResData,
                )?.let { Text(it) }
            },
            isError = isError,
            colors = colors,
            textStyle = ItmTextStyles.contentLR,
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = trailingIcon,
        )
        if (bottomLabel != null || counterLabel != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 2.dp),
            ) {
                bottomLabel?.let {
                    TextContentSR(
                        labelAnnotatedString = it,
                        color = if (isError) ItmColors.errorColor else ItmColors.grey600,
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                counterLabel?.let {
                    TextContentSR(labelString = it, color = ItmColors.grey600)
                }
            }
        }
    }
}
