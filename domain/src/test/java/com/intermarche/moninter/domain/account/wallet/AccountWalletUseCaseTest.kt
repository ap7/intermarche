package com.intermarche.moninter.domain.account.wallet

import com.google.common.truth.Truth
import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.AccountService
import com.intermarche.moninter.domain.account.accountFixture
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.domain.store.storeFixture
import com.intermarche.moninter.domain.store.user.NoLocalStoreIdFound
import com.intermarche.moninter.domain.store.user.UserLocalStoreRepository
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.mock
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class AccountWalletUseCaseTest {

    private val onlinePreferences: OnlinePreferences = mock()
    private val accountService: AccountService = mock()
    private val userLocalStoreRepository: UserLocalStoreRepository = mock()
    private lateinit var accountWalletUseCase: AccountWalletUseCase

    @Before
    fun setup() {
        given(onlinePreferences.getAccount()).willReturn(accountFixture)
        accountWalletUseCase =
            AccountWalletUseCase(onlinePreferences, accountService, userLocalStoreRepository)
    }

    @Test
    fun shouldFailWhenAccountIdIsNull() = runTest {
        // Given
        given(onlinePreferences.getAuthProfile()?.accountId).willReturn(null)
        given(userLocalStoreRepository.getLocalStore()).willReturn(storeFixture)

        // When
        val res = accountWalletUseCase.getAccountMeansOfPayments()

        // Then
        Truth.assertThat(res.isFailure).isTrue()
        Truth.assertThat(res.exceptionOrNull()).isInstanceOf(NoAccountFound::class.java)
    }

    @Test
    fun shouldFailWhenFirstNameIsBlank() = runTest {
        // Given
        given(onlinePreferences.getAccount()).willReturn(accountFixture.copy(firstName = ""))
        given(userLocalStoreRepository.getLocalStore()).willReturn(storeFixture)

        // When
        val res = accountWalletUseCase.getAccountMeansOfPayments()

        // Then
        Truth.assertThat(res.isFailure).isTrue()
        Truth.assertThat(res.exceptionOrNull()).isInstanceOf(NoAccountFound::class.java)
    }

    @Test
    fun shouldFailWhenLastNameIsBlank() = runTest {
        // Given
        given(onlinePreferences.getAccount()).willReturn(accountFixture.copy(lastName = ""))
        given(userLocalStoreRepository.getLocalStore()).willReturn(storeFixture)

        // When
        val res = accountWalletUseCase.getAccountMeansOfPayments()

        // Then
        Truth.assertThat(res.isFailure).isTrue()
        Truth.assertThat(res.exceptionOrNull()).isInstanceOf(NoAccountFound::class.java)
    }

    @Test
    fun shouldFailWhenStoreIdIsNull() = runTest {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("765675"))
        given(userLocalStoreRepository.getLocalStore()?.id).willReturn(null)

        // When
        val res = accountWalletUseCase.getAccountMeansOfPayments()

        // Then
        Truth.assertThat(res.isFailure).isTrue()
        Truth.assertThat(res.exceptionOrNull()).isInstanceOf(NoLocalStoreIdFound::class.java)
    }

    @Test
    fun shouldSucceed() = runTest {
        // Given
        given(onlinePreferences.getAuthProfile()).willReturn(AuthProfile("765675"))
        given(userLocalStoreRepository.getLocalStore()).willReturn(storeFixture)
        given(accountWalletUseCase.getAccountMeansOfPayments())
            .willReturn(Result.success("url"))

        // When
        val res = accountWalletUseCase.getAccountMeansOfPayments()

        // Then
        Truth.assertThat(res.isSuccess).isTrue()
        Truth.assertThat(res.getOrNull()).isEqualTo("url")
    }
}
