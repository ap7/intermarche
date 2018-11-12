package com.intermarche.moninter.domain.store.shop

import android.os.Parcelable
import com.intermarche.moninter.domain.product.Product
import kotlinx.android.parcel.Parcelize

data class HomeShops(private val shops: List<HomeShop>, var failedToRefresh: Boolean = false) {
    val promotionShop: HomeShop? = shops.firstOrNull { it.title == PROMOTION_SHOP_TITLE }
    val regularShops: List<HomeShop> = shops.filter {
        it.title != PROMOTION_SHOP_TITLE && it.imageUrl != null
    }
}

data class HomeShop(val shopId: String,
                    val title: String,
                    val description: String?,
                    val imageUrl: String?)

@Parcelize
data class Shop(val shopId: String,
                val title: String,
                val imageUrl: String?,
                val categories: List<Category>,
                val defaultCategoryProducts: List<Product>) : Parcelable {

    @Parcelize
    data class Category(val id: String,
                        val title: String) : Parcelable
}

private const val PROMOTION_SHOP_TITLE = "PROMOTIONS"

fun isPromotionsById(shopId: String) = shopId == PROMOTION_SHOP_TITLE
