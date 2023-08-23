package com.intermarche.moninter.domain.store.shop

import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ShopKtTest {

    @Test
    fun should_return_promotion_when_is_home_shop_promotion() {
        // Given
        val homeShopPromotion = homeShops.promotionShop?.shopId ?: ""
        val homeShopNotPromotions = homeShops.regularShops[0].shopId
        // When

        // then
        Truth.assertThat(isPromotionsById(homeShopPromotion)).isTrue()
        Truth.assertThat(isPromotionsById(homeShopNotPromotions)).isFalse()
    }

    @Test
    fun should_separate_shops_based_on_PROMOTIONS_id_when_it_exists() {
        // Given
        val promoShop = HomeShop(
            "PROMOTIONS",
            "Les promotions du moment",
            null,
            HomeShop.ShopImages("http://image.org", headerImageUrl = "header.png"),
        )
        val otherShop1 = HomeShop(
            "1234",
            "Shop2",
            null,
            HomeShop.ShopImages("http://image2.org", headerImageUrl = "header2.png"),
        )
        val otherShop2 =
            HomeShop("4567", "Shop3", null, HomeShop.ShopImages("http://image3.org", "header3.png"))

        val shops = HomeShops(listOf(promoShop, otherShop1, otherShop2), false)

        // When
        val promotionShop = shops.promotionShop
        val regularShops = shops.regularShops

        // Then
        assertThat(promotionShop).isSameAs(promoShop)
        assertThat(regularShops).apply {
            hasSize(2)
            containsAllOf(otherShop1, otherShop2)
        }
    }

    @Test
    fun should_get_null_promo_shop_when_it_does_not_exist() {
        // Given
        val otherShop1 = HomeShop(
            "1234",
            "PROMOTIONS",
            null,
            HomeShop.ShopImages("http://image2.org", headerImageUrl = "header.png"),
        )
        val otherShop2 =
            HomeShop("4567", "Shop3", null, HomeShop.ShopImages("http://image3.org", "header3.png"))

        val shops = HomeShops(listOf(otherShop1, otherShop2), false)

        // When
        val promotionShop = shops.promotionShop
        val regularShops = shops.regularShops

        // Then
        assertThat(promotionShop).isNull()
        assertThat(regularShops).apply {
            hasSize(2)
            containsAllOf(otherShop1, otherShop2)
        }
    }

    private val homeShops =
        HomeShops(
            listOf(
                HomeShop(
                    "PROMOTIONS",
                    "PROMOTIONS",
                    "C'est bon les pommes",
                    HomeShop.ShopImages("http://image2.org", headerImageUrl = "header.png"),
                ),
                HomeShop(
                    "01",
                    "Mangez des pommes",
                    "C'est bon les pommes",
                    HomeShop.ShopImages("http://image1.org", "header1.png"),
                ),
            ),
        )
}
