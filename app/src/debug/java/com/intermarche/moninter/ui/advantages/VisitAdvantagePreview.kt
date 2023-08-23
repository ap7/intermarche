package com.intermarche.moninter.ui.advantages

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.ui.account.management.discount.CreateMonthDiscount
import com.intermarche.moninter.ui.account.management.discount.VisitDiscountUIData

@Preview
@Composable
fun NoVisitAdvantagesPreview() {
    CreateMonthDiscount(
        noVisitsAdvantages,
    )
}

@Preview
@Composable
fun SomeVisitsAdvantagesPreview() {
    CreateMonthDiscount(
        someVisitsAdvantages,
    )
}

@Preview
@Composable
fun FullVisitsAdvantagesPreview() {
    CreateMonthDiscount(
        fullVisitsAdvantages,
    )
}

@Preview
@Composable
fun EmptyVisitsAdvantagesPreview() {
    CreateMonthDiscount(
        VisitDiscountUIData(),
    )
}
