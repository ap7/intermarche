package com.intermarche.moninter.domain.order.marketplace

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.then
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runBlockingTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.junit.MockitoJUnitRunner

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class MkpSellerContactUseCasesTest {

    @Mock
    lateinit var repository: MkpSellerContactRepository

    @Mock
    lateinit var userProfile: UserProfile

    @InjectMocks
    lateinit var useCases: MkpSellerContactUseCases

    @Before
    fun setUp() = runBlockingTest {
        given(userProfile.getAuthProfile()).willReturn(
            AuthProfile(
                accessToken = "accessToken",
                accountId = "accountId"
            )
        )
        given(
            repository.fetchUserDiscussionForCommand(
                any(),
                any()
            )
        ).willReturn(Result.success(emptyList()))
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(userProfile, repository)
    }

    @Test
    fun fetchUserDiscussionForOrderWhenRepositorySuccessAndUserConnectedWillReturnThreadList() =
        runBlockingTest {
            val result = useCases.fetchUserDiscussionForOrder("orderId")
            then(repository).should().fetchUserDiscussionForCommand(
                customerId = "accountId",
                orderId = "orderId"
            )
            then(userProfile).should().getAuthProfile()
            assertThat(result.isSuccess).isTrue()
            assertThat(result.getOrThrow()).isEqualTo(emptyList<Discussion>())
        }

    @Test
    fun fetchUserDiscussionForOrderWhenUserNotConnectedWillReturnError() =
        runBlockingTest {
            given(userProfile.getAuthProfile()).willReturn(null)
            val result = useCases.fetchUserDiscussionForOrder("orderId")
            then(repository).shouldHaveNoInteractions()
            then(userProfile).should().getAuthProfile()
            assertThat(result.isFailure).isTrue()
            assertThat(result.exceptionOrNull()).isInstanceOf(NoAccountFound::class.java)
        }

    @Test
    fun fetchUserDiscussionForOrderWhenApiFailWillReturnError() =
        runBlockingTest {
            given(
                repository.fetchUserDiscussionForCommand(
                    any(),
                    any()
                )
            ).willReturn(Result.failure(NullPointerException()))
            val result = useCases.fetchUserDiscussionForOrder("orderId")
            then(repository).should().fetchUserDiscussionForCommand(
                customerId = "accountId",
                orderId = "orderId"
            )
            then(userProfile).should().getAuthProfile()
            assertThat(result.isFailure).isTrue()
            assertThat(result.exceptionOrNull()).isInstanceOf(NullPointerException::class.java)
        }
}
