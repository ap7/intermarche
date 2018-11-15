package com.intermarche.moninter.data.local.product.category

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import io.reactivex.Flowable

@Dao
abstract class ProductCategoryDao {

    @Query("SELECT * FROM product_category WHERE parent_category_id IS NULL ORDER BY sequence")
    abstract fun getRootCategories(): Flowable<List<ProductCategoryEntity>>

    @Query("SELECT * FROM product_category WHERE parent_category_id = :parentCategoryId ORDER BY sequence")
    abstract fun getCategories(parentCategoryId: Int): Flowable<List<ProductCategoryEntity>>

    @Query("SELECT * FROM product_category")
    abstract fun getCategories(): Flowable<List<ProductCategoryEntity>>

    @Query("DELETE FROM product_category")
    abstract fun deleteAll()

    @Insert
    abstract fun insertAll(categories: List<ProductCategoryEntity>)

    @Transaction
    open fun replaceAll(categories: List<ProductCategoryEntity>) {
        deleteAll()
        insertAll(categories)
    }
}
