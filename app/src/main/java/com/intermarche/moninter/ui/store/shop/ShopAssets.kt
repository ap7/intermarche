package com.intermarche.moninter.ui.store.shop

import com.intermarche.moninter.R

fun thumbnailResId(shopId: String): Int? = when (shopId) {
    BIO_SHOP_ID -> R.drawable.img_shop_bio_thumbnail
    NEWS_SHOP_ID -> R.drawable.img_shop_news_thumbnail
    SUMMER_SHOP_ID -> R.drawable.img_shop_summer_thumbnail
    else -> null
}

fun headerResId(shopId: String): Int? = when (shopId) {
    PROMO_SHOP_ID -> R.drawable.img_shop_promo
    BIO_SHOP_ID -> R.drawable.img_shop_bio
    NEWS_SHOP_ID -> R.drawable.img_shop_news
    SUMMER_SHOP_ID -> R.drawable.img_shop_summer
    else -> null
}

private const val PROMO_SHOP_ID = "PROMOTIONS"
private const val BIO_SHOP_ID = "222"
private const val NEWS_SHOP_ID = "985"
private const val SUMMER_SHOP_ID = "2660"