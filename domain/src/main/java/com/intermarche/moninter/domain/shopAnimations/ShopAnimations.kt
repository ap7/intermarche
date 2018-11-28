package com.intermarche.moninter.domain.shopAnimations

data class ShopAnimation(val title: String,
                         val text: String,
                         val footerText: String?,
                         val order: Int,
                         val images: List<ShopAnimationImage>,
                         val actions: List<ShopAnimationAction>
)

data class ShopAnimationAction(val text: String, val value: String, val type: ShopAnimationActionType)

enum class ShopAnimationActionType {
    SHOP,
    URL
}


data class ShopAnimationImage(val url: String, val type: ShopAnimationImageType)
enum class ShopAnimationImageType {
    BACKGROUND,
    FOREGROUND
}