package com.intermarche.moninter.data.network

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.AddToCartRules
import kotlinx.parcelize.Parcelize

@Parcelize
@Keep
data class AddToCartRulesJson(
    @SerializedName("addToCart") val addToCart: Boolean?,
    @SerializedName("isApplicable") val isApplicable: Boolean?,
    @SerializedName("hasSamePrice") val hasSamePrice: Boolean?,
    @SerializedName("isInStock") val isInStock: Boolean?,
    @SerializedName("isAvailableInStore") val isAvailableInStore: Boolean?,
) : Parcelable

fun AddToCartRulesJson?.toDomain(): AddToCartRules? {
    return this?.let {
        if (addToCart != null && isApplicable != null && hasSamePrice != null && isInStock != null && isAvailableInStore != null) {
            AddToCartRules(
                addToCart = addToCart,
                isApplicable = isApplicable,
                hasSamePrice = hasSamePrice,
                isInStock = isInStock,
                isAvailableInStore = isAvailableInStore,
            )
        } else {
            null
        }
    }
}

fun AddToCartRules?.toJson(): AddToCartRulesJson? {
    return this?.let {
        AddToCartRulesJson(
            addToCart = addToCart,
            isApplicable = isApplicable,
            hasSamePrice = hasSamePrice,
            isInStock = isInStock,
            isAvailableInStore = isAvailableInStore,
        )
    }
}
