package com.intermarche.moninter.data.local.product

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Entity
import android.arch.persistence.room.PrimaryKey

@Entity(tableName = "product")
data class ProductEntity(
        @PrimaryKey @ColumnInfo(name = "product_id") val ean13: String,
        @ColumnInfo(name = "brand") val brand: String?,
        @ColumnInfo(name = "label") val label: String,
        @ColumnInfo(name = "conditioning") val conditioning: String,
        @ColumnInfo(name = "volume") val volume: Int,
        @ColumnInfo(name = "initial_price") val initialPrice: Double,
        @ColumnInfo(name = "price_per_unit") val pricePerUnit: Double,
        @ColumnInfo(name = "price_unit_label") val pricePerUnitLabel: String,
        @ColumnInfo(name = "min_quantity") val minQuantity: Int,
        @ColumnInfo(name = "max_quantity") val maxQuantity: Int,
        @ColumnInfo(name = "quantity_interval") val quantityInterval: Int,
        @ColumnInfo(name = "stock") val stock: Int,
        @ColumnInfo(name = "is_substitutable") val isSubstitutable: Boolean,
        @ColumnInfo(name = "type") val type: String,
        @ColumnInfo(name = "image_url") val imageUrl: String?,
        @ColumnInfo(name = "private_data") val privateData: String?,
        @ColumnInfo(name = "is_cumbersome") val isCumbersome: Boolean,
        @ColumnInfo(name = "universe_id") val universeId: Int,
        @ColumnInfo(name = "shelve_id") val shelveId: Int,
        @ColumnInfo(name = "family_id") val familyId: Int,
        @ColumnInfo(name = "is_available_store") val isAvailableInStore: Boolean,
        @ColumnInfo(name = "is_collector") val isCollector: Boolean,
        @ColumnInfo(name = "collector_label") val collectorLabel: String?,
        @ColumnInfo(name = "collector_point") val collectorPoint: Int,
        @ColumnInfo(name = "collector_icon") val collectorIcon: String?
)

