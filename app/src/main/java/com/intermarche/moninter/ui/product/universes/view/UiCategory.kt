package com.intermarche.moninter.ui.product.universes.view

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.ui.shared.widget.MixedDelegate

data class UiCategory(val category: ProductCategory) : MixedDelegate.Item {
    val name: String = category.name
    val imageResId: Int? = category.localImageResId
    override val viewType = R.id.type_universe_regular
}

val ProductCategory.localImageResId: Int?
    get() = when (id) {
        3516 -> R.drawable.bg_universe_bio
        288 -> R.drawable.bg_universe_baby
        2212 -> R.drawable.bg_universe_milk_products
        2214 -> R.drawable.bg_universe_fruits_vegetables
        2217 -> R.drawable.bg_universe_fresh_food
        262 -> R.drawable.bg_universe_frozen
        2213 -> R.drawable.bg_universe_savory_grocery
        2874 -> R.drawable.bg_universe_sweet_groceries
        159 -> R.drawable.bg_universe_drinks
        486 -> R.drawable.bg_universe_animals
        2875 -> R.drawable.bg_universe_beauty
        2215 -> R.drawable.bg_universe_housekeeping
        637 -> R.drawable.bg_universe_home
        else -> null
    }
val ProductCategory.localSmallImageResId: Int?
    get() = when (id) {
        3516 -> R.drawable.bg_universe_bio_small
        288 -> R.drawable.bg_universe_baby_small
        2212 -> R.drawable.bg_universe_milk_products_small
        2214 -> R.drawable.bg_universe_fruits_vegetables_small
        2217 -> R.drawable.bg_universe_fresh_food_small
        262 -> R.drawable.bg_universe_frozen_small
        2213 -> R.drawable.bg_universe_savory_grocery_small
        2874 -> R.drawable.bg_universe_sweet_groceries_small
        159 -> R.drawable.bg_universe_drinks_small
        486 -> R.drawable.bg_universe_animals_small
        2875 -> R.drawable.bg_universe_beauty_small
        2215 -> R.drawable.bg_universe_housekeeping_small
        637 -> R.drawable.bg_universe_home_small
        else -> null
    }
