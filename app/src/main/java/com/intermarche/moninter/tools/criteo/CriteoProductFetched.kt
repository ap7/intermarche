package com.intermarche.moninter.tools.criteo

import com.criteo.storetailsdk.extras.models.StoProduct
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.ui.shared.views.product.getProductIdStoTracker


object CriteoProductFetched {
    private val productFetched = mutableMapOf<String, StoProduct>()
    private fun addProduct(product: Product) {
        productFetched[product.getProductIdStoTracker()] = product.toStoProduct()
    }

    fun addList(products: List<Product>) {
        products.forEach {
            addProduct(it)
        }
    }

    fun getStoProductById(id: String): StoProduct? {
        return productFetched[id]
    }


}

fun Product.toStoProduct(quantity: Int? = null): StoProduct {
    val stoProduct = StoProduct()
    stoProduct.id = this.idProduit
    stoProduct.price = this.price
    stoProduct.name = this.label
    stoProduct.isAvailable = this.isAvailable && this.isAvailableInStore ?: false
    quantity?.let {
        stoProduct.quantity = it
    }
    return stoProduct
}