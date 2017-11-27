package com.intermarche.moninter.domain.product.category

import org.parceler.Parcel
import org.parceler.ParcelConstructor

@Parcel(Parcel.Serialization.BEAN)
data class ProductCategory @ParcelConstructor constructor(val id: Int,
                                                          val name: String,
                                                          val imageUrl: String?,
                                                          val productCount: Int,
                                                          val hasSubCategories: Boolean)
