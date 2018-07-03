package com.intermarche.moninter.data.memory.product.search

import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProspectusBenefit
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.utils.toList
import io.reactivex.Single
import org.threeten.bp.ZonedDateTime


class MemoryProductSearchRepository() : ProductSearchRepository {
    override fun usualProducts(accountId: String): Single<List<Product>> {
        return Single.just(listOf())
    }

    override fun searchProduct(storeId: String, query: Query): Single<ProductList> = benefitProductList(query)


    private fun benefitProductList(query: Query) = Single.create<ProductList> { emitter ->
        emitter.onSuccess(productList.toProductList(query.pageIndex))
    }
}

private val expirationDate = ZonedDateTime.now().plusDays(4)
private const val PRODUCT_PRICE = 20.0
private val amountImmediateReduction = ImmediateReduction(BenefitType.AMOUNT, 2.5, 2.5, 3, expirationDate)
private val percentageImmediateReduction = ImmediateReduction(BenefitType.PERCENTAGE, 30.0, 6.0, 3, expirationDate)
private val amountLoyaltyCardBenefit = LoyaltyCardBenefit(BenefitType.AMOUNT, 1.5, 1.5, 3, expirationDate)
private val percentageLoyaltyCardBenefit = LoyaltyCardBenefit(BenefitType.PERCENTAGE, 30.0, 6.0, 3, expirationDate)
private val percentageBundleDiscount = BundleDiscount(BundleDiscount.Type.PERCENTAGE, 60.0, 12.0, 3, 3, expirationDate)
private val amountBundleDiscount = BundleDiscount(BundleDiscount.Type.AMOUNT, 2.5, 2.5, 3, 3, expirationDate)
private val unitBundleDiscount = BundleDiscount(BundleDiscount.Type.UNIT, 1.0, PRODUCT_PRICE, 3, 3, expirationDate)
private val prospectusBenefit = ProspectusBenefit(3, expirationDate)


private val product = Product(ean13 = "3571492480009",
                              brand = "labeyrie",
                              label = "Saumon fumé BIO",
                              conditioning = "La barquette de 4 tranches ",
                              volume = 130,
                              initialPrice = PRODUCT_PRICE,
                              pricePerUnit = PRODUCT_PRICE,
                              firstQuantityIncrement = 1,
                              quantityIncrement = 1,
                              maxQuantityIncrementCount = 99,
                              stock = 500,
                              type = Product.ProductType.PUP,
                              priceUnitLabel = "€/Kilo",
                              imageUrl = "http://webresizer.com/images2/bird1_before.jpg",
                              privateData = "private data",
                              isCumbersome = false,
                              benefits = listOf(),
                              universeId = 1,
                              shelveId = 1,
                              familyId = 1,
                              pictograms = emptyList())

private val productList = listOf(percentageImmediateReduction,
                                 amountImmediateReduction,
                                 percentageLoyaltyCardBenefit,
                                 amountLoyaltyCardBenefit,
                                 percentageBundleDiscount,
                                 amountBundleDiscount,
                                 unitBundleDiscount,
                                 prospectusBenefit,
                                 null).mapIndexed { index, item ->
    product.copy(ean13 = "$index",
                 benefits = item?.toList() ?: emptyList())
}

private fun List<Product>.toProductList(lastPageIndex: Int) = ProductList(totalCount = size,
                                                                          lastPageIndex = lastPageIndex,
                                                                          totalPageCount = 1,
                                                                          products = this,
                                                                          filters = listOf())
