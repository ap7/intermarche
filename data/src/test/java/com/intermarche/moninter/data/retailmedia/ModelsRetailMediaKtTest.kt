package com.intermarche.moninter.data.retailmedia

import com.google.common.truth.Truth
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_1_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_2_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_3_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.CAT_4_KEY
import com.intermarche.moninter.data.retailmedia.RetailMediaConst.SEARCH_KEY
import com.intermarche.moninter.domain.retailmedia.CallToActionRetailMedia
import com.intermarche.moninter.domain.retailmedia.ProductRetailMedia
import com.intermarche.moninter.domain.retailmedia.RetailMediaPlacement
import com.intermarche.moninter.domain.retailmedia.RetailMediaRequest
import com.intermarche.moninter.domain.retailmedia.TEMPLATE_RETAIL_MEDIA
import org.junit.Test

class ModelsRetailMediaKtTest {
    companion object {
        val retailMediaPlacementJsonDyp = RetailMediaPlacementJson(
            template = TEMPLATE_RETAIL_MEDIA.DIPTIQUE,
            content = RetailMediaContentPlacementJson(
                borderColor = "#f1f1f1",
                CallToActionRetailMediaJson(
                    backgroundColor = "#f1f2f1",
                    backgroundHoverColor = "#f2f3f5",
                    text = "CTA",
                    textColor = "#f4f3f5",
                    redirectionUrl = "redirectionUrl",
                    shopId = "3010",
                    textHoverColor = "#f6f3f5"
                ),
                productsRetailMedia = listOf(
                    ProductRetailMediaJson(productIds = listOf("1", "2", "3"), callToAction = null),
                    ProductRetailMediaJson(productIds = listOf("5", "6", "7"), callToAction = null),
                )
            )
        )
    }

    @Test
    fun should_map_display() {
        val test = retailMediaPlacementJsonDyp.copy(
            template = TEMPLATE_RETAIL_MEDIA.DISPLAY,
            content = retailMediaPlacementJsonDyp.content?.copy(
                productsRetailMedia = null
            )
        ).toDomain()

        Truth.assertThat(test).isEqualTo(Data().expectedDisplay)
    }

    @Test
    fun should_return_null_when_content_is_null() {
        val test = retailMediaPlacementJsonDyp.copy(
            template = TEMPLATE_RETAIL_MEDIA.DISPLAY,
            content = null
        ).toDomain()
        Truth.assertThat(test).isNull()
        val test2 = retailMediaPlacementJsonDyp.copy(
            template = TEMPLATE_RETAIL_MEDIA.DIPTIQUE,
            content = null
        ).toDomain()
        Truth.assertThat(test2).isNull()
    }

    @Test
    fun should_return_null_when_products_is_empty_dyptique() {
        val testEmpty = retailMediaPlacementJsonDyp.copy(
            content = retailMediaPlacementJsonDyp.content?.copy(productsRetailMedia = listOf())
        ).toDomain()
        Truth.assertThat(testEmpty).isNull()
        val testNull = retailMediaPlacementJsonDyp.copy(
            content = retailMediaPlacementJsonDyp.content?.copy(productsRetailMedia = listOf())
        ).toDomain()
        Truth.assertThat(testNull).isNull()
        val testNull2 = retailMediaPlacementJsonDyp.copy(
            content = retailMediaPlacementJsonDyp.content?.copy(
                productsRetailMedia = listOf(
                    ProductRetailMediaJson(
                        productIds = emptyList(),
                        callToAction = CallToActionRetailMediaJson(
                            backgroundColor = "#f1f2f1",
                            backgroundHoverColor = "#f2f3f5",
                            text = "CTA",
                            textColor = "#f4f3f5",
                            redirectionUrl = "redirectionUrl",
                            shopId = "3010",
                            textHoverColor = "#f6f3f5"
                        )
                    )
                )
            )
        ).toDomain()

        Truth.assertThat(testNull2).isNull()
    }

    @Test
    fun should_map_dyptique() {
        val test = retailMediaPlacementJsonDyp.toDomain()
        Truth.assertThat(test).isEqualTo(Data().expectedDyptique)
    }

    @Test
    fun should_map_search_request() {
        val test = RetailMediaRequest(searchKeyword = "soda", placementID = 1).prepareRequest("")
        Truth.assertThat(test.tags[0].id).isEqualTo(1)
        Truth.assertThat(test.tags[0].keywords).isEqualTo(
            listOf(KeywordJson(key = SEARCH_KEY, listOf("soda")))
        )
    }

    @Test
    fun should_map_family_request() {
        val test = RetailMediaRequest(
            firstCategoryId = "soda",
            secondCategoryId = "soda2",
            thirdCategoryId = "soda3",
            filterId = "sodaFilter",
            placementID = 2
        ).prepareRequest("")
        Truth.assertThat(test.tags[0].id).isEqualTo(2)
        Truth.assertThat(test.tags[0].keywords)
            .isEqualTo(
                listOf(
                    KeywordJson(key = CAT_1_KEY, value = listOf("soda")),
                    KeywordJson(key = CAT_2_KEY, value = listOf("soda2")),
                    KeywordJson(key = CAT_3_KEY, value = listOf("soda3")),
                    KeywordJson(
                        key = CAT_4_KEY, value = listOf("sodaFilter")
                    )
                )
            )
    }

    @Test
    fun should_map_device_id() {
        val test =
            RetailMediaRequest(searchKeyword = "soda", placementID = 1).prepareRequest("test")
        Truth.assertThat(test.device.deviceId).isEqualTo(DeviceIdContainer("test"))
    }

    @Test
    fun should_map_device_id_null_when_it_s_blank() {
        val test =
            RetailMediaRequest(searchKeyword = "soda", placementID = 1).prepareRequest("")
        Truth.assertThat(test.device.deviceId).isNull()
    }

    @Test
    fun should_map_device_id_null_when_it_s_empty() {
        val test =
            RetailMediaRequest(searchKeyword = "soda", placementID = 1).prepareRequest(" ")
        Truth.assertThat(test.device.deviceId).isNull()
    }

    @Test
    fun should_drop_blank_title() {
        val test = retailMediaPlacementJsonDyp.copy(
            content = retailMediaPlacementJsonDyp.content?.copy(title = "")
        ).toDomain()
        Truth.assertThat(test?.title).isNull()
    }

    @Test
    fun should_drop_empty_title() {
        val test = retailMediaPlacementJsonDyp.copy(
            content = retailMediaPlacementJsonDyp.content?.copy(title = " ")
        ).toDomain()
        Truth.assertThat(test?.title).isNull()
    }

    @Test
    fun should_map_title() {
        val test = retailMediaPlacementJsonDyp.copy(
            content = retailMediaPlacementJsonDyp.content?.copy(title = "quadriptique")
        ).toDomain()
        Truth.assertThat(test?.title).isEqualTo("quadriptique")
    }
}

class Data {
    val expectedDisplay by lazy {
        RetailMediaPlacement(
            template = TEMPLATE_RETAIL_MEDIA.DISPLAY,
            borderColor = "#f1f1f1",
            CallToActionRetailMedia(
                backgroundColor = "#f1f2f1",
                backgroundHoverColor = "#f2f3f5",
                text = "CTA",
                textColor = "#f4f3f5",
                redirectionUrl = "redirectionUrl",
                shopId = "3010",
                textHoverColor = "#f6f3f5"
            ),
            productsRetailMedia = emptyList(),
            title = null
        )
    }

    val expectedDyptique by lazy {
        RetailMediaPlacement(
            template = TEMPLATE_RETAIL_MEDIA.DIPTIQUE,
            borderColor = "#f1f1f1",
            CallToActionRetailMedia(
                backgroundColor = "#f1f2f1",
                backgroundHoverColor = "#f2f3f5",
                text = "CTA",
                textColor = "#f4f3f5",
                redirectionUrl = "redirectionUrl",
                shopId = "3010",
                textHoverColor = "#f6f3f5"
            ),
            productsRetailMedia = listOf(
                ProductRetailMedia(
                    productIds = listOf("1", "2", "3"), callToAction = null
                ),
                ProductRetailMedia(
                    productIds = listOf("5", "6", "7"), callToAction = null
                ),
            ),
            title = null
        )
    }
}
