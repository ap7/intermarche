package com.intermarche.moninter.ui.store.storeLocator.address.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.AppBarDefaults
import androidx.compose.material.ContentAlpha
import androidx.compose.material.LocalContentAlpha
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.ItmTextStyles
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR
import kotlinx.coroutines.delay

internal const val ROUND_CORNER_PERCENT = 50

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Suppress("MagicNumber")
@Composable
fun SearchAppBar(
    searchText: String,
    placeholderText: String = "",
    onSearchTextChanged: (String) -> Unit = {},
    onClearClick: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    onSearchAction: () -> Boolean = { false },
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.white)
            .wrapContentHeight()
            .padding(16.dp),
        shadowElevation = 4.dp,
        color = ItmColors.white,
        shape = RoundedCornerShape(ROUND_CORNER_PERCENT),
        border = BorderStroke(width = 1.dp, color = ItmColors.outline),
    ) {
        TopAppBar(
            title = {
                Row(
                    Modifier
                        .fillMaxHeight()
                        .wrapContentHeight(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedTextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        value = searchText,
                        onValueChange = onSearchTextChanged,
                        placeholder = {
                            TextContentMR(labelString = placeholderText, color = ItmColors.grey500)
                        },
                        colors = TextFieldDefaults.textFieldColors(
                            textColor = ItmColors.defaultTextColor,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            containerColor = Color.Transparent,
                            cursorColor =
                            LocalContentColor.current.copy(alpha = LocalContentAlpha.current),
                        ),
                        textStyle = ItmTextStyles.contentMR,
                        trailingIcon = {
                            AnimatedVisibility(
                                visible = searchText.isNotBlank(),
                                enter = fadeIn(),
                                exit = fadeOut(),
                            ) {
                                IconButton(onClick = { onClearClick() }) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = null,
                                    )
                                }
                            }
                        },
                        maxLines = 1,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions.Default.copy(
                            imeAction = ImeAction.Search,
                        ),
                        keyboardActions = KeyboardActions(onSearch = {
                            if (onSearchAction()) {
                                keyboardController?.hide()
                            }
                        }),
                    )
                }
            },
            navigationIcon = {
                CompositionLocalProvider(
                    LocalContentAlpha provides ContentAlpha.high,
                    content = {
                        Icon(
                            painterResource(R.drawable.ic_arrow_back),
                            null,
                            modifier = Modifier
                                .clickable(onClick = onNavigateBack)
                                .fillMaxHeight()
                                .padding(horizontal = 8.dp),
                        )
                    },
                )
            },
            colors = TopAppBarDefaults.smallTopAppBarColors(containerColor = ItmColors.white),
            modifier = Modifier
                .background(ItmColors.white)
                .fillMaxWidth(),
        )
    }
    LaunchedEffect(Unit) {
        delay(300)
        focusRequester.requestFocus()
        keyboardController?.show()
    }
}

@Composable
fun RoundSearchView(onClick: () -> Unit = {}, content: @Composable () -> Unit = {}) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .background(ItmColors.white)
            .defaultMinSize(minHeight = 56.dp)
            .wrapContentHeight()
            .padding(16.dp),
        shadowElevation = AppBarDefaults.TopAppBarElevation,
        color = ItmColors.white,
        shape = RoundedCornerShape(ROUND_CORNER_PERCENT),
        border = BorderStroke(width = 1.dp, color = ItmColors.outline),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .clickable {
                    onClick()
                },
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SearchSuggestionPositionItem(aroundMeAction: () -> Unit) {
    ListItem(
        headlineText = { TextContentMR(stringResource(R.string.store_locator_around_me)) },
        leadingContent = {
            Icon(
                painter = painterResource(id = R.drawable.ic_address),
                contentDescription = null,
                tint = ItmColors.defaultTextColor,
            )
        },
        modifier = Modifier.clickable { aroundMeAction() },
    )
    ItmDivider()
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun SearchSuggestionTextItem(
    suggestion: String,
    addressSelectedAction: (textAddress: String) -> Unit,
) {
    ListItem(
        headlineText = { TextContentMR(labelString = suggestion) },
        modifier = Modifier.clickable { addressSelectedAction(suggestion) },
    )
    ItmDivider()
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun NoSuggestionTextItem() {
    ListItem(
        headlineText = {
            TextContentMR(
                labelString = stringResource(id = R.string.store_locator_no_suggestion_result),
                color = ItmColors.errorColor,
            )
        },
    )
    ItmDivider()
}
