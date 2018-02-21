package com.intermarche.moninter.data.memory.product.search

import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.utils.toList
import io.reactivex.Single
import org.threeten.bp.ZonedDateTime


class MemoryProductSearchRepository() : ProductSearchRepository {
    override fun searchProduct(query: Query): Single<ProductList> = benefitProductList(query)


    private fun benefitProductList(query: Query) = Single.create<ProductList> { emitter ->
        emitter.onSuccess(productList.toProductList(query.pageIndex))
    }
}

private val expirationDate = ZonedDateTime.now().plusDays(4)
private const val PRODUCT_PRICE = 20.0
private val amountImmediateReduction = ImmediateReduction(ImmediateReduction.Type.AMOUNT, 2.5, PRODUCT_PRICE, 2.5, expirationDate)
private val percentageImmediateReduction = ImmediateReduction(ImmediateReduction.Type.PERCENTAGE, 30.0, PRODUCT_PRICE, 6.0, expirationDate)
private val product = Product(ean13 = "3571492480009",
                              volume = 130,
                              brand = "labeyrie",
                              label = "Saumon fumé BIO",
                              conditioning = "La barquette de 4 tranches ",
                              initialPrice = PRODUCT_PRICE,
                              minQuantity = 1,
                              maxQuantity = 99,
                              stock = 500,
                              quantityInterval = 1,
                              priceUnitLabel = "€/Kilo",
                              unitRatio = 1000,
                              type = Product.ProductType.PUP,
                              imageUrl = "http://webresizer.com/images2/bird1_before.jpg",
                              privateData = "private data",
                              benefits = listOf())
private val productList = listOf<Benefit?>(percentageImmediateReduction,
                                           amountImmediateReduction,
                                           null).mapIndexed { index, item ->
    product.copy(
            ean13 = "$index",
            benefits = item?.toList() ?: emptyList())
}

private fun List<Product>.toProductList(lastPageIndex: Int) = ProductList(totalCount = size,
                                                                          lastPageIndex = lastPageIndex,
                                                                          totalPageCount = 1,
                                                                          products = this,
                                                                          filters = listOf())
