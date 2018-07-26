package com.intermarche.moninter.data.local.cart

import android.arch.persistence.room.Dao
import android.arch.persistence.room.Insert
import android.arch.persistence.room.OnConflictStrategy
import android.arch.persistence.room.Query
import android.arch.persistence.room.Transaction

@Dao
abstract class ShoppingCartItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(entity: ShoppingCartItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract fun insert(items: Collection<ShoppingCartItemEntity>)

    @Query("UPDATE sci_shopping_cart_item SET acceptsSubstitution = :acceptsSubstitution WHERE product_id in (:productIds) ")
    abstract fun updateSubstitutableStatus(acceptsSubstitution: Boolean, productIds: List<String>)

    @Query("SELECT  product.product_id AS ean13, " +
                   "product.brand AS brand, " +
                   "product.label AS label, " +
                   "product.conditioning AS conditioning, " +
                   "product.volume AS volume, " +
                   "product.initial_price AS initialPrice, " +
                   "product.price_per_unit AS pricePerUnit, " +
                   "product.min_quantity AS minQuantity, " +
                   "product.max_quantity AS maxQuantity, " +
                   "product.quantity_interval AS quantityInterval, " +
                   "product.stock AS stock, " +
                   "product.is_substitutable AS isSubstitutable, " +
                   "product.type AS type, " +
                   "product.price_unit_label AS pricePerUnitLabel, " +
                   "product.image_url AS imageUrl, " +
                   "product.private_data AS privateData, " +
                   "product.universe_id AS universeId, " +
                   "product.shelve_id AS shelveId, " +
                   "product.family_id AS familyId, " +
                   "product.is_available_Store AS isAvailableInStore, " +
                  "product.is_collector AS isCollector, " +
                   "product.collector_label AS collectorLabel, " +
                   "product.collector_point AS collectorPoint, " +
                   "product.collector_icon AS collectorIcon, " +
                   "sci_shopping_cart_item.quantity AS shoppingCartQuantity, " +
                   "sci_shopping_cart_item.acceptsSubstitution AS acceptsSubstitution " +
                   "FROM product, sci_shopping_cart_item " +
                   "WHERE product.product_id = sci_shopping_cart_item.product_id")
    abstract fun getAll(): List<ProductWithQuantity>

    @Query("DELETE FROM sci_shopping_cart_item WHERE product_id = :productId")
    abstract fun delete(productId: String)

    @Query("DELETE FROM sci_shopping_cart_item WHERE product_id IN (:products)")
    abstract fun delete(products: List<String>)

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
                                   val volume: Int,
                                   val initialPrice: Double,
                                   val pricePerUnit: Double,
                                   val minQuantity: Int,
                                   val maxQuantity: Int,
                                   val quantityInterval: Int,
                                   val stock: Int,
                                   val isSubstitutable: Boolean,
                                   val type: String,
                                   val pricePerUnitLabel: String,
                                   val imageUrl: String?,
                                   val privateData: String?,
                                   val universeId: Int,
                                   val shelveId: Int,
                                   val familyId: Int,
                                   val shoppingCartQuantity: Int,
                                   val isAvailableInStore: Boolean,
                                   val isCollector: Boolean,
                                   val collectorLabel: String?,
                                   val collectorPoint: Int,
                                   val collectorIcon: String?,
                                   val acceptsSubstitution: Boolean)
}