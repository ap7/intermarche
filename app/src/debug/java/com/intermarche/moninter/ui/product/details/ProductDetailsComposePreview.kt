package com.intermarche.moninter.ui.product.details

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.productcell.benefitRiDevise

@Preview
@Composable
fun PreviewProductDetailsComposable() {
    val benefits = listOf(
        benefitRiDevise,
        benefitRiDevise,
        benefitRiDevise,
        benefitRiDevise,
        benefitRiDevise,
        benefitRiDevise,
    )

    MonInterTheme {
        Box(modifier = Modifier.fillMaxWidth()) {
            ProductDetailFooterBenefitPriceBlocCompose(
                benefits,
                state = null,
                listener = { _, _ -> },
            )
        }
    }
}

@Preview
@Composable
fun PreviewSingleProductDetailsComposable() {
    val twoBenifit = listOf(benefitRiDevise)

    MonInterTheme {
        Box(modifier = Modifier.fillMaxWidth()) {
            ProductDetailFooterBenefitPriceBlocCompose(
                twoBenifit,
                state = null,
                listener = { _, _ -> },
            )
        }
    }
}
