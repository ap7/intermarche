package com.intermarche.moninter.ui.designsystem.molecule

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.ExperimentalUnitApi
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.molecule.SearchUiConfig.TOP_APPBAR_HEIGHT_SIZE

/**
 * Basic text field implementation used for Search to avoid minSize
 * and padding added by Material3 design.
 * It can handle leading icon and trailing Icon.
 * There is no error management on this TextField.
 */

@Composable
fun ItmBasicTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    textStyle: TextStyle = LocalTextStyle.current,
    placeholder: @Composable (() -> Unit)? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = false,
    maxLines: Int = Int.MAX_VALUE,
    cursorBrush: Brush = SolidColor(Color.Black),
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    onTextLayout: (TextLayoutResult) -> Unit = {},
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.defaultMinSize(minWidth = TextFieldDefaults.MinWidth),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        visualTransformation = visualTransformation,
        onTextLayout = onTextLayout,
        interactionSource = interactionSource,
        cursorBrush = cursorBrush,
        decorationBox = { innerTextField ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.defaultMinSize(
                    minHeight = 40.dp,
                ),

            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minWidth = TextFieldDefaults.MinWidth),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (placeholder != null && value.text.isEmpty()) {
                        placeholder()
                    }
                    innerTextField()
                }
                if (trailingIcon != null) {
                    trailingIcon()
                }
            }
        },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SearchTextField(
    modifier: Modifier = Modifier,
    value: String = "",
    hintText: String = "",
    enabled: Boolean = true,
    onValueChange: (String) -> Unit = {},
    onQuerySubmit: (String) -> Unit = {},
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    singleLine: Boolean = true,
    maxLines: Int = Int.MAX_VALUE,
) {
    val focusRequester = remember { FocusRequester() }
    val text = rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length)))
    }
    ItmBasicTextField(
        modifier = modifier.focusRequester(focusRequester),
        enabled = enabled,
        value = text.value,
        textStyle = MaterialTheme.typography.bodyMedium,
        singleLine = singleLine,
        maxLines = maxLines,
        keyboardActions = keyboardActions,
        keyboardOptions = keyboardOptions,
        onValueChange = {
            val hasTextChange = it.text != text.value.text
            text.value = it
            if (hasTextChange) {
                onValueChange(it.text)
            }
        },
        leadingIcon = {
            IconButton(
                modifier = Modifier
                    .size(32.dp)
                    .combinedClickable(
                        enabled = enabled,
                        onClick = { onQuerySubmit(text.value.text) },
                    ),
                enabled = enabled,
                onClick = {
                    if (enabled) {
                        onQuerySubmit(text.value.text)
                    }
                },
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_search_filled),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        },
        trailingIcon = {
            AnimatedVisibility(
                visible = text.value.text.isNotEmpty() && enabled,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                IconButton(onClick = {
                    text.value = TextFieldValue("")
                    onValueChange("")
                }) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = null,
                    )
                }
            }
        },
        placeholder = {
            Text(
                text = hintText,
                style = MaterialTheme.typography.bodyMedium,
                color = ItmColors.grey600,
            )
        },
        cursorBrush = SolidColor(MaterialTheme.colorScheme.inverseSurface),
    )
}

@ExperimentalUnitApi
@Preview
@Composable
fun SearchViewPreviewTest() {
    MonInterTheme {
        val searchHint = "Search Hint"
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TOP_APPBAR_HEIGHT_SIZE)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.padding(4.dp),
                ) {
                    SearchTextField(
                        hintText = searchHint,
                        modifier = Modifier.padding(4.dp),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TOP_APPBAR_HEIGHT_SIZE)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.padding(4.dp),
                ) {
                    SearchTextField(
                        hintText = searchHint,
                        modifier = Modifier.padding(4.dp),
                        enabled = false,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TOP_APPBAR_HEIGHT_SIZE)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.padding(4.dp),
                ) {
                    SearchTextField(
                        value = "Search Value",
                        hintText = searchHint,
                        modifier = Modifier.padding(4.dp),
                        enabled = false,
                    )
                }
            }
        }
    }
}
