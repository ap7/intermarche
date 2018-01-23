package com.intermarche.moninter.data.local

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Dao
import android.arch.persistence.room.Entity
import android.arch.persistence.room.Insert
import android.arch.persistence.room.OnConflictStrategy
import android.arch.persistence.room.PrimaryKey
import android.arch.persistence.room.Query
import android.arch.persistence.room.Transaction
import com.intermarche.moninter.data.local.ShoppingCartItemDao.ProductWithQuantity
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.ProductType

@Entity(tableName = "sci_shopping_cart_item")
data class ShoppingCartItemEntity(@PrimaryKey @ColumnInfo(name = "product_id") val productId: String,
                                  @ColumnInfo(name = "quantity") val quantity: Int)

@Dao
abstract class ShoppingCartItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: ShoppingCartItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(items: Collection<ShoppingCartItemEntity>)

    @Query("SELECT  pro_product.product_id AS ean13, " +
                   "pro_product.brand AS brand, " +
                   "pro_product.label AS label, " +
                   "pro_product.conditioning AS conditioning, " +
                   "pro_product.volume AS volume, " +
                   "pro_product.price AS price, " +
                   "pro_product.price_origin AS priceOrigin, " +
                   "pro_product.min_quantity AS minQuantity, " +
                   "pro_product.max_quantity AS maxQuantity, " +
                   "pro_product.quantity_interval AS quantityInterval, " +
                   "pro_product.stock AS stock, " +
                   "pro_product.type AS type, " +
                   "pro_product.measure_unit AS measureUnit, " +
                   "pro_product.measure_unit_calculated_label AS measureUnitCalculatedLabel, " +
                   "pro_product.measure_unit_calculated_ratio AS measureUnitCalculatedRatio, " +
                   "pro_product.measure_unit_calculated_price AS measureUnitCalculatedPrice, " +
                   "pro_product.countdown_discount AS countdownDiscount, " +
                   "pro_product.image_url AS imageUrl, " +
                   "pro_product.private_data AS privateData, " +
                   "pro_product.stock_flag AS stockFlag, " +
                   "sci_shopping_cart_item.quantity AS shoppingCartQuantity " +
                   "FROM pro_product, sci_shopping_cart_item " +
                   "WHERE pro_product.product_id = sci_shopping_cart_item.product_id")
    abstract fun getAll(): List<ProductWithQuantity>

    @Query("DELETE FROM sci_shopping_cart_item WHERE product_id = :productId")
    abstract fun delete(productId: String)

    @Query("DELETE FROM sci_shopping_cart_item")
    abstract fun deleteAll()

    @Transaction
    open fun reset(items: Collection<ShoppingCartItemEntity>) {
        deleteAll()
        insert(items)
    }

    data class ProductWithQuantity(val ean13: String,
                                   val brand: String?,
                                   val label: String,
                                   val conditioning: String,
                                   val volume: Int?,
                                   val price: Double,
                                   val priceOrigin: Double?,
                                   val minQuantity: Int,
                                   val maxQuantity: Int,
                                   val quantityInterval: Int,
                                   val stock: Int?,
                                   val type: String,
                                   val measureUnit: String?,
                                   val measureUnitCalculatedLabel: String,
                                   val measureUnitCalculatedRatio: Int,
                                   val measureUnitCalculatedPrice: Double,
                                   val countdownDiscount: Long?,
                                   val imageUrl: String?,
                                   val privateData: String?,
                                   val stockFlag: Boolean,
                                   val shoppingCartQuantity: Int)

}

internal fun ProductWithQuantity.toPair(): Pair<Product, Int> {
    return Product(ean13,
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
                   Product.MeasureUnitCalculated(measureUnitCalculatedLabel, measureUnitCalculatedRatio, measureUnitCalculatedPrice),
                   countdownDiscount,
                   imageUrl,
                   privateData,
                   stockFlag) to shoppingCartQuantity
}

internal fun ShoppingCart.Item.toShoppingCartItemEntity(): ShoppingCartItemEntity {
    return ShoppingCartItemEntity(product.ean13, units)
}