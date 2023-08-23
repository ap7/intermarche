package com.intermarche.moninter.ui.store.storeLocator.address.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.foundations.ItmColors
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.designsystem.foundations.TextContentMR

@Preview
@Composable
fun PreviewRoundSearchView() {
    MonInterTheme {
        RoundSearchView {
            TextContentMR(
                "Seach View Sample",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp),

            )
        }
    }
}

@Preview
@Composable
fun PreviewStoreLocatorSearchBar() {
    MonInterTheme {
        SearchAppBar("test")
    }
}

@Preview
@Composable
fun PreviewList() {
    MonInterTheme {
        LazyColumn(modifier = Modifier.background(ItmColors.white)) {
            item {
                SearchSuggestionPositionItem() { }
            }
            items(items = listOf("Item2", "Item3")) { value ->
                SearchSuggestionTextItem(value) {}
            }
            item {
                NoSuggestionTextItem()
            }
        }
    }
}
