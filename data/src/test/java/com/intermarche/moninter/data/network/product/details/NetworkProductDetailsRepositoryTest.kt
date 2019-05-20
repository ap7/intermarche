package com.intermarche.moninter.data.network.product.details

import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.CATEGORISATION
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.INFORMATIONS
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.MARKETPLACE
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.NUTRISCORE
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.NUTRITION
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.ORIGINE
import com.intermarche.moninter.data.network.product.details.NetworkProductDetailsRepository.ProductDetailsApiExtensions.PRIX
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
        given(api.productDetails(eq("storeId"), eq("productId"), eq(listOf(CATEGORISATION.toString(),
                                                                           INFORMATIONS.toString(),
                                                                           MARKETPLACE.toString(),
                                                                           NUTRISCORE.toString(),
                                                                           NUTRITION.toString(),
                                                                           PRIX.toString(),
                                                                           ORIGINE.toString()))))
                .willReturn(Single.just(detailsJson))

        // When
        val test = repository.getProductDetails("storeId", "productId").test()

        // Then
        test.assertNoErrors()
                .assertComplete()
                .assertValueCount(1)
                .assertValueAt(0) {
                    //Ecotax assert
                    it.ecoparticipationDeee == 3.9 &&
                            //Nutriscore values assert
                            it.nutriscore!!.id == detailsJson.extension!!.nutriscore!!.id &&
                            it.nutriscore!!.label == detailsJson.extension!!.nutriscore!!.label &&
                            it.nutriscore!!.details!!.referenceUnit == detailsJson.extension!!.nutriscore!!.details!!.referenceUnit &&
                            it.nutriscore!!.details!!.label == detailsJson.extension!!.nutriscore!!.details!!.label &&
                            it.nutriscore!!.details!!.percentage == detailsJson.extension!!.nutriscore!!.details!!.percentage &&
                            //origin values assert
                            it.origin!!.origin == detailsJson.extension!!.origin!!.first().origin &&
                            it.origin!!.raisedAt == null &&
                            it.origin!!.killedAt == null &&
                            it.origin!!.specie == detailsJson.extension!!.origin!!.first().specie &&
                            //nutrition values assert
                            it.nutrition!!.label == detailsJson.extension!!.nutrition!!.label &&
                            it.nutrition!!.pictoUrl == detailsJson.extension!!.nutrition!!.pictoUrl &&
                            it.nutrition!!.sections == detailsJson.extension!!.nutrition!!.sections &&
                            //informations values assert
                            it.informations!!.label == detailsJson.extension!!.informations!!.label &&
                            it.informations!!.pictoUrl == detailsJson.extension!!.informations!!.pictoUrl &&
                            it.informations!!.sections == detailsJson.extension!!.informations!!.sections
                }

    }

    @Test
    fun should_transfer_error_response_when_error_on_WS() {
        // Given
        given(api.productDetails(any(), any(), any())).willReturn(Single.error(RuntimeException("Test error.")))

        // When
        val test = repository.getProductDetails("storeId", "productId").test()

        // Then
        test.assertError(RuntimeException::class.java)

    }

}