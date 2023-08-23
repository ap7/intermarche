package com.intermarche.moninter.ui.search.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.molecule.AppBarSearchViewInteractiveExpanded
import com.intermarche.moninter.ui.designsystem.molecule.SearchUiConfig.TOP_APPBAR_HEIGHT_SIZE
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.CartComposeWithBadge
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.CartSummaryUiState

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SearchInteractiveTopAppBar(
    modifier: Modifier = Modifier,
    cartSummaryUiState: CartSummaryUiState? = null,
    searchState: SearchToolBarUiState,
    onQuerySubmit: (String) -> Unit = {},
    onQueryTextChange: (String) -> Unit = {},
    onOpenSearchInput: () -> Unit = {},
    onCartClickListener: () -> Unit = {},
) {
    val keyboardController = LocalSoftwareKeyboardController.current
    val currentInputValue by remember(searchState) {
        derivedStateOf { searchState.currentSearchInput }
    }
    Box(
        modifier = modifier
            .wrapContentWidth()
            .height(TOP_APPBAR_HEIGHT_SIZE)
            .background(ItmColors.white),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (searchState.isSearchMode) {
                // here interactive Search
                val onQuerySubmitAction: (String) -> Unit = {
                    if (it.isNotBlank()) {
                        onQuerySubmit(currentInputValue)
                    }
                    keyboardController?.hide()
                }
                AppBarSearchViewInteractiveExpanded(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 4.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
                    searchText = searchState.currentSearchInput,
                    placeholderText = stringResource(id = R.string.search_query_hint),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = ImeAction.Search,
                    ),
                    keyboardActions = KeyboardActions(onSearch = {
                        onQuerySubmitAction(currentInputValue)
                    }),
                    onSearchTextChanged = {
                        onQueryTextChange.invoke(it)
                    },
                    onQuerySubmit = onQuerySubmitAction,

                )
            } else if (searchState.isEcommerceAvailable) {
                // title/searchIcon/ cart
                Text(
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.displaySmall,
                    text = "\"${searchState.searchTerms}\"",
                )
                IconButton(
                    onClick = onOpenSearchInput,
                ) {
                    Icon(
                        painter = painterResource(drawable.ic_search_filled),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
                cartSummaryUiState?.let {
                    CartComposeWithBadge(
                        cartState = it,
                        onCartClickListener = onCartClickListener,
                    )
                }
            }
        }
    }
}
