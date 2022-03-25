package com.intermarche.moninter.ui.shared.composable

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSR
import com.intermarche.moninter.ui.designsystem.foundations.TextContentSSB
import com.intermarche.moninter.ui.designsystem.foundations.opensansFont
import com.intermarche.moninter.ui.designsystem.utils.toNullableAnnotatedString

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
        OutlinedTextField(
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
            trailingIcon = trailingIcon,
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
                    TextContentSR(it, color = ItmColors.grey600)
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
    maxChars: Int? = null
    // interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    // shape: Shape =
//        MaterialTheme.shapes.small.copy(bottomEnd = ZeroCornerSize, bottomStart = ZeroCornerSize),
    // colors: TextFieldColors = TextFieldDefaults.textFieldColors()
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
                    TextContentSR(it, color = ItmColors.grey600)
                }
            }
        }
    }
}
