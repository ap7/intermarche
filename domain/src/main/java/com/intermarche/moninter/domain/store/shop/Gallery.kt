package com.intermarche.moninter.domain.store.shop

import androidx.annotation.Keep

@Keep
data class Gallery(
    val id: String,
    val title: String,
    val text: String,
    val imageUrl: String,
    val shops: List<HomeShop>,
)

@Keep
data class HomeGalleries(
    val promoGallery: Gallery?,
    val homeGallery: Gallery?,
)
