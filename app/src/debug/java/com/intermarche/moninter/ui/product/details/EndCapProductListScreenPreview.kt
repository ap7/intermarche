package com.intermarche.moninter.ui.product.details

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.families.endcaps.EndCapBottomSheetContent
import com.intermarche.moninter.ui.product.families.endcaps.RoundModalBottomSheetCompose
import com.intermarche.moninter.ui.product.productcell.previewCell1
import com.intermarche.moninter.ui.product.productcell.previewCell2
import com.intermarche.moninter.ui.store.shop.defaultList.ProductListData
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
@Preview
fun BottomSheetPreview() {
    MonInterTheme {
        val productListFixture = ProductListData(
            list = listOf(previewCell1, previewCell2),
            isUserSignIn = true,
            isPresentAlcoholProduct = true,
        )
        EndCapBottomSheetContent(productListFixture)
    }
}

@Preview
@Composable
fun PreviewScreen() {
    MonInterTheme {
        val state = MutableStateFlow(false)
        RoundModalBottomSheetCompose(state) {
            val productListFixture = ProductListData(
                list = listOf(previewCell1, previewCell2),
                isUserSignIn = true,
            )
            EndCapBottomSheetContent(productListFixture)
        }

        LaunchedEffect(key1 = Unit, block = {
            delay(2000)
            state.emit(true)
        })
    }
}
