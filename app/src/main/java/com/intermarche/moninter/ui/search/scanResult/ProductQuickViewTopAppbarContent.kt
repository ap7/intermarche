package com.intermarche.moninter.ui.search.scanResult

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.molecule.SearchUiConfig.TOP_APPBAR_HEIGHT_SIZE
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.CartComposeWithBadge
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.CartSummaryUiState
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.ItmCartSearchTopAppBar
import com.intermarche.moninter.ui.designsystem.organisms.topappbar.ToolbarSearchUiState

@Composable
fun ProductQuickViewTopAppbarContent(
    modifier: Modifier = Modifier,
    title: String,
    cartSummaryUiState: CartSummaryUiState?,
    searchState: ToolbarSearchUiState,
    onSearchRequest: () -> Unit = {},
    onScanBarCodeRequest: () -> Unit = {},
    onCartClickListener: () -> Unit = {},
) {
    Box(
        modifier = modifier
            .wrapContentWidth()
            .height(TOP_APPBAR_HEIGHT_SIZE)
            .background(ItmColors.white),
    ) {
        Row(
            modifier = Modifier
                .fillMaxHeight(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.displaySmall,
                text = title,
            )
            ItmCartSearchTopAppBar(
                modifier = Modifier,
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
