package com.intermarche.moninter.data.local.product.category

import androidx.annotation.Keep
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.intermarche.moninter.data.network.product.category.ContributionTileJson

@Entity(
    tableName = "product_category",
    foreignKeys = [
        ForeignKey(
            entity = ProductCategoryEntity::class,
            parentColumns = ["category_id"],
            childColumns = ["parent_category_id"],
        ),
    ],
    indices = [Index("parent_category_id"), Index("sequence")],
)
@Keep
data class ProductCategoryEntity(
    @PrimaryKey @ColumnInfo(name = "category_id")
    val categoryId: Int,
    @ColumnInfo(name = "name") val name: String,
    @ColumnInfo(name = "image_url") val imageUrl: String?,
    @ColumnInfo(name = "product_count") val productCount: Int,
    @ColumnInfo(name = "has_children") val hasChildren: Boolean,
    @ColumnInfo(name = "parent_category_id") val parentCategoryId: Int?,
    @ColumnInfo(name = "sequence") val order: Int,
    @ColumnInfo(name = "image_home_url") val imageHomeUrl: String? = null,
    @ColumnInfo(name = "is_present_alcohol_product") val isPresentAlcoholProduct: Boolean?,
    @ColumnInfo(name = "image_grid_url") val imageSquareUrl: String?,
    @ColumnInfo(name = "shop_id") val shopId: String? = null,
    @ColumnInfo(name = "editorial_tiles") val contributionTiles: List<ContributionTileJson>? = null,
)
