package com.intermarche.moninter.data.network.shopAnimations

import com.intermarche.moninter.data.network.shopAnimations.ActionTypeJson.URL
import com.intermarche.moninter.data.network.shopAnimations.AnimationTypeJson.CONTENT
import com.intermarche.moninter.data.network.shopAnimations.AnimationTypeJson.JACKPOT
import com.intermarche.moninter.data.network.shopAnimations.ImageTypeJson.BACKGROUND
import com.intermarche.moninter.data.network.shopAnimations.ImageTypeJson.FOREGROUND
import com.intermarche.moninter.domain.shopAnimations.ShopAnimation
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationAction
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.SHOP
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationActionType.URL_JACKPOT
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImage
import com.intermarche.moninter.domain.shopAnimations.ShopAnimationImageType

fun ShopAnimationsJson.toShopAnimationsList(): List<ShopAnimation> {

    return animations?.filter { it.type == CONTENT  }?.map { it.toShopAnimation() } ?: emptyList()

}

fun ShopAnimationJson.toShopAnimation() = ShopAnimation(title = title ?: "",
                                                        id = id,
                                                        text = text ?: "",
                                                        footerText = footerText,
                                                        order = order,
                                                        isJackpotGame = type==JACKPOT,
                                                        actions = actions?.toShopAnimationActions()
                                                                ?: emptyList(),
                                                        images = images.toShopAnimationImages())

private fun List<ShopAnimationImageJson>.toShopAnimationImages() = map { it.toShopAnimationImage() }

private fun ShopAnimationImageJson.toShopAnimationImage() = ShopAnimationImage(url = url, type = type.toImageEnum())

private fun ImageTypeJson.toImageEnum(): ShopAnimationImageType =
        when (this) {
            BACKGROUND -> ShopAnimationImageType.BACKGROUND
            FOREGROUND -> ShopAnimationImageType.FOREGROUND
        }

private fun List<ShopAnimationActionsJson>.toShopAnimationActions() = map {
    it.toShopAnimationAction()
}

private fun ShopAnimationActionsJson.toShopAnimationAction() = ShopAnimationAction(text = text?:"",
                                                                                   value = value,
                                                                                   type = toActionEnum())

private fun ShopAnimationActionsJson.toActionEnum(): ShopAnimationActionType {
  return   when(type){
         ActionTypeJson.SHOP -> SHOP
         URL -> if (typeActionUrl==null) ShopAnimationActionType.URL else {if (typeActionUrl==ActionTypeUrlJson.LANDING_PAGE)ShopAnimationActionType.URL else URL_JACKPOT}
     }
}




