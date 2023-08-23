package com.intermarche.moninter.ui.offers

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.advantages.CustomOffer
import com.intermarche.moninter.domain.advantages.CustomOfferDiscount
import com.intermarche.moninter.domain.advantages.CustomOfferType
import com.intermarche.moninter.domain.advantages.CustomOfferUnit
import org.threeten.bp.LocalDateTime
import org.threeten.bp.Month

val customOfferPreview = CustomOffer(
    "",
    "",
    LocalDateTime.of(2022, Month.NOVEMBER, 17, 19, 30, 40),
    LocalDateTime.of(2022, Month.NOVEMBER, 17, 19, 30, 40),
    0L,
    0L,
    CustomOfferDiscount(CustomOfferType.IMMEDIATE, CustomOfferUnit.PERCENT, 0.0, 0L),
    emptyList(),
    "",
    false,
)

val offerUiDataPreview = CustomOfferUIData(
    "ssf",
    Pair("75€", R.string.custom_offers_discount_value_currency),
    R.string.custom_offers_discount_type_package,
    3,
    "Café l'or Espresso",
    3,
    "03/06/2022",
    8,
    35,
    35,
    "1",
    false,
    0,
    customOfferPreview,
    CustomOfferUnavailabilityType.MAX_USES_REACHED,
    "22/11/2022",
)

@Preview
@Composable
fun previewOffersList() {
    CustomOffersList(CustomOffersUIData(true, 10, arrayListOf(offerUiDataPreview))) {}
}

@Preview
@Composable
fun previewEmptyCellNoEcommerce() {
    CustomOffersList(CustomOffersUIData(false, 0, emptyList())) {}
}

@Preview
@Composable
fun previewEmptyCellEcommerce() {
    CustomOffersList(CustomOffersUIData(true, 5, emptyList())) {}
}
