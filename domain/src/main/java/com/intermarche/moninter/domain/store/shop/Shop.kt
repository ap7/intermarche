package com.intermarche.moninter.domain.store.shop

import android.os.Parcelable
import androidx.annotation.Keep
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.PROMO_SHOP_ID
import kotlinx.parcelize.Parcelize

@Keep
data class HomeShops(private val shops: List<HomeShop>, var failedToRefresh: Boolean = false) {
    val promotionShop: HomeShop? = shops.firstOrNull { it.shopId == PROMOTION_SHOP_ID }
    val regularShops: List<HomeShop> = shops.filter {
        it.shopId != PROMOTION_SHOP_ID && it.images.mainImageUrl != null
    }
}

@Keep
data class HomeShop(
    val shopId: String,
    val title: String,
    val description: String?,
    val images: ShopImages,
) {

    data class ShopImages(
        val mainImageUrl: String?,
        val headerImageUrl: String?,
    )
}

@Parcelize
@Keep
data class Shop(
    val shopId: String,
    val title: String,
    val imageUrl: String?,
    val categories: List<Category>,
    val defaultCategoryProducts: List<Product>,
    val images: ShopImg,
    val prospectusIdAssociated: Long? = null,
    val campaignDesignation: String? = null,
) : Parcelable {

    @Parcelize
    @Keep
    data class ShopImg(
        val mainImageUrl: String?,
        val headerImageUrl: String?,
    ) : Parcelable

    @Parcelize
    @Keep
    data class Category(
        val id: String,
        val title: String,
        val productsCount: Int,
    ) : Parcelable
}

@Keep
const val PROMOTION_SHOP_ID = "PROMOTIONS"

@Keep
const val COMMUNITY_FAMILY_SHOP_ID = "2058"

@Keep
const val COMMUNITY_BABY_SHOP_ID = "3877"

fun isPromotionsById(shopId: String) = (shopId == PROMOTION_SHOP_ID) || (shopId == PROMO_SHOP_ID)

fun Shop.hasValidCategory(): Boolean =
    this.categories.any {
        it.productsCount > 0
    }
