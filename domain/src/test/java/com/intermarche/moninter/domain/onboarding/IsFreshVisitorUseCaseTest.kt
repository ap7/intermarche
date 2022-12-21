package com.intermarche.moninter.domain.onboarding

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.UserSession
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.MockitoAnnotations
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class IsFreshVisitorUseCaseTest {

    @OptIn(ExperimentalCoroutinesApi::class)
    private val testDispatcher = StandardTestDispatcher()

    @ExperimentalCoroutinesApi
    @get:Rule
    var coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    @Mock
    lateinit var userSession: UserSession

    @Mock
    lateinit var userLocalStoreRepository: UserLocalStoreRepository

    lateinit var useCaseTest: IsFreshVisitorUseCase

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        useCaseTest = IsFreshVisitorUseCase(userSession, userLocalStoreRepository)
    }

    @Test
    fun should_not_be_fresh_visitor_when_signed_in() {
        runTest {
            // Given
            given(userSession.isSignedIn()).willReturn(true)
            // Then
            Truth.assertThat(useCaseTest.execute()).isFalse()
        }
    }

    @Test
    fun should_not_be_fresh_visitor_when_contains_store() {
        runTest {
            // Given
            given(userSession.isSignedIn()).willReturn(false)
            given(userLocalStoreRepository.hasLocalStore()).willReturn(true)
            // Then
            Truth.assertThat(useCaseTest.execute()).isFalse()
        }
    }

    @Test
    fun should_be_fresh_visitor_otherwise() {
        runTest {
            // Given
            given(userSession.isSignedIn()).willReturn(false)
            given(userLocalStoreRepository.hasLocalStore()).willReturn(false)
            // Then
            Truth.assertThat(useCaseTest.execute()).isTrue()
        }
    }
}
