package com.intermarche.moninter.ui.designsystem.molecule

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.AppBarDefaults
import androidx.compose.material.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumTouchTargetEnforcement
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.ui.designsystem.atoms.ItmDivider
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.molecule.SearchUiConfig.OPEN_KEYBOARD_DELAY
import com.intermarche.moninter.ui.designsystem.molecule.SearchUiConfig.SEARCH_ROUND_CORNER_PERCENT
import com.intermarche.moninter.ui.designsystem.molecule.SearchUiConfig.TOP_APPBAR_HEIGHT_SIZE
import kotlinx.coroutines.delay

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppBarSearchViewInteractiveExpanded(
    modifier: Modifier = Modifier,
    searchText: String = "",
    placeholderText: String = "",
    onSearchTextChanged: (String) -> Unit = {},
    onQuerySubmit: (String) -> Unit = {},
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    CompositionLocalProvider(LocalMinimumTouchTargetEnforcement provides false) {
        val keyboardController = LocalSoftwareKeyboardController.current
        val focusRequester = remember { FocusRequester() }
        BaseTopAppBarRoundSearch(modifier = modifier) {
            Row(
                modifier = Modifier
                    .fillMaxHeight(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SearchTextField(
                    modifier = Modifier.focusRequester(focusRequester),
                    value = searchText,
                    hintText = placeholderText,
                    onValueChange = onSearchTextChanged,
                    onQuerySubmit = onQuerySubmit,
                    enabled = enabled,
                    singleLine = true,
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                )

                if (enabled) {
                    LaunchedEffect(Unit) {
                        delay(OPEN_KEYBOARD_DELAY)
                        focusRequester.requestFocus()
                        keyboardController?.show()
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBarSearchExpanded(
    modifier: Modifier = Modifier,
    searchText: String = "",
    placeholderText: String = "",
    onSearchRequest: () -> Unit = {},
    onScanBarCodeRequest: () -> Unit = {},
    searchModifier: Modifier = Modifier,
) {
    BaseTopAppBarRoundSearch(
        modifier = modifier,
        onClick = onSearchRequest,
    ) {
        CompositionLocalProvider(LocalMinimumTouchTargetEnforcement provides false) {
            Row(
                modifier = searchModifier
                    .fillMaxHeight()
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
            ) {
                SearchTextField(
                    modifier = Modifier
                        .weight(1f),
                    value = searchText,
                    hintText = placeholderText,
                    enabled = false,
                )
                ItmDivider(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(1.dp),
                )
                IconButton(
                    modifier = Modifier,
                    onClick = onScanBarCodeRequest,
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = painterResource(drawable.ic_search_barcode_scan),
                        contentDescription = null,
                    )
                }
            }
        }
    }
}

@Composable
fun BaseTopAppBarRoundSearch(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    content: @Composable () -> Unit = {},
) {
    Surface(
        modifier = modifier
            .heightIn(max = 40.dp)
            .fillMaxHeight()
            .background(ItmColors.white),
        shadowElevation = AppBarDefaults.TopAppBarElevation,
        color = ItmColors.white,
        shape = RoundedCornerShape(SEARCH_ROUND_CORNER_PERCENT),
        border = BorderStroke(width = 1.dp, color = ItmColors.outline),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth()
                .clickable {
                    onClick()
                }
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            content()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun SearchTopAppBarExpandedPreview() {
    MonInterTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ItmColors.blueGrey),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TOP_APPBAR_HEIGHT_SIZE)
                    .background(ItmColors.white)
                    .padding(8.dp),
            ) {
                AppBarSearchViewInteractiveExpanded(modifier = Modifier.fillMaxWidth())
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TOP_APPBAR_HEIGHT_SIZE)
                    .background(ItmColors.white)
                    .padding(8.dp),
            ) {
                AppBarSearchViewInteractiveExpanded(searchText = "Chocolat")
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TOP_APPBAR_HEIGHT_SIZE)
                    .background(ItmColors.white)
                    .padding(8.dp),
            ) {
                AppBarSearchViewInteractiveExpanded(
                    placeholderText = "Lait, chocolas",
                    enabled = false,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TOP_APPBAR_HEIGHT_SIZE)
                    .background(ItmColors.white)
                    .padding(8.dp),
            ) {
                AppBarSearchExpanded(
                    modifier = Modifier,
                    placeholderText = "Lait, chocolas",
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TOP_APPBAR_HEIGHT_SIZE)
                    .background(ItmColors.white)
                    .padding(8.dp),
            ) {
                AppBarSearchExpanded(
                    searchText = "Search Text",
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(TOP_APPBAR_HEIGHT_SIZE)
                    .background(ItmColors.white)
                    .padding(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AppBarSearchExpanded(
                        Modifier
                            .padding(start = 8.dp)
                            .weight(1f),
                        searchText = "Search Text",
                    )

                    CompositionLocalProvider(LocalMinimumTouchTargetEnforcement provides false) {
                        IconButton(
                            onClick = { },
                        ) {
                            Icon(
                                modifier = Modifier.size(24.dp),
                                painter = painterResource(drawable.ic_search_barcode_scan),
                                contentDescription = null,
                            )
                        }
                    }

                    IconButton(
                        onClick = { },
                    ) {
                        Icon(
                            modifier = Modifier.size(24.dp),
                            painter = painterResource(drawable.ic_search_barcode_scan),
                            contentDescription = null,
                        )
                    }
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = painterResource(drawable.ic_search_barcode_scan),
                        contentDescription = null,
                    )
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = painterResource(drawable.ic_search_barcode_scan),
                        contentDescription = null,
                    )
                }
            }
        }
    }
}

object SearchUiConfig {
    const val OPEN_KEYBOARD_DELAY = 300L
    const val SEARCH_ROUND_CORNER_PERCENT = 48
    val TOP_APPBAR_HEIGHT_SIZE = 56.dp
}
