package com.intermarche.moninter.data.network.product

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.Collector
import org.junit.Before
import org.junit.Test

class MappingTest {

    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Test
    fun should_map_productjson_to_product() {
        Truth.assertThat(data.json.product.toProduct()).isEqualTo(data.domain.puProduct)
    }

    @Test
    fun should_map_productjson_with_0_min_amount_to_product_with_min_quantity_equal_to_pviincrement() {
        // Given
        val json = data.json.product.copy(type = ProductJson.ProductTypeJson("PVI", ""),
                                          minWeight = 0,
                                          pviIncrement = 6)
        val expected = data.domain.puProduct.copy(type = Product.ProductType.PVI,
                                                  firstQuantityIncrement = 6,
                                                  quantityIncrement = 6)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_mapping_not_affect_pvi_products_pviincrement() {
        // Given
        val json = data.json.product.copy(type = ProductJson.ProductTypeJson("PVI", ""), pviIncrement = 200)
        val expected = data.domain.puProduct.copy(type = Product.ProductType.PVI, quantityIncrement = 200)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }


    @Test
    fun should_map_pup_product_with_pviincrement_different_of_1_to_quantity_increment_1() {
        // Given
        val json = data.json.product.copy(type = ProductJson.ProductTypeJson("PUP", ""), pviIncrement = 200)
        val expected = data.domain.puProduct.copy(type = Product.ProductType.PUP, quantityIncrement = 1)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_ppv_product_with_pviincrement_different_of_1_to_quantity_increment_1() {
        // Given
        val json = data.json.product.copy(type = ProductJson.ProductTypeJson("PPV", ""), pviIncrement = 200)
        val expected = data.domain.puProduct.copy(type = Product.ProductType.PPV, quantityIncrement = 1)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_puv_product_with_pviincrement_different_of_1_to_quantity_increment_1() {
        // Given
        val json = data.json.product.copy(type = ProductJson.ProductTypeJson("PUV", ""), pviIncrement = 200)
        val expected = data.domain.puProduct.copy(type = Product.ProductType.PUV, quantityIncrement = 1)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_productjson_with_null_min_amount_to_product_with_min_quantity_equal_to_pviincrement() {
        // Given
        val json = data.json.product.copy(type = ProductJson.ProductTypeJson("PVI", ""),
                                          minWeight = null,
                                          pviIncrement = 6)
        val expected = data.domain.puProduct.copy(type = Product.ProductType.PVI,
                                                  firstQuantityIncrement = 6,
                                                  quantityIncrement = 6)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_productjson_with_known_discount_to_product_with_known_discount() {
        // Given
        val json = data.json.product.copy(price = 10.0,
                                          strikethroughPrice = 20.0,
                                          benefits = listOf(data.json.amountImmediateReduction))
        val expected = data.domain.puProduct.copy(initialPrice = 20.0,
                                                  benefits = listOf(data.domain.amountImmediateReduction))
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_productjson_with_discount_without_unit_discount_to_product_with_known_discount() {
        // Given
        val json = data.json.product.copy(price = 10.0,
                                          strikethroughPrice = 20.0,
                                          benefits = listOf(data.json.percentageBundleDiscount))
        val expected = data.domain.puProduct.copy(initialPrice = 10.0,
                                                  benefits = listOf(data.domain.percentageBundleDiscount))
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_productjson_with_unknown_discount_to_product_with_no_discount() {
        // Given
        val json = data.json.product.copy(price = 10.0,
                                          strikethroughPrice = 20.0,
                                          benefits = listOf(data.json.unkownTypeBenefit))
        val expected = data.domain.puProduct.copy(initialPrice = 10.0,
                                                  benefits = emptyList())
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_productjson_with_no_discount_to_product_with_no_discount() {
        // Given
        val json = data.json.product.copy(price = 10.0,
                                          strikethroughPrice = 0.0,
                                          benefits = emptyList())
        val expected = data.domain.puProduct.copy(initialPrice = 10.0,
                                                  benefits = emptyList())
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_min_weight_for_pvi_product() {
        // Given
        val json = data.json.product.copy(type = ProductJson.ProductTypeJson("PVI", ""),
                                          minWeight = 150,
                                          pviIncrement = 50)
        val expected = data.domain.puProduct.copy(type = Product.ProductType.PVI,
                                                  firstQuantityIncrement = 150,
                                                  quantityIncrement = 50)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_min_weight_for_not_pvi_product() {
        // Given
        val json = data.json.product.copy(type = ProductJson.ProductTypeJson("PU", ""),
                                          minWeight = 150,
                                          pviIncrement = 1)
        val expected = data.domain.puProduct.copy(type = Product.ProductType.PU,
                                                  firstQuantityIncrement = 1,
                                                  quantityIncrement = 1)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_not_crash_when_image_is_null_in_response() {
        // Given
        val json = data.json.product.copy(imageUrls = null)

        // When
        val product = json.toProduct()

        // Then
        // First of all, do not crash ! Then...
        Truth.assertThat(product.imageUrl).isNull()
    }

    @Test
    fun should_not_crash_when_no_image_is_present_in_response() {
        // Given
        val json = data.json.product.copy(imageUrls = emptyList())

        // When
        val product = json.toProduct()

        // Then
        // First of all, do not crash ! Then...
        Truth.assertThat(product.imageUrl).isNull()
    }

    @Test
    fun should_not_crash_when_no_pictograms() {
        //Given
        val json = data.json.product.copy(pictograms = emptyList())

        //When
        val product = json.toProduct()

        //Then
        //First of all, do not crash ! Then...
        Truth.assertThat(product.pictograms).isEmpty()
    }

    @Test
    fun should_have_a_pictogram() {
        //Given
        val json = data.json.product
        val expected = data.domain.puProduct.pictograms
        //When
        val product = json.toProduct()
        //Then
        Truth.assertThat(product.pictograms).isEqualTo(expected)
    }

    @Test
    fun should_have_a_collector_when_collectorPartners_is_true_and_collectorLabel_collectorIcon_exist() {
        //Given
        val collectorLabel = "Craker"
        val collectorPoint = 10
        val collectorIcon = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/14623.png"
        val json = data.json.product.copy(isCollectorPartners = true, collectorLabel = collectorLabel, collectorPoint = collectorPoint, collectorIcon = collectorIcon)
        val expected = Collector(collectorLabel, collectorIcon, collectorPoint)

        //When
        val product = json.toProduct()

        //Then
        Truth.assertThat(product.collector).isEqualTo(expected)

    }

    @Test
    fun should_have_null_collector_when_collectorPartner_is_false() {
        //Given
        val collectorLabel = "Craker"
        val collectorPoint = 10
        val collectorIcon = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/14623.png"
        val json = data.json.product.copy(isCollectorPartners = false, collectorLabel = collectorLabel, collectorPoint = collectorPoint, collectorIcon = collectorIcon)

        //When
        val product = json.toProduct()

        //Then
        Truth.assertThat(product.collector).isEqualTo(null)
    }

    @Test
    fun should_have_null_collector_when_collectorPartner_is_true_and_collectorLabel_null() {
        //Given
        val collectorLabel = null
        val collectorPoint = 10
        val collectorIcon = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/14623.png"
        val json = data.json.product.copy(isCollectorPartners = true, collectorLabel = collectorLabel, collectorPoint = collectorPoint, collectorIcon = collectorIcon)

        //When
        val product = json.toProduct()

        //Then
        Truth.assertThat(product.collector).isEqualTo(null)

    }

    @Test
    fun should_have_null_collector_when_collectorPartner_is_true_and_collectorIcon_null() {
        //Given
        val collectorLabel = "Craker"
        val collectorPoint = 10
        val collectorIcon = null
        val json = data.json.product.copy(isCollectorPartners = true, collectorLabel = collectorLabel, collectorPoint = collectorPoint, collectorIcon = collectorIcon)

        //When
        val product = json.toProduct()

        //Then
        Truth.assertThat(product.collector).isEqualTo(null)

    }

}
