package com.intermarche.moninter.domain.product.category

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class ProductCategory(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val productCount: Int,
    val hasSubCategories: Boolean,
    val isPresentAlcoholProduct: Boolean? = null,
    val shopId: String? = null,
    val imageSquareUrl: String? = null
) : Parcelable

@Parcelize
@Keep
data class SimplifiedProductCategory(
    val id: Int,
    val name: String
) : Parcelable

@Keep
const val PROMO_SHOP_ID = "1332"

@Keep
val NEWS_SHOP_IDS = listOf("11961", "11805")

@Keep
const val MKP_UNIVERSE_ID = 12195
