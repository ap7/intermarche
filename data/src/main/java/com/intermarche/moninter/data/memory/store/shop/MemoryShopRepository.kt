package com.intermarche.moninter.data.memory.store.shop

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.ShopRepository
import io.reactivex.Single


class MemoryShopRepository : ShopRepository {

    override fun getHomeShops(storeId: String): Single<HomeShops> {
        return Single.just(HomeShops(listOf(promotionShop, homeShop, homeShop, homeShop)))
    }

    override fun getShop(storeId: String, shopId: String, imageUrl: String?): Single<Shop> {
        return Single.just(shop)
    }

    override fun getProductsByCategory(storeId: String, query: Query): Single<ProductList> {
        return productListSuccess()
    }


    private fun productListSuccess() = Single.just(ProductList(5, 1, 1, (1..5).map { product }, emptyList()))
    private fun productListError() = Single.error<ProductList>(Exception())

    private val promotionShop = HomeShop("PROMOTIONS",
                                         "Economisez de la thune",
                                         "Economisez de la thune mais pas pareil",
                                         "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png")
    private val homeShop = HomeShop("123",
                                    "Mangez des pommes",
                                    "La pomme c'est bon, ya plein de pectine",
                                    "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/12552.png")

    private val product = Product(ean13 = "3571492480009",
                                  brand = "labeyrie",
                                  label = "Saumon fumé BIO",
                                  conditioning = "La barquette de 4 tranches ",
                                  volume = 130,
                                  initialPrice = 17.49,
                                  pricePerUnit = 17.49,
                                  firstQuantityIncrement = 1,
                                  quantityIncrement = 1,
                                  maxQuantityIncrementCount = 99,
                                  stock = 500,
                                  type = Product.ProductType.PUP,
                                  priceUnitLabel = "€/Kilo",
                                  imageUrl = "http://webresizer.com/images2/bird1_before.jpg",
                                  privateData = "private data",
                                  benefits = listOf(),
                                  isCumbersome = false,
                                  universeId = 1,
                                  shelveId = 1,
                                  familyId = 1,
                                  pictograms = emptyList(),
                                  isAvailableInStore = true,
                                  collector = null)


    private val categoryList = listOf(Shop.Category("-1", "Tous"), Shop.Category("976", "L'épicerie salée"))
    private val shop = Shop("123",
                            "Mangez des pommes",
                            "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/12552.png",
                            categoryList,
                            (1..5).map { product })


}
