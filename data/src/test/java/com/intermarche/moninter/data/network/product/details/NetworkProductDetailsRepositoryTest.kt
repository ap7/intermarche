package com.intermarche.moninter.data.network.product.details

import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.initForTests
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class NetworkProductDetailsRepositoryTest {

    @Mock private lateinit var api: ProductSearchApi
    private lateinit var repository: NetworkProductDetailsRepository

    @Before
    fun setUp() {
        ItmSchedulers.initForTests()
        repository = NetworkProductDetailsRepository(api)
    }

    @Test
    fun should_get_success_response_when_api_call_succeeded() {
        // Given
        val detailsJson = Data.productDetailsJson
        given(api.productDetails(eq("storeId"), eq("productId")))
                .willReturn(Single.just(detailsJson))

        // When
        val test = repository.getProductDetails("storeId", "productId").test()

        // Then
        test.assertNoErrors()
                .assertComplete()
                .assertValueCount(1)
                .assertValueAt(0) {
                    it.value?.productInfo?.producer == detailsJson.categories.ingredients!!.producer &&
                            it.value?.productInfo?.advantages == detailsJson.categories.usefulInfo!!.advantages &&
                            it.value?.productInfo?.allergens == listOf("poisson", "lait", "œuf") &&
                            it.value?.productInfo?.ingredients == detailsJson.categories.ingredients!!.ingredients &&
                            it.value?.productInfo?.legal == detailsJson.categories.ingredients!!.legal &&
                            it.value?.productInfo?.notice == detailsJson.categories.ingredients!!.notice &&
                            it.value?.productInfo?.packaging == detailsJson.categories.usefulInfo!!.packaging &&
                            with(it.value?.nutritionFacts) {
                                this != null &&
                                        salt == detailsJson.categories.nutritionFacts!!.salt &&
                                        carbohydrates == detailsJson.categories.nutritionFacts!!.carbohydrates &&
                                        energyKJ == detailsJson.categories.nutritionFacts!!.energyKJ?.toInt()
                            }
                }

    }

    @Test
    fun should_transfer_error_response_when_error_on_WS() {
        // Given
        given(api.productDetails(any(), any())).willReturn(Single.error(RuntimeException("Test error.")))

        // When
        val test = repository.getProductDetails("storeId", "productId").test()

        // Then
        test.assertError(RuntimeException::class.java)

    }

}