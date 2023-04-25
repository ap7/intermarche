package com.intermarche.moninter.domain.endcap

import com.intermarche.moninter.domain.product.Data
import com.intermarche.moninter.utils.given
import io.reactivex.Single
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class EndCapUseCaseTest {
    @Mock
    private lateinit var repository: EndCapRepository

    private lateinit var useCase: EndCapUseCase

    private lateinit var data: Data

    @Before
    fun before() {
        data = Data()
    }

    @Before
    fun setUp() {
        useCase = EndCapUseCase(repository)
    }

    @Test
    fun getEndCapProductsShouldReturnExpectedProducts() {
        val storeId = "01736"
        val familyId = 6865
        val eans = listOf("3250392589967", "3250392589936")
        val product1 = data.pviProduct.copy(endCapProductLabel = "MEILLEUR PRIX")
        val product2 = data.pviProduct.copy(endCapProductLabel = "MIEUX MANGER")
        val products = listOf(product1, product2)

        given(repository.getEndCapProducts(storeId, familyId, eans))
            .willReturn(Single.just(products))

        val testObserver = useCase.getEndCapProducts(storeId, familyId, eans).test()

        testObserver.assertValue(products)
        testObserver.assertComplete()

        verify(repository).getEndCapProducts(storeId, familyId, eans)
    }

    @Test
    fun getEndCapProductsShouldReturnEmptyListOnError() {
        val storeId = "storeId"
        val familyId = 1
        val eans = listOf("ean1", "ean2", "ean3")

        given(repository.getEndCapProducts(storeId, familyId, eans))
            .willReturn(Single.error(Exception("Error fetching gondola products")))

        val testObserver = useCase.getEndCapProducts(storeId, familyId, eans).test()

        testObserver.assertValue(emptyList())
        testObserver.assertComplete()

        verify(repository).getEndCapProducts(storeId, familyId, eans)
    }
}
