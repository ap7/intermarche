package com.intermarche.moninter.data.network.product.details

import android.content.SharedPreferences
import com.google.common.truth.Truth
import com.intermarche.moninter.data.network.product.ProductMarketPlaceJson
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.CATEGORISATION
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.FEATURES
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.INFORMATIONS
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.NUTRISCORE
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.NUTRITION
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.ORIGINE
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.PRIX
import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.domain.product.Seller
import com.intermarche.moninter.domain.tools.analytics.partner.OriginType
import com.intermarche.moninter.domain.tools.analytics.partner.PartnerTrackingContextCollector
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import io.reactivex.Single
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.ArgumentMatchers
import org.mockito.Mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NetworkProductDetailsRepositoryTest {

    @Mock
    private lateinit var api: ProductSearchApi

    @Mock
    private lateinit var mockPreferences: SharedPreferences

    @Mock
    private lateinit var trackingProvider: PartnerTrackingContextCollector

    private lateinit var repository: NetworkProductDetailsRepository

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        FeatureFlippingLocal.init(mockPreferences)
        repository = NetworkProductDetailsRepository(
            productSearchApi = api,
            itmInterceptor = mock(),
            trackingContextCollector = trackingProvider,
        )
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(trackingProvider)
    }

    @Test
    fun should_get_success_response_when_api_call_succeeded() {
        // Given
        val detailsJson = Data.productDetailsJson
        given(
            api.productDetails(
                eq("storeId"),
                eq("productId"),
                eq(
                    listOf(
                        CATEGORISATION.toString(),
                        INFORMATIONS.toString(),
                        NUTRISCORE.toString(),
                        NUTRITION.toString(),
                        PRIX.toString(),
                        ORIGINE.toString(),
                        FEATURES.toString(),
                    ),
                ),
                ArgumentMatchers.isNull(),
                ArgumentMatchers.isNull(),
            ),
        )
            .willReturn(Single.just(detailsJson))

        // When
        val test = repository.getProductDetails("storeId", "productId").test()

        // Then
        test.assertNoErrors()
            .assertComplete()
            .assertValueCount(1)
            .assertValueAt(0) {
                it.get().ecoparticipationDeee == detailsJson.categories!!.global!!
                    .ecoparticipationDeee &&
                    it.get().productBrandImage == detailsJson.categories!!.global!!.imageMarque &&
                    // Nutriscore values assert
                    it.get().nutriscore!!.id == detailsJson.extension!!.nutriscore!!.id &&
                    it.get().nutriscore!!.label == detailsJson.extension!!.nutriscore!!.label &&
                    it.get().nutriscore!!.details!!.referenceUnit == detailsJson.extension!!
                        .nutriscore!!.details!!.referenceUnit &&
                    it.get().nutriscore!!.details!!.label == detailsJson.extension!!.nutriscore!!
                        .details!!.label &&
                    it.get().nutriscore!!.details!!.percentage == detailsJson.extension!!
                        .nutriscore!!.details!!.percentage &&
                    // origin values assert
                    it.get().origin!! == mutableMapOf(
                        "raisedAt" to "Melun",
                        "killedAt" to "Fleury Merogis",
                        "specie" to "Sauvage",
                        "bornAt" to "France",
                    )
                // nutrition values assert
                it.get().nutrition!!.label == detailsJson.extension!!.nutrition!!.label &&
                    it.get().nutrition!!.pictoUrl == detailsJson.extension!!.nutrition!!.pictoUrl &&
                    it.get().nutrition!!.sections == detailsJson.extension!!.nutrition!!.sections &&
                    // informations values assert
                    it.get().informations!!.label ==
                    detailsJson.extension!!.informations!!.label &&
                    it.get().informations!!.pictoUrl ==
                    detailsJson.extension!!.informations!!.pictoUrl &&
                    it.get().informations!!.sections ==
                    detailsJson.extension!!.informations!!.sections
            }
        verify(trackingProvider).generateTrackingData(originType = OriginType.Product)
        verify(trackingProvider).recycle()
    }

    @Test
    fun should_drop_value_in_origin_when_it_is_null() {
        val productCategoriesJsonCopy = Data.productCategoriesJson.copy(
            origin = mutableMapOf(
                "fishingSubZone" to null,
                "fishingZone" to "Mer",
                "origin" to "France",
            ),
        )
        val detailsJson = Data.productDetailsJson.copy(
            categories = productCategoriesJsonCopy,
        )
        given(
            api.productDetails(
                eq("storeId"),
                eq("productId"),
                eq(
                    listOf(
                        CATEGORISATION.toString(),
                        INFORMATIONS.toString(),
                        NUTRISCORE.toString(),
                        NUTRITION.toString(),
                        PRIX.toString(),
                        ORIGINE.toString(),
                        FEATURES.toString(),
                    ),
                ),
                ArgumentMatchers.isNull(),
                ArgumentMatchers.isNull(),
            ),
        )
            .willReturn(Single.just(detailsJson))
        val test = repository.getProductDetails("storeId", "productId").test()
        test.assertNoErrors()
            .assertComplete()
            .assertValueCount(1)
            .assertValueAt(0) {
                it.get().origin != null
                it.get().origin == mutableMapOf(
                    "fishingZone" to "Mer",
                    "origin" to "France",
                )
            }
        verify(trackingProvider).generateTrackingData(originType = OriginType.Product)
        verify(trackingProvider).recycle()
    }

    @Test
    fun should_map_private_tax_itm() {
        val productExtensionJsonCopy = Data.productExtensionJson.copy(
            features = ProductFeaturesJson(
                sections = listOf(
                    ProductInfoSectionsJson(
                        id = "taxe_copie_privee",
                        type = "double",
                        label = "copie privé",
                        value = "1",
                    ),
                ),
            ),
        )
        val detailsJson = Data.productDetailsJson.copy(
            extension = productExtensionJsonCopy,
        )
        given(
            api.productDetails(
                eq("storeId"),
                eq("productId"),
                eq(
                    listOf(
                        CATEGORISATION.toString(),
                        INFORMATIONS.toString(),
                        NUTRISCORE.toString(),
                        NUTRITION.toString(),
                        PRIX.toString(),
                        ORIGINE.toString(),
                        FEATURES.toString(),
                    ),
                ),
                ArgumentMatchers.isNull(),
                ArgumentMatchers.isNull(),
            ),
        )
            .willReturn(Single.just(detailsJson))

        val test = repository.getProductDetails("storeId", "productId").test()
        test.assertNoErrors()
            .assertComplete()
            .assertValueCount(1)
            .assertValueAt(0) {
                it.get().privateCopyTax == 1.0
            }
        verify(trackingProvider).generateTrackingData(originType = OriginType.Product)
        verify(trackingProvider).recycle()
    }

    @Test
    fun should_map_private_tax_MKP() {
        val productExtensionJsonCopy = Data.productExtensionJson.copy(
            features = ProductFeaturesJson(
                sections = listOf(
                    ProductInfoSectionsJson(
                        id = "taxe_copie_privee",
                        type = "double",
                        label = "copie privé",
                        value = "1",
                    ),
                ),
            ),
        )
        val detailsJson = Data.productDetailsJson.copy(
            extension = productExtensionJsonCopy,
            marketPlace = ProductMarketPlaceJson(
                offers = listOf(
                    Data.offerWithPrivateCopyTax,
                ),
                delivery = null,
                offerId = "1",
                benefits = emptyList(),
                seller = Seller(id = "1", name = "test", ratings = null, detailSeller = null),
                state = "Neuf",
            ),
        )
        given(
            api.productDetails(
                eq("storeId"),
                eq("productId"),
                eq(
                    listOf(
                        CATEGORISATION.toString(),
                        INFORMATIONS.toString(),
                        NUTRISCORE.toString(),
                        NUTRITION.toString(),
                        PRIX.toString(),
                        ORIGINE.toString(),
                        FEATURES.toString(),
                    ),
                ),
                ArgumentMatchers.isNull(),
                ArgumentMatchers.isNull(),
            ),
        )
            .willReturn(Single.just(detailsJson))

        val test = repository.getProductDetails("storeId", "productId").test()
        test.assertNoErrors()
            .assertComplete()
            .assertValueCount(1)
            .assertValueAt(0) {
                it.get().privateCopyTax == 3.0
            }
        verify(trackingProvider).generateTrackingData(originType = OriginType.Product)
        verify(trackingProvider).recycle()
    }

    @Test
    fun should_transfer_error_response_when_error_on_WS() {
        // Given
        given(api.productDetails(any(), any(), any(), any(), any())).willReturn(
            Single.error(
                RuntimeException("Test error."),
            ),
        )

        // When
        val test = repository.getProductDetails("storeId", "productId").test()

        // Then
        test.assertError(RuntimeException::class.java)
        verify(trackingProvider).generateTrackingData(originType = OriginType.Product)
        verify(trackingProvider, never()).recycle()
    }

    @Test
    fun should_parse_shop_id_in_product_details() {
        val productDetailJson =
            Data.productDetailsJson.copy(retailerBrandJson = RetailerBrandJson(shopId = "12314"))
        val productDetailsMapped = productDetailJson.toDomain(emptyList())

        Truth.assertThat(productDetailsMapped.shopId).isEqualTo("12314")
    }
}
