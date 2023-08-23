package com.intermarche.moninter.data.network.cart

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.CartJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.CartSellerJson
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson.ShoppingCartJson.ItemJson
import com.intermarche.moninter.data.network.product.CatalogProduct.PDV
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.ProductJson.PictogramJson
import com.intermarche.moninter.data.network.store.delivery.toJson
import com.intermarche.moninter.data.utils.readStringContentFile
import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.SynchronizedItems.Cart
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartSeller
import com.intermarche.moninter.domain.cart.SynchronizedItems.CartType
import com.intermarche.moninter.domain.cart.SynchronizedItems.FilledSynchronizedItems
import com.intermarche.moninter.domain.cart.SynchronizedItems.Valorization
import com.intermarche.moninter.domain.product.ITM_SELLER_ID
import com.intermarche.moninter.domain.product.ITM_SELLER_NAME
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.Pictogram
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.given
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner
import org.threeten.bp.ZonedDateTime

@RunWith(MockitoJUnitRunner::class)
class MappingTest {
    @Mock
    lateinit var mockPreferences: SharedPreferences
    val gson = buildGson()

    private val dateTime = ZonedDateTime.of(
        2017,
        3,
        17,
        8,
        42,
        23,
        0,
        ZONE_ID_PARIS,
    )

    private val expectedDateTimeStr = "2017-03-17T08:42:23+01:00"

    private val valorization = ShoppingCartJson.ValorizationJson(
        totalDiscount = 2.02,
        totalLoyaltyCardBenefit = 1.01,
        loyaltyStatus = "SUCCESS",
        discountStatus = "SUCCESS",
        collectors = emptyList(),
    )

    val responseCart by lazy {
        ShoppingCartJson(
            lastSynchronizedDate = "2017-08-31T15:00:53+01:00".toDate(),
            valorization = valorization,
            amount = 349.55,
            animations = emptyList(),
            metaData = null,
            numberItems = 2,
            carts = listOf(
                CartJson(
                    "cartId",
                    emptyList(),
                    emptyList(),
                    valorization,
                    listOf(responseCartItem),
                    true,
                    amount = 349.55,
                    cartType = CartType.PDV,
                    numberItems = 1,
                    seller = CartSellerJson(ITM_SELLER_ID, ITM_SELLER_NAME),
                    volume = 0.0,
                ),
            ),
        )
    }

    val responseCartItem by lazy {
        ItemJson(
            product = ProductJson(
                productId = "3410280026190",
                privateData = "{\"nfProductId\": 2302}",
                itemId = "itemId",
                itemParentId = "itemParentId",
                ean13 = "3410280026190",
                type = productType1,
                unitSalesPriceType = unitSalesPriceType1,
                pviIncrement = 1,
                weightVolume = 1000,
                maxAmount = 99,
                brand = "Top Budget",
                label = "Pommes rissolées",
                packaging = "le sachet de 1 kg",
                price = 0.79,
                pricePerUnit = 0.79,
                strikethroughPrice = 0.0,
                imageUrls = listOf("http://ecorct5-img2.mousquetaires.com/fr/Ressources/images/produit/zoom/CDC468EC5CD0ED83B4A164FCAC6D9A27.jpg"),
                minWeight = null,
                stock = 4000,
                isSubstitutable = true,
                benefits = emptyList(),
                isDrive24Compatible = true,
                universeId = 12,
                pictograms = listOf(
                    PictogramJson(
                        9443,
                        6,
                        "",
                        "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/11835.jpg",
                        1,
                        "produit Bio",
                    ),
                ),
                shelveId = 15,
                familyId = 18,
                isAvailableInStore = true,
                isCollectorPartners = false,
                offers = null,
                marketPlace = null,
                catalog = PDV,
                collectorPoint = 0,
                lotListProductsJson = null,
            ),
            quantity = 4,
            acceptsSubstitution = true,
            amount = 3.16,
            comment = "",
            modificationDate = null,
        )
    }

    val productType1 by lazy { ProductJson.ProductTypeJson("PUP", "Pièce avec poids") }
    val unitSalesPriceType1 by lazy { ProductJson.UnitSalesPriceTypeJson(value = "€/Kg") }

    @Before
    fun setup() {
        FeatureFlippingLocal.isTesting = true
        FeatureFlippingLocal.init(sharedPreferences = mockPreferences)
    }

    @Test
    fun should_convert_date_to_json() {
        Truth.assertThat(dateTime.toJson()).isEqualTo(expectedDateTimeStr)
    }

    @Test
    fun should_map_valorization_success() {
        given(
            mockPreferences.getBoolean(
                FeatureFlippingConfig.getAdvantagesCartId(),
                false,
            ),
        ).willReturn(true)
        // Given
        val expected = FilledSynchronizedItems(
            lastSynchronizedDateTime = "2017-08-31T15:00:53+01:00".toDate(),
            items = emptyList(),
            totalLoyaltyCardBenefit = 1.01,
            totalDiscount = 2.02,
            acceptsSubstitution = true,
            amount = 349.55,
            itemsCount = 2,
            animations = emptyList(),
            collectors = emptyList(),
            cartId = null,
            conflict = null,
            detailPaniers = null,
            lotProductsList = emptyList(),
            carts = listOf(
                Cart(
                    cartId = "cartId",
                    lotProductsList = emptyList(),
                    animations = emptyList(),
                    valorization = Valorization(
                        totalDiscount = 2.02,
                        totalLoyaltyCardBenefit = 1.01,
                        collectors = emptyList(),
                    ),
                    items = listOf(
                        Item(
                            product = Product(
                                idProduit = "3410280026190",
                                ean13 = "3410280026190",
                                idProduitNtf = null,
                                itemId = "itemId",
                                itemParentId = "itemParentId",
                                brand = "Top Budget",
                                label = "Pommes rissolées",
                                conditioning = "Le sachet de 1 kg",
                                volume = 1000,
                                initialPrice = 0.79,
                                pricePerUnit = 0.79,
                                priceUnitLabel = "€/Kg",
                                firstQuantityIncrement = 1,
                                quantityIncrement = 1,
                                maxQuantityIncrementCount = 99,
                                stock = 4000,
                                isSubstitutable = true,
                                type = PUP,
                                imageUrl = "http://ecorct5-img2.mousquetaires.com/fr/Ressources/images/produit/zoom/CDC468EC5CD0ED83B4A164FCAC6D9A27.jpg",
                                imageUrls = listOf("http://ecorct5-img2.mousquetaires.com/fr/Ressources/images/produit/zoom/CDC468EC5CD0ED83B4A164FCAC6D9A27.jpg"),
                                privateData = "{\"nfProductId\": 2302}",
                                benefits = emptyList(),
                                benefitsJson = "{\"avantages\":[]}",
                                isCumbersome = false,
                                shelveId = 15,
                                familyId = 18,
                                pictograms = listOf(
                                    Pictogram(
                                        id = 9443,
                                        idCategory = 6,
                                        labelCategory = "",
                                        imageUrl = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/11835.jpg",
                                        idZone = 1,
                                        tooltip = "produit Bio",
                                    ),
                                ),
                                productOrigin = null,
                                universeId = 12,
                                isAvailableInStore = true,
                                collector = null,
                                marketPlace = null,
                                isMarketPlace = false,
                                offers = emptyList(),
                                typeLot = null,
                                lotItemQuantity = null,
                                lotId = null,
                                productsLotList = emptyList(),
                                standardProductScoreInnit = null,
                                customProductScoreInnit = null,
                                libelleGrammage = null,
                                weightUnit = null,
                            ),
                            quantityIncrementCount = 4,
                            acceptsSubstitution = true,
                            isSynced = true,
                            price = 3.16,
                            comment = "",
                            offerId = null,
                            seller = CartSeller(
                                id = ITM_SELLER_ID,
                                name = ITM_SELLER_NAME,
                                amount = 349.55,
                            ),
                        ),
                    ),
                    acceptsSubstitution = true,
                    cartType = CartType.PDV,
                    amount = 349.55,
                    numberItems = 1,
                    seller = CartSeller(
                        id = ITM_SELLER_ID,
                        name = ITM_SELLER_NAME,
                        amount = 349.55,
                    ),
                    conflict = null,
                    volume = 0.0,
                ),
            ),
        )
        // When
        val synchronizedItems = responseCart.toSynchronizedItems()
        // Then
        Truth.assertThat(synchronizedItems).isEqualTo(expected)
    }

    @Test
    @Suppress("LongMethod")
    fun should_map_valorization_success_ff_off() {
        given(
            mockPreferences.getBoolean(
                FeatureFlippingConfig.getAdvantagesCartId(),
                false,
            ),
        ).willReturn(false)
        // Given
        val expected = FilledSynchronizedItems(
            lastSynchronizedDateTime = "2017-08-31T15:00:53+01:00".toDate(),
            items = emptyList(),
            totalLoyaltyCardBenefit = 1.01,
            totalDiscount = null,
            acceptsSubstitution = true,
            amount = 349.55,
            itemsCount = 2,
            animations = emptyList(),
            collectors = emptyList(),
            cartId = null,
            conflict = null,
            detailPaniers = null,
            lotProductsList = emptyList(),
            carts = listOf(
                Cart(
                    cartId = "cartId",
                    lotProductsList = emptyList(),
                    animations = emptyList(),
                    valorization = Valorization(
                        totalDiscount = null,
                        totalLoyaltyCardBenefit = 1.01,
                        collectors = emptyList(),
                    ),
                    items = listOf(
                        Item(
                            product = Product(
                                idProduit = "3410280026190",
                                ean13 = "3410280026190",
                                idProduitNtf = null,
                                itemId = "itemId",
                                itemParentId = "itemParentId",
                                brand = "Top Budget",
                                label = "Pommes rissolées",
                                conditioning = "Le sachet de 1 kg",
                                volume = 1000,
                                initialPrice = 0.79,
                                pricePerUnit = 0.79,
                                priceUnitLabel = "€/Kg",
                                firstQuantityIncrement = 1,
                                quantityIncrement = 1,
                                maxQuantityIncrementCount = 99,
                                stock = 4000,
                                isSubstitutable = true,
                                type = PUP,
                                imageUrl = "http://ecorct5-img2.mousquetaires.com/fr/Ressources/images/produit/zoom/CDC468EC5CD0ED83B4A164FCAC6D9A27.jpg",
                                imageUrls = listOf("http://ecorct5-img2.mousquetaires.com/fr/Ressources/images/produit/zoom/CDC468EC5CD0ED83B4A164FCAC6D9A27.jpg"),
                                privateData = "{\"nfProductId\": 2302}",
                                benefits = emptyList(),
                                benefitsJson = "{\"avantages\":[]}",
                                isCumbersome = false,
                                shelveId = 15,
                                familyId = 18,
                                pictograms = listOf(
                                    Pictogram(
                                        id = 9443,
                                        idCategory = 6,
                                        labelCategory = "",
                                        imageUrl = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publication/11835.jpg",
                                        idZone = 1,
                                        tooltip = "produit Bio",
                                    ),
                                ),
                                productOrigin = null,
                                universeId = 12,
                                isAvailableInStore = true,
                                collector = null,
                                marketPlace = null,
                                isMarketPlace = false,
                                offers = emptyList(),
                                typeLot = null,
                                lotItemQuantity = null,
                                lotId = null,
                                productsLotList = emptyList(),
                                standardProductScoreInnit = null,
                                customProductScoreInnit = null,
                                libelleGrammage = null,
                                weightUnit = null,
                            ),
                            quantityIncrementCount = 4,
                            acceptsSubstitution = true,
                            isSynced = true,
                            price = 3.16,
                            comment = "",
                            offerId = null,
                            seller = CartSeller(
                                id = ITM_SELLER_ID,
                                name = ITM_SELLER_NAME,
                                amount = 349.55,
                            ),
                        ),
                    ),
                    acceptsSubstitution = true,
                    cartType = CartType.PDV,
                    amount = 349.55,
                    numberItems = 1,
                    seller = CartSeller(
                        id = ITM_SELLER_ID,
                        name = ITM_SELLER_NAME,
                        amount = 349.55,
                    ),
                    conflict = null,
                    volume = 0.0,
                ),
            ),
        )
        // When
        val synchronizedItems = responseCart.toSynchronizedItems()
        // Then
        Truth.assertThat(synchronizedItems).isEqualTo(expected)
    }

    @Test
    fun should_parse_unavailable_v2() {
        // Given
        val responseBody =
            readStringContentFile("shopping_cart_synchronize_response_2_invalids.json")

        // When
        val res = gson.fromJson(responseBody, ShoppingCartJson::class.java).toSynchronizedItems()
        // Then
        assertEquals(listOf("12345"), res.conflict?.unavailableProducts)
    }

    @Test
    fun should_parse_advantages_v2() {
        // Given
        val responseBody =
            readStringContentFile("shopping_cart_synchronize_response_2_invalids.json")

        // When
        val res = gson.fromJson(responseBody, ShoppingCartJson::class.java).toSynchronizedItems()

        // Then
        assertEquals(listOf("12345"), res.conflict?.invalidAdvantagesProducts)
    }

    @Test
    fun should_parse_nostocks_v2() {
        // Given
        val responseBody =
            readStringContentFile("shopping_cart_synchronize_response_2_invalids.json")

        // When
        val res = gson.fromJson(responseBody, ShoppingCartJson::class.java).toSynchronizedItems()

        // Then
        assertEquals(listOf("12345"), res.conflict?.noStockProducts)
    }

    @Test
    fun should_parse_partial_stocks_v2() {
        // Given
        val responseBody =
            readStringContentFile("shopping_cart_synchronize_response_2_invalids.json")

        // When
        val res = gson.fromJson(responseBody, ShoppingCartJson::class.java).toSynchronizedItems()

        // Then
        assertEquals(listOf("12345"), res.conflict?.stockChanged)
    }
}
