package com.intermarche.moninter.domain.home.promotionbloc

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.product.Data
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import com.intermarche.moninter.utils.never
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import java.io.IOException

@RunWith(MockitoJUnitRunner::class)
@OptIn(ExperimentalCoroutinesApi::class)
class ConsumerPromotionProductUseCaseTest {

    private lateinit var useCase: ConsumerPromotionProductUseCase
    private val repository: ConsumerPromotionProductRepository = mock()
    private val userProfile: UserProfile = mock()
    private val userSession: UserSession = mock()
    private lateinit var data: Data

    @Before
    fun setup() {
        data = Data()
        useCase = ConsumerPromotionProductUseCase(repository, userProfile, userSession)
    }

    @Test
    fun shouldReturnSuccessResultWhenUserIsSignedSIn() = runTest {
        given(userSession.isSignedIn()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("12345"))
        val expectedProducts = listOf(data.pviProduct, data.pviProduct)
        given(repository.getConsumerPromotionProduct("12345"))
            .willReturn(Result.success(ConsumerPromotionProduct(expectedProducts)))

        val result = useCase.getConsumerPromotionProducts()

        assertTrue(result.isSuccess)
        assertEquals(expectedProducts, result.getOrNull()?.products)
    }

    @Test
    fun shouldReturnFailureResultWhenRepositoryThrowsException() = runTest {
        given(userSession.isSignedIn()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("12345"))
        val expectedException = IOException("Network Error")
        given(repository.getConsumerPromotionProduct("12345")).willReturn(Result.failure(expectedException))

        val result = useCase.getConsumerPromotionProducts()

        assertTrue(result.isFailure)
        assertEquals(expectedException, result.exceptionOrNull())
    }

    @Test
    fun shouldReturnSuccessResultWithEmptyProductsWhenUserIsNotSignedIn() = runTest {
        given(userSession.isSignedIn()).willReturn(false)
        val result = useCase.getConsumerPromotionProducts()
        assertTrue(result.isSuccess)
        assertTrue(result.getOrNull()?.products.isNullOrEmpty())
        verify(repository, never()).getConsumerPromotionProduct(any())
    }

    @Test
    fun shouldReturnSuccessResultWithEmptyProductsWhenUserIsSignedButNotHaveAuthProfile() = runTest {
        given(userSession.isSignedIn()).willReturn(true)
        given(userProfile.getAuthProfile()).willReturn(null)
        val result = useCase.getConsumerPromotionProducts()
        assertTrue(result.isSuccess)
        assertTrue(result.getOrNull()?.products.isNullOrEmpty())
    }
}
