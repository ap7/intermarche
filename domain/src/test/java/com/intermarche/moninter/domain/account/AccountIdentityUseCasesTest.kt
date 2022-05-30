package com.intermarche.moninter.domain.account

import android.accounts.NetworkErrorException
import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.domain.EmailUnchangedError
import com.intermarche.moninter.domain.NoAccountFound
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.auth.AuthProfile
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.eq
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.then
import io.reactivex.Completable
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class AccountIdentityUseCasesTest {

    @Mock
    lateinit var accountService: AccountService

    @Mock
    lateinit var userProfile: UserProfile

    @Mock
    lateinit var identityRepository: AccountIdentityRepository

    private lateinit var usesCases: AccountIdentityUseCases
    private val fakeMail = "part@part.fr"
    private val fakeAccountId = "fakeAccountId"
    private val fakeToken = "token"
    private val fakeCurrentPassword = "currentPassword"
    private val fakeNewPassword = "newPassword"

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule()

    @Before
    fun setUp() {
        usesCases = AccountIdentityUseCases(accountService, userProfile, identityRepository)
    }

    @After
    fun tearDown() {
        Mockito.verifyNoMoreInteractions(accountService, userProfile, identityRepository)
    }

    @Test
    fun updateEmailShouldReturnErrorWhenNoAccount() = runTest {
        given(userProfile.getAuthProfile()).willReturn(null)
        val result = usesCases.updateEmail("newMail@gmail.com")
        then(userProfile).should().getAuthProfile()

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(NoAccountFound::class.java)
    }

    @Test
    fun updateEmailShouldReturnErrorWhenAccountIdIsBlank() = runTest {
        given(userProfile.getAuthProfile()).willReturn(
            AuthProfile(
                accessToken = "token",
                accountId = "  "
            )
        )
        val result = usesCases.updateEmail("newMail@gmail.com")
        then(userProfile).should().getAuthProfile()

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(NoAccountFound::class.java)
    }

    @Test
    fun updateEmailShouldReturnErrorWhenMailUnchanged() = runTest {
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "fakeAccountId"))
        given(userProfile.getAccount()).willReturn(Data.partAccount.copy(email = fakeMail))

        val result = usesCases.updateEmail(fakeMail.uppercase())
        then(userProfile).should().getAuthProfile()
        then(userProfile).should().getAccount()

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(EmailUnchangedError::class.java)
    }

    @Test
    fun updateEmailShouldReturnErrorWhenRequestFail() = runTest {
        given(userProfile.getAuthProfile()).willReturn(AuthProfile(fakeToken, fakeAccountId))
        given(userProfile.getAccount()).willReturn(Data.partAccount.copy(email = fakeMail))
        given(accountService.updateAccount(eq(fakeAccountId), any())).willReturn(
            Completable.error(
                IllegalStateException()
            )
        )

        val result = usesCases.updateEmail("new_part@part.fr")
        then(userProfile).should().getAuthProfile()
        then(userProfile).should().getAccount()
        then(accountService).should().updateAccount(any(), any())

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(IllegalStateException::class.java)
    }

    @Test
    fun updateEmailShouldReturnSuccessWhenRequestSuccess() = runTest {
        given(userProfile.getAuthProfile()).willReturn(AuthProfile(fakeToken, fakeAccountId))
        given(userProfile.getAccount()).willReturn(Data.partAccount.copy(email = fakeMail))
        given(accountService.updateAccount(eq(fakeAccountId), any())).willReturn(
            Completable.complete()
        )

        val result = usesCases.updateEmail("new_part@part.fr")
        then(userProfile).should().getAuthProfile()
        then(userProfile).should().getAccount()
        then(accountService).should().updateAccount(any(), any())

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isNotNull()
    }

    @Test
    fun updatePasswordShouldReturnErrorWhenNoAccount() = runTest {
        given(userProfile.getAuthProfile()).willReturn(null)
        val result = usesCases.updatePassword(fakeCurrentPassword, fakeNewPassword)

        then(userProfile).should().getAuthProfile()
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(NoAccountFound::class.java)
    }

    @Test
    fun updatePasswordShouldReturnErrorWhenAccountIdIsBlank() = runTest {
        given(userProfile.getAuthProfile()).willReturn(AuthProfile("token", "  "))
        val result = usesCases.updatePassword(fakeCurrentPassword, fakeNewPassword)

        then(userProfile).should().getAuthProfile()
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(NoAccountFound::class.java)
    }

    @Test
    fun updatePasswordShouldReturnErrorWhenRequestFail() = runTest {
        given(userProfile.getAuthProfile()).willReturn(AuthProfile(fakeToken, fakeAccountId))
        given(identityRepository.updateAccountPassword(eq(fakeAccountId), any(), any())).willReturn(
            Result.failure(NetworkErrorException())
        )

        val result = usesCases.updatePassword(fakeCurrentPassword, fakeNewPassword)
        then(userProfile).should().getAuthProfile()
        then(identityRepository).should().updateAccountPassword(eq(fakeAccountId), any(), any())

        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isInstanceOf(NetworkErrorException::class.java)
    }

    @Test
    fun updatePasswordShouldReturnSuccessWhenRequestSuccess() = runTest {
        given(userProfile.getAuthProfile()).willReturn(AuthProfile(fakeToken, fakeAccountId))
        given(identityRepository.updateAccountPassword(eq(fakeAccountId), any(), any())).willReturn(
            Result.success(Unit)
        )

        val result = usesCases.updatePassword(fakeCurrentPassword, fakeNewPassword)
        then(userProfile).should().getAuthProfile()
        then(identityRepository).should().updateAccountPassword(eq(fakeAccountId), any(), any())

        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isNotNull()
    }
}
