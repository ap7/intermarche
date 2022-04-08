package com.intermarche.moninter.ui.offers

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.R

@Preview
@Composable
fun previewCell() {
    CustomOffersList(
        CustomOffersUIData(
            true,
            arrayListOf(
                CustomOfferUIData(
                    "ssf",
                    Pair("24%", R.string.custom_offers_discount_value_percentage),
                    R.string.custom_offers_discount_type_immediate,
                    0,
                    "Café l'or Espresso",
                    3,
                    8,
                    35,
                    "1",
                    true
                ),
                CustomOfferUIData(
                    "ssf",
                    Pair("42€", R.string.custom_offers_discount_value_currency),
                    R.string.custom_offers_discount_type_immediate,
                    0,
                    "Café l'or Espresso",
                    3,
                    8,
                    35,
                    "1",
                    false
                ),
                CustomOfferUIData(
                    "ssf",
                    Pair("16%", R.string.custom_offers_discount_value_percentage),
                    R.string.custom_offers_discount_type_loyalty,
                    0,
                    "Café l'or Espresso",
                    3,
                    8,
                    35,
                    "1",
                    true
                ),
                CustomOfferUIData(
                    "ssf",
                    Pair("38€", R.string.custom_offers_discount_value_currency),
                    R.string.custom_offers_discount_type_loyalty,
                    0,
                    "Café l'or Espresso",
                    3,
                    8,
                    35,
                    "1",
                    false
                ),
                CustomOfferUIData(
                    "ssf",
                    Pair("12%", R.string.custom_offers_discount_value_percentage),
                    R.string.custom_offers_discount_type_package,
                    2,
                    "Café l'or Espresso",
                    3,
                    8,
                    35,
                    "1",
                    true
                ),
                CustomOfferUIData(
                    "ssf",
                    Pair("75€", R.string.custom_offers_discount_value_currency),
                    R.string.custom_offers_discount_type_package,
                    3,
                    "Café l'or Espresso",
                    3,
                    8,
                    35,
                    "1",
                    false
                ),
            )
        )
    ) {
    }
}

@Preview
@Composable
fun previewEmptyCellNoEcommerce() {
    CustomOffersList(CustomOffersUIData(false, emptyList())) {}
}

@Preview
@Composable
fun previewEmptyCellEcommerce() {
    CustomOffersList(CustomOffersUIData(true, emptyList())) {}
}
