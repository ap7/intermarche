package com.intermarche.moninter.data.local.product.category

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Dao
import android.arch.persistence.room.Entity
import android.arch.persistence.room.ForeignKey
import android.arch.persistence.room.Index
import android.arch.persistence.room.Insert
import android.arch.persistence.room.PrimaryKey
import android.arch.persistence.room.Query
import android.arch.persistence.room.Transaction
import io.reactivex.Flowable

@Dao
abstract class ProductCategoryDao {

    @Query("SELECT * FROM product_category WHERE parent_category_id IS NULL ORDER BY sequence")
    abstract fun getRootCategories(): Flowable<List<ProductCategoryEntity>>

    @Query("SELECT * FROM product_category WHERE parent_category_id = :parentCategoryId ORDER BY sequence")
    abstract fun getCategories(parentCategoryId: Int): Flowable<List<ProductCategoryEntity>>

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

@Entity(tableName = "product_category",
        foreignKeys = arrayOf(ForeignKey(entity = ProductCategoryEntity::class,
                                         parentColumns = arrayOf("category_id"),
                                         childColumns = arrayOf("parent_category_id"))),
        indices = arrayOf(Index("parent_category_id"), Index("sequence")))
data class ProductCategoryEntity(
        @PrimaryKey @ColumnInfo(name = "category_id") val categoryId: Int,
        @ColumnInfo(name = "name") val name: String,
        @ColumnInfo(name = "image_url") val imageUrl: String?,
        @ColumnInfo(name = "product_count") val productCount: Int,
        @ColumnInfo(name = "has_children") val hasChildren: Boolean,
        @ColumnInfo(name = "parent_category_id") val parentCategoryId: Int?,
        @ColumnInfo(name = "sequence") val order: Int
)
