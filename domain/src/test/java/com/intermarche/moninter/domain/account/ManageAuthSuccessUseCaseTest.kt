package com.intermarche.moninter.domain.account

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class ManageAuthSuccessUseCaseTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule(testDispatcher)

    private lateinit var useCase: ManageAuthSuccessUseCase

    @Mock
    private lateinit var userLocalStoreRepository: UserLocalStoreRepository

    @Before
    fun setup() {
        useCase = ManageAuthSuccessUseCase(
            userLocalStoreRepository,
            testDispatcher
        )
    }

    @Test
    fun should_return_redirect_to_store_locator() = runTest(testDispatcher) {
        // given
        given(userLocalStoreRepository.hasLocalStore()).willReturn(false)

        // when
        val res = useCase.execute(Data.partAccount.copy(type = Account.ProfileType.INCOMPLETE))

        // then
        assertThat(res).isInstanceOf(ManageAuthSuccessUseCase.Action.ShouldChooseStore::class.java)
        assertThat(
            (res as ManageAuthSuccessUseCase.Action.ShouldChooseStore)
                .minimalAccountInfo.email
        ).isEqualTo(Data.partAccount.email)
        assertThat(
            res
                .minimalAccountInfo.firstName
        ).isEqualTo(Data.partAccount.firstName)
        assertThat(
            res
                .minimalAccountInfo.lastName
        ).isEqualTo(Data.partAccount.lastName)
    }

    @Test
    fun should_return_redirect_to_account_completion() = runTest(testDispatcher) {
        // given
        given(userLocalStoreRepository.hasLocalStore()).willReturn(true)

        // when
        val res = useCase.execute(Data.partAccount.copy(type = Account.ProfileType.INCOMPLETE))

        // then
        assertThat(res).isInstanceOf(
            ManageAuthSuccessUseCase.Action.ShouldCompleteAccount::class.java
        )
        assertThat(
            (res as ManageAuthSuccessUseCase.Action.ShouldCompleteAccount)
                .minimalAccountInfo.email
        ).isEqualTo(Data.partAccount.email)
        assertThat(
            res
                .minimalAccountInfo.firstName
        ).isEqualTo(Data.partAccount.firstName)
        assertThat(
            res
                .minimalAccountInfo.lastName
        ).isEqualTo(Data.partAccount.lastName)
    }

    @Test
    fun should_finish_with_success_when_complete_account() = runTest(testDispatcher) {
        // when
        val res = useCase.execute(Data.partAccount.copy(type = Account.ProfileType.NATURAL))

        // then
        assertThat(res).isInstanceOf(
            ManageAuthSuccessUseCase.Action.FinishWithSuccess::class.java
        )
    }
}
