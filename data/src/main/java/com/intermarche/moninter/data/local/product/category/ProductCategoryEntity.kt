package com.intermarche.moninter.data.local.product.category

import android.arch.persistence.room.ColumnInfo
import android.arch.persistence.room.Entity
import android.arch.persistence.room.ForeignKey
import android.arch.persistence.room.Index
import android.arch.persistence.room.PrimaryKey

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