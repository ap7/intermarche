package com.intermarche.moninter.data.network.product.shops

import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.search.ProductSearchFilterJson
import com.intermarche.moninter.data.network.product.search.toFilterType
import com.intermarche.moninter.data.network.product.toProduct
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor.GalleryType.HOME
import com.intermarche.moninter.domain.store.shop.GetGalleryInteractor.GalleryType.PROMOTIONS
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.HomeShop.ShopImages
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.Shop.ShopImg

fun ShopsLightJson.toHomeShops() = HomeShops(shops = shops.map { it.toHomeShop() })

fun ShopLightJson.toHomeShop() = HomeShop(shopId = shopId,
                                          title = title,
                                          description = if (description.isNullOrBlank()) null else description,
                                          images = ShopImages(imageUrls?.shopMain, imageUrls?.shopHeader))

fun ShopJson.toShop(imageUrl: String?, isCurrentBenefitEnabled: Boolean = false, isGoodDealEnabled: Boolean = false, scoreLevels: List<ScoreLevel>) = Shop(shopId = shopId,
                                                                                                                                                           title = title,
                                                                                                                                                           imageUrl = imageUrl,
                                                                                                                                                           categories = categories.map { it.toCategory() },
                                                                                                                                                           defaultCategoryProducts = defaultCategoryProducts.toShopProducts(isCurrentBenefitEnabled = isCurrentBenefitEnabled, isGoodDealEnabled = isGoodDealEnabled, scoreLevels = scoreLevels),
                                                                                                                                                           images = ShopImg(imageUrls?.shopMain, imageUrls?.shopHeader))


fun ShopJson.CategoryLightJson.toCategory() = Shop.Category(id = id, title = title, productsCount = productsCount)

fun ShopJson.CategoryJson.toProductList(newTotalCountProduct: Int = 0, currentPage: Int = 0, withFilter: Boolean = false, isCurrentBenefitEnabled: Boolean = false, isGoodDealEnabled: Boolean = false, scoreLevels: List<ScoreLevel> = emptyList()) =
        ProductList(totalCount = metadata?.totalProductCount ?: newTotalCountProduct,
                    lastPageIndex = metadata?.currentPage ?: currentPage,
                    totalPageCount = metadata?.totalPages ?: 1,
                    products = products?.toShopProducts(withFilter, isCurrentBenefitEnabled, isGoodDealEnabled = isGoodDealEnabled, scoreLevels = scoreLevels)
                            ?: emptyList(),
                    filters = filters?.map { it.toFilter() } ?: emptyList())

private fun List<ProductJson>.toShopProducts(withFilter: Boolean = true, isCurrentBenefitEnabled: Boolean, isGoodDealEnabled: Boolean, scoreLevels: List<ScoreLevel>): List<Product> {
    return if (withFilter) {
        asSequence()
                .map { it.toProduct(scoreLevels) }
                .filterNot { !it.isAvailable && it.hasBenefit }.toList()
    } else asSequence()
            .map { it.toProduct(scoreLevels) }.toList()
}


private fun ProductSearchFilterJson.toFilter() = Query.Filter(id = id,
                                                              type = type.toFilterType(),
                                                              name = name,
                                                              productCount = productCount)

fun ShopGaleriesJson.toGalleries(): HomeGalleries {

    return HomeGalleries(promoGallery = galleries.firstOrNull { it.id == PROMOTIONS.idName }?.toGallery(),
                         homeGallery = galleries.firstOrNull { it.id == HOME.idName }?.toGallery())
}

fun ShopGalleryJson.toGallery() = Gallery(id = id,
                                          title = title,
                                          text = text,
                                          imageUrl = imageUrl,
                                          shops = shops.map { it.toHomeShop() }
)


