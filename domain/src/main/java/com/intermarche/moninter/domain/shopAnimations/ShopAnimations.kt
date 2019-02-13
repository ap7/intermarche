package com.intermarche.moninter.domain.shopAnimations

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class ShopAnimation(val title: String,
                         val text: String,
                         val footerText: String?,
                         val order: Int,
                         val images: List<ShopAnimationImage>,
                         val actions: List<ShopAnimationAction>
) : Parcelable

@Parcelize
data class ShopAnimationAction(val text: String, val value: String, val type: ShopAnimationActionType) : Parcelable

enum class ShopAnimationActionType {
    SHOP,
    URL
}

@Parcelize
data class ShopAnimationImage(val url: String, val type: ShopAnimationImageType) : Parcelable

enum class ShopAnimationImageType {
    BACKGROUND,
    FOREGROUND
}