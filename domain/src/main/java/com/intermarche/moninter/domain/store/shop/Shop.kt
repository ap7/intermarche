package com.intermarche.moninter.domain.store.shop

import android.os.Parcelable
import com.intermarche.moninter.domain.product.Product
import kotlinx.android.parcel.Parcelize

data class HomeShops(private val shops: List<HomeShop>, var failedToRefresh: Boolean = false) {
    val promotionShop: HomeShop? = shops.firstOrNull { it.shopId == PROMOTION_SHOP_ID }
    val regularShops: List<HomeShop> = shops.filter {
        it.shopId != PROMOTION_SHOP_ID && it.images.mainImageUrl != null
    }
}

data class HomeShop(val shopId: String,
                    val title: String,
                    val description: String?,
                    val images: ShopImages) {

    data class ShopImages(val mainImageUrl: String?,
                          val headerImageUrl: String?)
}


@Parcelize
data class Shop(val shopId: String,
                val title: String,
                val imageUrl: String?,
                val categories: List<Category>,
                val defaultCategoryProducts: List<Product>,
                val images : ShopImg) : Parcelable {

    @Parcelize
    data class ShopImg(val mainImageUrl: String?,
                          val headerImageUrl: String?) : Parcelable

    @Parcelize
    data class Category(val id: String,
                        val title: String,
                        val productsCount: Int) : Parcelable
}

const val PROMOTION_SHOP_ID = "PROMOTIONS"

fun isPromotionsById(shopId: String) = shopId == PROMOTION_SHOP_ID
