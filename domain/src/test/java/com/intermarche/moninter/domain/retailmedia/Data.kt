package com.intermarche.moninter.domain.retailmedia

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
            productsRetailMedia = emptyList()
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
                    productIds = listOf(1, 2, 3), callToAction = null
                ),
                ProductRetailMedia(
                    productIds = listOf(5, 6, 7), callToAction = null
                ),
            )
        )
    }
}
