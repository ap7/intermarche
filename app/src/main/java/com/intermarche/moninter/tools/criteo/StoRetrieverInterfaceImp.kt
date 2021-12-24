package com.intermarche.moninter.tools.criteo

import android.annotation.SuppressLint
import com.criteo.storetailsdk.extras.interfaces.StoRetrieverInterface
import com.criteo.storetailsdk.extras.models.StoProduct
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart

class StoRetrieverInterfaceImp(private val shoppingCart: ShoppingCart) : StoRetrieverInterface {
    override fun stoGetBasketProducts(): MutableList<StoProduct> {
        return shoppingCart.getItems(ITM)
            .map {
                it.product.toStoProduct(quantity = it.quantityIncrementCount)
            }.toMutableList()
    }

    @SuppressLint("CheckResult")
    override fun stoGetStoProductsByIds(productIds: MutableList<String>): MutableList<StoProduct> {
        val stoProducts = mutableListOf<StoProduct>()
        productIds.forEach {
            val product = CriteoProductFetched.getStoProductById(it)
            if (product != null) {
                stoProducts.add(product)
            }
        }

        return stoProducts
    }

    @SuppressLint("CheckResult")
    override fun stoGetStoProductById(productId: String): StoProduct? {

        return CriteoProductFetched.getStoProductById(productId)
    }
}
