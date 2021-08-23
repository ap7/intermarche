package com.intermarche.moninter.domain.product.category

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ProductCategory(val id: Int,
                           val name: String,
                           val imageUrl: String?,
                           val productCount: Int,
                           val hasSubCategories: Boolean,
                           val imageHome: String? = null,
                           val isPresentAlcoholProduct: Boolean? = null,
                           val gridImageUrl: String? = null) : Parcelable

@Parcelize
data class SimplifiedProductCategory(val id: Int,
                                     val name: String) : Parcelable
