package com.intermarche.moninter.data.network.product.details

import com.google.common.truth.Truth
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class ProductOriginInfoMappingTest {
    @Test
    fun should_map_origin_info_and_preserve_order() {
        val productDetailsJson = Data.productDetailsJson.copy(
            categories = Data.productCategoriesJson.copy(
                origin = mutableMapOf<String, String>(
                    "test1" to "test",
                    "test2" to "test",
                    "test3" to "test",
                    "test4" to "test",
                    "test5" to "test",
                    "test6" to "test",
                    "test7" to "test",
                    "test8" to "test",
                    "test9" to "test",
                    "test10" to "test",
                ),
            ),
        )
        Truth.assertThat(productDetailsJson.toDomain(emptyList()).origin).isEqualTo(
            mapOf(
                "test1" to "test",
                "test2" to "test",
                "test3" to "test",
                "test4" to "test",
                "test5" to "test",
                "test6" to "test",
                "test7" to "test",
                "test8" to "test",
                "test9" to "test",
                "test10" to "test",
            ),
        )
    }
}
