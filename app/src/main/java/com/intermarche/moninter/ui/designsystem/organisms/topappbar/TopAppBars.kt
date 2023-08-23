package com.intermarche.moninter.ui.designsystem.organisms.topappbar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumTouchTargetEnforcement
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.molecule.AppBarSearchExpanded
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.SearchType.SCAN_ONLY
import com.intermarche.moninter.ui.shared.logic.SearchType.TEXT_AND_SCAN

@Composable
fun ShoppingCartTopAppBarContent(
    modifier: Modifier = Modifier,
    cartSummaryUiState: CartSummaryUiState?,
    searchState: ToolbarSearchUiState,
    onSearchRequest: () -> Unit = {},
    onScanBarCodeRequest: () -> Unit = {},
    onCartClickListener: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .wrapContentWidth()
            .height(56.dp)
            .background(ItmColors.white),
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight()
                .then(
                    if (searchState.isExpanded) {
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp)
                    } else {
                        Modifier.wrapContentWidth()
                    },
                ),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ItmCartSearchTopAppBar(
                modifier = Modifier.weight(1f),
                searchState = searchState,
                onSearchRequest = onSearchRequest,
                onScanBarCodeRequest = onScanBarCodeRequest,
            )
            if (cartSummaryUiState != null) {
                CartComposeWithBadge(
                    cartState = cartSummaryUiState,
                    onCartClickListener = onCartClickListener,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItmCartSearchTopAppBar(
    modifier: Modifier,
    searchState: ToolbarSearchUiState,
    onSearchRequest: () -> Unit,
    onScanBarCodeRequest: () -> Unit,
) {
    searchState.type?.takeIf { searchState.isEnabled }?.run {
        if (searchState.isExpanded && this == TEXT_AND_SCAN) {
            AppBarSearchExpanded(
                modifier = modifier,
                searchText = searchState.searchValue,
                placeholderText = stringResource(id = string.search_query_hint),
                onSearchRequest = onSearchRequest,
                onScanBarCodeRequest = onScanBarCodeRequest,
            )
        } else {
            val action = when (this) {
                SCAN_ONLY -> onScanBarCodeRequest
                TEXT_AND_SCAN -> onSearchRequest
            }
            CompositionLocalProvider(LocalMinimumTouchTargetEnforcement provides false) {
                IconButton(
                    modifier = Modifier,
                    onClick = action,
                ) {
                    Icon(
                        modifier = Modifier.size(24.dp),
                        painter = painterResource(this.iconToolBar),
                        tint = ItmColors.defaultTextColor,
                        contentDescription = null,
                    )
                }
            }
        }
    }
}

data class ToolbarSearchUiState(
    val searchValue: String = "",
    val isExpanded: Boolean = false,
    val type: SearchType? = null,
    val isEnabled: Boolean = true,
)
