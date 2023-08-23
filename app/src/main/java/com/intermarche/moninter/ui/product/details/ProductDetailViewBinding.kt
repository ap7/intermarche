package com.intermarche.moninter.ui.product.details

import android.view.View
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.databinding.BindingAdapter
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme
import com.intermarche.moninter.ui.product.details.TaxType.DEEE
import com.intermarche.moninter.ui.product.details.TaxType.PRIVATE_COPY
import com.intermarche.moninter.ui.product.productcell.CellProductActions
import com.intermarche.moninter.ui.product.productcell.CellProductUiState
import kotlinx.coroutines.flow.asStateFlow

@Suppress("LongMethod")
@BindingAdapter("bindProductDetailFooter")
fun bindProductDetailFooter(view: View, productDetailsViewModel: ProductDetailsViewModel?) {
    val composeView = view as? ComposeView
    if (composeView != null && productDetailsViewModel != null) {
        val listener: (CellProductActions, CellProductUiState) -> Unit =
            { cellProductActions, _ ->
                when (cellProductActions) {
                    CellProductActions.ADD_CART -> productDetailsViewModel.addToCart()
                    CellProductActions.ADD_CART_QUANTITY ->
                        productDetailsViewModel.openQuantityPicker()
                    CellProductActions.ALTERNATIVES -> {
                        productDetailsViewModel.onRecommendation()
                    }
                    CellProductActions.DELETE,
                    CellProductActions.PRODUCT,
                    CellProductActions.SHOPPING_LIST,
                    CellProductActions.COMMENT,
                    -> Unit
                }
            }

        composeView.setContent {
            MonInterTheme {
                val benefitState =
                    productDetailsViewModel.benefitsFlow.asStateFlow().collectAsStateWithLifecycle()
                val productUiState =
                    productDetailsViewModel.productCellFlow.asStateFlow().collectAsStateWithLifecycle()
                val isPriceVisible = productDetailsViewModel.priceVisibility.collectAsStateWithLifecycle()
                val ecoTax = productDetailsViewModel.ecoTaxPrice.collectAsStateWithLifecycle()
                val privateCopyTax = productDetailsViewModel.privateCopyTax.collectAsStateWithLifecycle()

                val currentlyBenefit = remember {
                    derivedStateOf {
                        benefitState.value.filterNot { it is CurrentlyBenefit }
                    }
                }
                val taxesPrices = remember {
                    derivedStateOf {
                        if (isPriceVisible.value) {
                            val list = mutableListOf<TaxPriceData>()
                            ecoTax.value?.let {
                                list.add(it.toString().toTaxPriceData(DEEE))
                            }
                            privateCopyTax.value?.let {
                                list.add(it.toString().toTaxPriceData(PRIVATE_COPY))
                            }
                            list
                        } else {
                            emptyList()
                        }
                    }
                }
                val showCustomOffer = productDetailsViewModel.hasCustomOffer.collectAsStateWithLifecycle()
                val showProspectus = productDetailsViewModel.mentionProspectusVisibility

                ProductDetailFooterCompose(
                    benefits = currentlyBenefit.value,
                    state = productUiState.value,
                    taxPrices = taxesPrices.value,
                    showCustomOffer = showCustomOffer.value,
                    showProspectusMention = showProspectus,
                    listener = listener,
                    taxListener = productDetailsViewModel::onTaxClicked,
                )
            }
        }
    }
}
