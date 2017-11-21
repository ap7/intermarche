package com.intermarche.moninter.data.local

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Dao
import android.arch.persistence.room.Entity
import android.arch.persistence.room.Insert
import android.arch.persistence.room.OnConflictStrategy
import android.arch.persistence.room.PrimaryKey
import android.arch.persistence.room.Query
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.product.Product.ProductType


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

@Dao
interface ProductEntityDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(entity: ProductEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertOrUpdate(entities: Collection<ProductEntity>)

    @Query("SELECT * FROM pro_product")
    fun getAll(): List<ProductEntity>

}

internal fun Product.toProductEntity(): ProductEntity {
    return ProductEntity(
            ean13,
            brand,
            label,
            conditioning,
            volume,
            price,
            priceOrigin,
            minQuantity,
            maxQuantity,
            quantityInterval,
            stock,
            type.name,
            measureUnit,
            measureUnitCalculated.label,
            measureUnitCalculated.ratio,
            measureUnitCalculated.price,
            countdownDiscount,
            imageUrl,
            privateData,
            stockFlag)
}

internal fun ProductEntity.toProduct(): Product {
    return Product(
            ean13,
            brand,
            label,
            conditioning,
            volume,
            price,
            priceOrigin,
            minQuantity,
            maxQuantity,
            quantityInterval,
            stock,
            ProductType.valueOf(type),
            measureUnit,
            MeasureUnitCalculated(measureUnitCalculatedLabel, measureUnitCalculatedRatio, measureUnitCalculatedPrice),
            countdownDiscount,
            imageUrl,
            privateData,
            stockFlag
    )
}