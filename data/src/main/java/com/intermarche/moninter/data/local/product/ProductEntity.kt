package com.intermarche.moninter.data.local.product

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Entity
import android.arch.persistence.room.PrimaryKey

@Entity(tableName = "pro_product")
data class ProductEntity(
        @PrimaryKey @ColumnInfo(name = "product_id") val ean13: String,
        @ColumnInfo(name = "brand") val brand: String?,
        @ColumnInfo(name = "label") val label: String,
        @ColumnInfo(name = "conditioning") val conditioning: String,
        @ColumnInfo(name = "volume") val volume: Int?,
        @ColumnInfo(name = "price") val price: Double,
        @ColumnInfo(name = "price_origin") val priceOrigin: Double?,
        @ColumnInfo(name = "min_quantity") val minQuantity: Int,
        @ColumnInfo(name = "max_quantity") val maxQuantity: Int,
        @ColumnInfo(name = "quantity_interval") val quantityInterval: Int,
        @ColumnInfo(name = "stock") val stock: Int?,
        @ColumnInfo(name = "type") val type: String,
        @ColumnInfo(name = "measure_unit") val measureUnit: String?,
        @ColumnInfo(name = "measure_unit_calculated_label") val measureUnitCalculatedLabel: String,
        @ColumnInfo(name = "measure_unit_calculated_ratio") val measureUnitCalculatedRatio: Int,
        @ColumnInfo(name = "measure_unit_calculated_price") val measureUnitCalculatedPrice: Double,
        @ColumnInfo(name = "countdown_discount") val countdownDiscount: Long?,
        @ColumnInfo(name = "image_url") val imageUrl: String?,
        @ColumnInfo(name = "private_data") val privateData: String?,
        @ColumnInfo(name = "stock_flag") val stockFlag: Boolean)
