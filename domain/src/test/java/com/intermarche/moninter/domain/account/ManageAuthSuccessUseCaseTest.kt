package com.intermarche.moninter.domain.account

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.given
import junit.framework.Assert.assertTrue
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
        assertTrue(
            (res as ManageAuthSuccessUseCase.Action.ShouldChooseStore)
                .isAccountIncomplete
        )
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
    }

    @Test
    fun should_finish_with_success_when_complete_account() = runTest(testDispatcher) {
        // when
        given(userLocalStoreRepository.hasLocalStore()).willReturn(true)
        val res = useCase.execute(Data.partAccount.copy(type = Account.ProfileType.NATURAL))

        // then
        assertThat(res).isInstanceOf(
            ManageAuthSuccessUseCase.Action.FinishWithSuccess::class.java
        )
    }

    @Test
    fun should_go_to_storeLocator_when_no_local_store_and_account_complete() =
        runTest(testDispatcher) {
            // when
            given(userLocalStoreRepository.hasLocalStore()).willReturn(false)
            val res = useCase.execute(Data.partAccount.copy(type = Account.ProfileType.NATURAL))

            // then
            assertThat(res).isInstanceOf(
                ManageAuthSuccessUseCase.Action.ShouldChooseStore::class.java
            )
        }
}
