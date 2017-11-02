package com.intermarche.moninter.ui.store

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.utils.CharSequenceParcelConverter
import org.parceler.Parcel
import org.parceler.ParcelConstructor
import org.parceler.ParcelPropertyConverter


@Parcel(Parcel.Serialization.BEAN)
data class StoreModel @ParcelConstructor constructor(val product: Product,
                                                     val quantity: Int,
                                                     @ParcelPropertyConverter(CharSequenceParcelConverter::class)
                                                     val description: CharSequence,
                                                     @ParcelPropertyConverter(CharSequenceParcelConverter::class)
                                                     val price: CharSequence,
                                                     @ParcelPropertyConverter(CharSequenceParcelConverter::class)
                                                     val unitMeasurePrice: CharSequence)
