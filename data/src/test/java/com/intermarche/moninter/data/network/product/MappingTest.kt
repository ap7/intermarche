package com.intermarche.moninter.data.network.product

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.product.Delivery
import com.intermarche.moninter.domain.product.Discount
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.Collector
import com.intermarche.moninter.domain.product.ProductMarketPlace
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.mock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
        assertThat(data.json.product.toProduct()).isEqualTo(data.domain.puProduct)
    }

    @Test
    fun should_map_is_available_store_false_when_is_null_from_json() {
        Truth.assertThat(
            data.json.product.copy(isAvailableInStore = null).toProduct().isAvailableInStore,
        ).isNull()
        Truth.assertThat(
            data.json.product.copy(isAvailableInStore = null, stock = null).toProduct().stock,
        ).isEqualTo(0)
    }

    @Test
    fun should_map_productjson_with_0_min_amount_to_product_with_min_quantity_equal_to_pviincrement() {
        // Given
        val json = data.json.product.copy(
            type = ProductJson.ProductTypeJson("PVI", ""),
            minWeight = 0,
            pviIncrement = 6,
        )
        val expected = data.domain.puProduct.copy(
            type = Product.ProductType.PVI,
            firstQuantityIncrement = 6,
            quantityIncrement = 6,
        )
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_mapping_not_affect_pvi_products_pviincrement() {
        // Given
        val json = data.json.product.copy(
            type = ProductJson.ProductTypeJson("PVI", ""),
            pviIncrement = 200,
        )
        val expected =
            data.domain.puProduct.copy(type = Product.ProductType.PVI, quantityIncrement = 200)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_pup_product_with_pviincrement_different_of_1_to_quantity_increment_1() {
        // Given
        val json = data.json.product.copy(
            type = ProductJson.ProductTypeJson("PUP", ""),
            pviIncrement = 200,
        )
        val expected =
            data.domain.puProduct.copy(type = Product.ProductType.PUP, quantityIncrement = 1)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_ppv_product_with_pviincrement_different_of_1_to_quantity_increment_1() {
        // Given
        val json = data.json.product.copy(
            type = ProductJson.ProductTypeJson("PPV", ""),
            pviIncrement = 200,
        )
        val expected =
            data.domain.puProduct.copy(type = Product.ProductType.PPV, quantityIncrement = 1)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_puv_product_with_pviincrement_different_of_1_to_quantity_increment_1() {
        // Given
        val json = data.json.product.copy(
            type = ProductJson.ProductTypeJson("PUV", ""),
            pviIncrement = 200,
        )
        val expected =
            data.domain.puProduct.copy(type = Product.ProductType.PUV, quantityIncrement = 1)
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_productjson_with_null_min_amount_to_product_with_min_quantity_equal_to_pviincrement() {
        // Given
        val json = data.json.product.copy(
            type = ProductJson.ProductTypeJson("PVI", ""),
            minWeight = null,
            pviIncrement = 6,
        )
        val expected = data.domain.puProduct.copy(
            type = Product.ProductType.PVI,
            firstQuantityIncrement = 6,
            quantityIncrement = 6,
        )
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_productjson_with_known_discount_to_product_with_known_discount() {
        // Given
        val json = data.json.product.copy(
            price = 10.0,
            strikethroughPrice = 20.0,
            benefits = listOf(data.json.amountImmediateReduction),
        )
        val expected = data.domain.puProduct.copy(
            initialPrice = 20.0,
            strikethroughPrice = null,
            benefits = listOf(data.domain.amountImmediateReduction),
        )
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_productjson_with_unknown_discount_to_product_with_no_discount() {
        // Given
        val json = data.json.product.copy(
            price = 10.0,
            strikethroughPrice = 20.0,
            benefits = listOf(data.json.unkownTypeBenefit),
        )
        val expected = data.domain.puProduct.copy(
            initialPrice = 10.0,
            strikethroughPrice = 20.0,
            benefits = emptyList(),
            benefitsJson = "{\"avantages\":[{\"categorie\":\"RI\",\"type\":\"unknown\"," +
                "\"valeur\":2.5,\"remise\":1.0,\"dateFin\":\"2018-12-03T10:15:30+01:00\"," +
                "\"maxDeclenchement\":3}]}",
        )
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_productjson_with_no_discount_to_product_with_no_discount() {
        // Given
        val json = data.json.product.copy(
            price = 10.0,
            strikethroughPrice = 0.0,
            benefits = emptyList(),
        )
        val expected = data.domain.puProduct.copy(
            initialPrice = 10.0,
            benefits = emptyList(),
            strikethroughPrice = null,
            benefitsJson = "{\"avantages\":[]}",
        )
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_min_weight_for_pvi_product() {
        // Given
        val json = data.json.product.copy(
            type = ProductJson.ProductTypeJson("PVI", ""),
            minWeight = 150,
            pviIncrement = 50,
        )
        val expected = data.domain.puProduct.copy(
            type = Product.ProductType.PVI,
            firstQuantityIncrement = 150,
            quantityIncrement = 50,
        )
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product).isEqualTo(expected)
    }

    @Test
    fun should_map_min_weight_for_not_pvi_product() {
        // Given
        val json = data.json.product.copy(
            type = ProductJson.ProductTypeJson("PU", ""),
            minWeight = 150,
            pviIncrement = 1,
        )
        val expected = data.domain.puProduct.copy(
            type = Product.ProductType.PU,
            firstQuantityIncrement = 1,
            quantityIncrement = 1,
        )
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
        // Given
        val json = data.json.product.copy(pictograms = emptyList())

        // When
        val product = json.toProduct()

        // Then
        // First of all, do not crash ! Then...
        Truth.assertThat(product.pictograms).isEmpty()
    }

    @Test
    fun should_have_a_pictogram() {
        // Given
        val json = data.json.product
        val expected = data.domain.puProduct.pictograms
        // When
        val product = json.toProduct()
        // Then
        Truth.assertThat(product.pictograms).isEqualTo(expected)
    }

    @Test
    fun should_have_a_collector_when_collectorPartners_is_true_and_collectorLabel_collectorIcon_exist() {
        // Given
        val collectorLabel = "Craker"
        val collectorPoint = 10
        val collectorIcon =
            "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/14623.png"
        val json = data.json.product.copy(
            isCollectorPartners = true,
            collectorLabel = collectorLabel,
            collectorPoint = collectorPoint,
            collectorIcon = collectorIcon,
        )
        val expected = Collector(collectorLabel, collectorIcon, collectorPoint)

        // When
        val product = json.toProduct()

        // Then
        Truth.assertThat(product.collector).isEqualTo(expected)
    }

    @Test
    fun should_have_null_collector_when_collectorPartner_is_false() {
        // Given
        val collectorLabel = "Craker"
        val collectorPoint = 10
        val collectorIcon =
            "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/14623.png"
        val json = data.json.product.copy(
            isCollectorPartners = false,
            collectorLabel = collectorLabel,
            collectorPoint = collectorPoint,
            collectorIcon = collectorIcon,
        )

        // When
        val product = json.toProduct()

        // Then
        Truth.assertThat(product.collector).isEqualTo(null)
    }

    @Test
    fun should_have_null_collector_when_collectorPartner_is_true_and_collectorLabel_null() {
        // Given
        val collectorLabel = null
        val collectorPoint = 10
        val collectorIcon =
            "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/14623.png"
        val json = data.json.product.copy(
            isCollectorPartners = true,
            collectorLabel = collectorLabel,
            collectorPoint = collectorPoint,
            collectorIcon = collectorIcon,
        )

        // When
        val product = json.toProduct()

        // Then
        Truth.assertThat(product.collector).isEqualTo(null)
    }

    @Test
    fun should_have_null_collector_when_collectorPartner_is_true_and_collectorIcon_null() {
        // Given
        val collectorLabel = "Craker"
        val collectorPoint = 10
        val collectorIcon = null
        val json = data.json.product.copy(
            isCollectorPartners = true,
            collectorLabel = collectorLabel,
            collectorPoint = collectorPoint,
            collectorIcon = collectorIcon,
        )

        // When
        val product = json.toProduct()

        // Then
        Truth.assertThat(product.collector).isEqualTo(null)
    }

    /**
     * @since 2018-11-29 : real example in prod, product price is 0€
     */
    @Suppress("LongMethod")
    @Test
    fun should_parse_product_correctly_when_it_is_PUP_with_discount_PER() {
        // Given
        val mockPreferences = mock<SharedPreferences>()
        FeatureFlippingLocal.init(mockPreferences)
        val json = "{\n" +
            "      \"idProduit\": \"3220035220007\",\n" +
            "      \"produitEan13\": \"3220035220007\",\n" +
            "      \"typeProduit\": {\n" +
            "        \"code\": \"PUP\",\n" +
            "        \"value\": \"Pièce avec poids\"\n" +
            "      },\n" +
            "      \"unitePrixVente\": {\n" +
            "        \"value\": \"€/Kg\"\n" +
            "      },\n" +
            "      \"pviIncrement\": 1,\n" +
            "      \"capacite\": 750,\n" +
            "      \"qteMaxPanier\": 99,\n" +
            "      \"marque\": \"Saint Louis\",\n" +
            "      \"libelle\": \"Cassonade\",\n" +
            "      \"conditionnement\": \"la brique de 750 g\",\n" +
            "      \"prix\": 0.7700,\n" +
            "      \"images\": [\n" +
            "        \"https://driveimg1.intermarche.com/fr/Ressources/images" +
            "/produit/zoom/FB28FD39570923E3816018881A475DAE.jpg\"\n" +
            "      ],\n" +
            "      \"privateData\": \"{\\\"nfProductId\\\":28703}\",\n" +
            "      \"prixBarre\": 1.5400,\n" +
            "      \"prixKg\": 1.0300,\n" +
            "      \"stock\": 999999,\n" +
            "      \"favori\": false,\n" +
            "      \"precommande\": false,\n" +
            "      \"collectorPartenaire\": true,\n" +
            "      \"libelleVignette\": \"NoëXXL\",\n" +
            "      \"vignetteCollector\": 1,\n" +
            "      \"pictoCollector\": \"https://driveimg1.intermarche.com/fr/Ressources/images" +
            "/publication/16916.png\",\n" +
            "      \"pictogrammes\": [],\n" +
            "      \"avantages\": [\n" +
            "        {\n" +
            "          \"dateFin\": \"2018-12-02T23:59:59.999999999+01:00\",\n" +
            "          \"remise\": 0.7700,\n" +
            "          \"maxDeclenchement\": 99,\n" +
            "          \"dateDebut\": \"2018-11-20T00:00:00+01:00\",\n" +
            "          \"categorie\": \"RI\",\n" +
            "          \"type\": \"PCT\",\n" +
            "          \"valeur\": 50\n" +
            "        },\n" +
            "        {\n" +
            "          \"dateFin\": \"2018-12-02T23:59:59.999999999+01:00\",\n" +
            "          \"categorie\": \"PROSPECTUS\"\n" +
            "        }\n" +
            "      ],\n" +
            "      \"poidsMinimum\": 750,\n" +
            "      \"idUnivers\": 2874,\n" +
            "      \"idRayon\": 4677,\n" +
            "      \"idFamille\": 4682,\n" +
            "      \"idSousFamille\": 0,\n" +
            "      \"compatibleConsigne\": true,\n" +
            "      \"substituable\": false,\n" +
            "      \"dispoCataloguePdv\": true,\n" +
            "      \"produitsLot\": []\n" +
            "    }"
        val productJson = buildGson().fromJson(json, ProductJson::class.java)

        // When
        val product = productJson.toProduct()

        // Then
        assertThat(product.initialPrice).isEqualTo(1.54)
        assertThat(product.price).isEqualTo(0.77)
        assertThat(product.benefits).isNotEmpty()
        assertThat(product.benefits[0]).isInstanceOf(Discount::class.java)
        val discount = product.benefits[0] as Discount
        assertThat(discount.unitAmount).isEqualTo(0.77)
    }

    @Test
    fun shoul_parse_tracking_struct_present() {
        // Given
        val productJson = data.json.product.copy(
            trackingCode = "code_old",
            tracking = TrackingJson(code = "code_new", type = "NEW_TYPE"),
        )

        // When
        val product = productJson.toProduct()

        // Then
        assertEquals(product.tracking?.code, "code_new")
        assertEquals(product.tracking?.type, "NEW_TYPE")
    }

    @Test
    fun shoul_parse_tracking_deprecated_trackingCode_field() {
        // Given
        val productJson = data.json.product.copy(
            trackingCode = "code_old",
            tracking = null,
        )

        // When
        val product = productJson.toProduct()

        // Then
        assertEquals(product.tracking?.code, "code_old")
        assertEquals(product.tracking?.type, "PREDIGGO")
    }

    @Test
    fun should_drop_strikethroughPrice_when_is_equal_zero() {
        val productJson = data.json.product.copy(
            strikethroughPrice = 0.0,
        )
        val product = productJson.toProduct()
        Truth.assertThat(product.strikethroughPrice).isNull()
    }

    @Test
    fun should_drop_strikethroughPrice_when_we_have_a_benefit() {
        val productJson = data.json.product.copy(
            strikethroughPrice = 10.0,
        )
        val product = productJson.toProduct()
        Truth.assertThat(product.strikethroughPrice).isNull()
    }

    @Test
    fun testDeliveryMinDaysShouldEquals4AccordingStandardCode() {
        val mkpProductTotalDeliveryMinDays = data.domain.mkpProduct.marketPlace?.delivery?.modes?.find {
            it.isStandard
        }?.totalDeliveryMinDays

        val expectedOutput = 4
        assertEquals(expectedOutput, mkpProductTotalDeliveryMinDays)
    }

    @Test
    fun testShouldReturnNullWhenMarketPlaceIsNull() {
        val mkpProduct = data.domain.mkpProduct.copy(marketPlace = null)
        val mkpProductTotalDeliveryMinDays = mkpProduct.marketPlace?.delivery?.modes?.find {
            it.isStandard
        }?.totalDeliveryMinDays
        assertNull(mkpProductTotalDeliveryMinDays)
    }

    @Test
    fun testShouldReturnNullWhenDeliveryIsNull() {
        val mkpProduct = data.domain.mkpProduct.copy(
            marketPlace = ProductMarketPlace(
                delivery = null,
                offerId = "",
                offers = emptyList(),
                state = "",
                benefits = emptyList(),
                seller = null,
            ),
        )
        val mkpProductTotalDeliveryMinDays = mkpProduct.marketPlace?.delivery?.modes?.find {
            it.isStandard
        }?.totalDeliveryMinDays
        assertNull(mkpProductTotalDeliveryMinDays)
    }

    @Test
    fun testShouldReturnNullWhenDeliveryModeIsNull() {
        val mkpProduct = data.domain.mkpProduct.copy(
            marketPlace =
            ProductMarketPlace(
                delivery = Delivery(
                    label = "MKP",
                    shippingPrice = 20.2,
                    shippingMode = "Livraison en magasin",
                    modes = null,
                    type = null,
                ),
                offerId = "",
                offers = emptyList(),
                state = "",
                benefits = emptyList(),
                seller = null,
            ),
        )
        val mkpProductTotalDeliveryMinDays = mkpProduct.marketPlace?.delivery?.modes?.find {
            it.isStandard
        }?.totalDeliveryMinDays
        assertNull(mkpProductTotalDeliveryMinDays)
    }

    @Test
    fun testCustomBannerObjectWhenAllPropertiesArePresent() {
        val customBannerJson = data.domain.customBannerJson.copy(
            backgroundColor = "#000000",
            textColor = "#FFFFFF",
            title = "Custom Banner",
        )

        val customBanner = customBannerJson.toDomain()

        assertEquals("#000000", customBanner?.backgroundColor)
        assertEquals("#FFFFFF", customBanner?.textColor)
        assertEquals("Custom Banner", customBanner?.title)
    }

    @Test
    fun testCustomBannerReturnNullWhenBackgroundColorIsMissing() {
        val customBannerJson = data.domain.customBannerJson.copy(
            backgroundColor = null,
            textColor = "#FFFFFF",
            title = "Custom Banner",
        )

        val customBanner = customBannerJson.toDomain()

        assertNull(customBanner)
    }

    @Test
    fun testCustomBannerReturnNullWhenTextColorIsMissing() {
        val customBannerJson = data.domain.customBannerJson.copy(
            backgroundColor = "#000000",
            textColor = null,
            title = "Custom Banner",
        )

        val customBanner = customBannerJson.toDomain()

        assertNull(customBanner)
    }

    @Test
    fun testCustomBannerReturnNullWhenTitleMissing() {
        val customBannerJson = data.domain.customBannerJson.copy(
            backgroundColor = "#000000",
            textColor = "#FFFFFF",
            title = null,
        )

        val customBanner = customBannerJson.toDomain()

        assertNull(customBanner)
    }
}
