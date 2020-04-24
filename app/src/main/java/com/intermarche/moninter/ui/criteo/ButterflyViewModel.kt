package com.intermarche.moninter.ui.criteo


import androidx.lifecycle.MutableLiveData
import com.criteo.storetailsdk.view.models.StoButterfly
import com.criteo.storetailsdk.view.models.StoFormat
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ui.shared.views.product.ButterFlyModel
import timber.log.Timber


class ButterflyViewModel(shoppingCart: ShoppingCart,
                         storesManager: UserStoresManager,
                         productSearchRepository: ProductSearchRepository) : StoFormatViewModel(shoppingCart, storesManager, productSearchRepository) {
    val stoFormat = MutableLiveData<ButterFlyModel>()


    override fun handleSotFormatsReceived(formats: MutableList<StoFormat>?) {
        formats?.filterIsInstance<StoButterfly>()?.firstOrNull()?.let {
            it.position = 0
            setButterflyButtons(it)
        } ?: kotlin.run {
            clearFormat()
        }
    }

    override fun onShoppingCartChanged(items: Collection<Item>) {
        val currentButterfly = stoFormat.value
        currentButterfly?.buttonsButterfly?.let {
            if (it.isNotEmpty()) {
                val buttons = mutableListOf<StoButtonContentModel>()
                it.forEach { oldStoButton: StoButtonContentModel ->
                    val button = oldStoButton.copy(itemShoppingCart = items.firstOrNull { item -> item.product.idProduit == oldStoButton.product?.idProduit })
                    buttons.add(button)
                }
                stoFormat.value = currentButterfly.copy(buttonsButterfly = buttons.toList())
            }
        }
    }

    private fun setButterflyButtons(butterflyFormat: StoButterfly) {
        val oldButterflyFormat = stoFormat.value
        val needUpdate = if (oldButterflyFormat == null) true else oldButterflyFormat.stoButterfly.uniqueID != butterflyFormat.uniqueID

        if (needUpdate) {
            val newButtons = ArrayList<StoButtonContentModel>()
            compositeDisposable.add(mapProductToButton(butterflyFormat.getButtonContentList())
                                            .subscribe({
                                                           newButtons.add(it)
                                                       },
                                                       {
                                                           Timber.e(it.toString())
                                                           stoFormat.value = ButterFlyModel(butterflyFormat, emptyList())
                                                       },
                                                       {

                                                           if (newButtons.isNotEmpty()) {
                                                               if (newButtons.none {
                                                                           it.product == null && it.stoButtonContent.isMandatory
                                                                       } && newButtons.all { it.product != null }) {

                                                                   newButtons.sortBy { it.stoButtonContent.position }
                                                                   stoFormat.value = ButterFlyModel(butterflyFormat, newButtons.toList())
                                                               } else {
                                                                   stoFormat.value = null
                                                               }
                                                           } else {
                                                               stoFormat.value = null
                                                           }
                                                       })
            )
        }

    }

    override fun clearFormat() {
        stoFormat.value = null
    }

}

