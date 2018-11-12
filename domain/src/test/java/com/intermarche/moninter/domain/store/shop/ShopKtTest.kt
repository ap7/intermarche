package com.intermarche.moninter.domain.store.shop

import com.google.common.truth.Truth
import org.junit.Test

class ShopKtTest {

    @Test
    fun should_return_promotion_when_is_home_shop_promotion() {
        //Given
        val homeShopPromotion = homeShops.promotionShop?.shopId ?: ""
        val homeShopNotPromotions = homeShops.regularShops[0].shopId
        //When


        //then
        Truth.assertThat(isPromotionsById(homeShopPromotion)).isTrue()
        Truth.assertThat(isPromotionsById(homeShopNotPromotions)).isFalse()


    }

    private val homeShops =
            HomeShops(listOf(HomeShop("PROMOTIONS", "PROMOTIONS", "C'est bon les pommes", "http://image.jpg"),
                             HomeShop("01", "Mangez des pommes", "C'est bon les pommes", "http://image.jpg")))
}
