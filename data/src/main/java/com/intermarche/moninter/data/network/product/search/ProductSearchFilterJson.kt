package com.intermarche.moninter.data.network.product.search

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class ProductSearchFilterJson(
    @SerializedName("id") val id: Int,
    @SerializedName("type") val type: Int,
    @SerializedName("libelle") val name: String,
    @SerializedName("nbProduits") val productCount: Int,
    @SerializedName("category") val category: FilterCategoryJson? = null,
) : Parcelable {
    @Parcelize
    @Keep
    class FilterCategoryJson(
        @SerializedName("id") val categoryId: Int?,
        @SerializedName("libelle") val categoryName: String?,
    ) : Parcelable

    fun isEqualsTo(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ProductSearchFilterJson

        if (id != other.id) return false
        if (type != other.type) return false
        if (name != other.name) return false

        return true
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as ProductSearchFilterJson

        if (id != other.id) return false
        if (type != other.type) return false
        if (name != other.name) return false

        return true
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + type
        result = 31 * result + name.hashCode()
        return result
    }
}
