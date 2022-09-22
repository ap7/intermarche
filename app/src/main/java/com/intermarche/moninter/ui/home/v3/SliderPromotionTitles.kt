package com.intermarche.moninter.ui.home.v3

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.intermarche.moninter.ui.designsystem.atoms.Chips
import com.intermarche.moninter.ui.designsystem.utils.ChipsState

@Composable
fun SliderPromotionTitles(
    titlesList: List<HomeShopTitleItem>,
    selectedHomeShopId: String?,
    onSelectedItem: (String) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(titlesList) { item ->
            Chips(
                label = item.title,
                contentDesc = item.title,
                onClick = {
                    onSelectedItem(item.id)
                },
                state = if (item.id == selectedHomeShopId) ChipsState.SELECTED else ChipsState.ENABLED
            )
        }
    }
}

data class HomeShopTitleItem(val title: String, val id: String)

@ExperimentalAnimationApi
@Preview(showBackground = true)
@Composable
fun SliderPromotionTitlesPreview() {
    val fakeTitlesList = listOf(
        HomeShopTitleItem("Toute nos promos", "id1"),
        HomeShopTitleItem("Du bio en promos", "id2"),
        HomeShopTitleItem("Le grand destockage", "id3"),
        HomeShopTitleItem("Les promos de nos paertenaires", "id4"),
        HomeShopTitleItem("Foire aux vins", "id5")

    )
    SliderPromotionTitles(fakeTitlesList, selectedHomeShopId = "1332", {})
}
