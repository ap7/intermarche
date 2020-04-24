package com.intermarche.moninter.tools.criteo

import android.annotation.SuppressLint
import com.criteo.storetailsdk.extras.interfaces.StoRetrieverInterface
import com.criteo.storetailsdk.extras.models.StoProduct
import com.intermarche.moninter.domain.cart.CartType.ITM
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.details.GetProductDetailsInteractor
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import timber.log.Timber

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