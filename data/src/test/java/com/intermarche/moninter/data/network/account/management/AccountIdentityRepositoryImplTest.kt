package com.intermarche.moninter.data.network.account.management

import com.google.common.truth.Truth.assertThat
import com.intermarche.moninter.data.network.account.AccountIdentityApi
import com.intermarche.moninter.data.network.account.entity.UpdateEmailRequest
import com.intermarche.moninter.data.network.account.entity.UpdatePasswordRequest
import com.intermarche.moninter.utils.CoroutinesTestRule
import com.intermarche.moninter.utils.any
import com.intermarche.moninter.utils.given
import com.intermarche.moninter.utils.then
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.junit.MockitoJUnitRunner
import retrofit2.Response

@ExperimentalCoroutinesApi
@RunWith(MockitoJUnitRunner::class)
class AccountIdentityRepositoryImplTest {

    companion object {
        private const val USER_ID = "userId"
        private const val NEW_MAIL_ADDRESS = "newMail@yopmail.com"
        private const val OLD_PASSWORD = "MyOldPassword"
        private const val NEW_PASSWORD = "MyNewPassword"
    }

    @Mock
    lateinit var accountIdentityApi: AccountIdentityApi

    @InjectMocks
    lateinit var repository: AccountIdentityRepositoryImpl

    @get:Rule
    val coroutinesTestRule = CoroutinesTestRule()

    @Before
    fun setUp() = runTest {
        given(accountIdentityApi.updateAccountEmail(any(), any())).willReturn(
            Response.success(Unit),
        )
        given(accountIdentityApi.updateAccountPassword(any(), any())).willReturn(
            Response.success(Unit),
        )
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(accountIdentityApi)
    }

    @Test
    fun updateAccountEmailShouldSuccessWhenApiSuccess() = runTest {
        val result = repository.updateAccountEmail(
            userId = USER_ID,
            newEmail = NEW_MAIL_ADDRESS,
        )
        then(accountIdentityApi).should().updateAccountEmail(
            userId = USER_ID,
            updateEmailRequest = UpdateEmailRequest(email = NEW_MAIL_ADDRESS),
        )
        assertThat(result.isSuccess).isTrue()
    }

    @Test
    fun updateAccountEmailShouldFailWhenApiFail() = runTest {
        given(accountIdentityApi.updateAccountEmail(any(), any())).willReturn(
            Response.error(400, "".toResponseBody()),
        )
        val result = repository.updateAccountEmail(
            userId = USER_ID,
            newEmail = NEW_MAIL_ADDRESS,
        )
        then(accountIdentityApi).should().updateAccountEmail(
            userId = USER_ID,
            updateEmailRequest = UpdateEmailRequest(email = NEW_MAIL_ADDRESS),
        )
        assertThat(result.isFailure).isTrue()
    }

    @Test
    fun updateAccountEmailShouldFailWhenException() = runTest {
        given(accountIdentityApi.updateAccountEmail(any(), any())).willThrow(
            NullPointerException(),
        )
        val result = repository.updateAccountEmail(
            userId = USER_ID,
            newEmail = NEW_MAIL_ADDRESS,
        )
        then(accountIdentityApi).should().updateAccountEmail(
            userId = USER_ID,
            updateEmailRequest = UpdateEmailRequest(email = NEW_MAIL_ADDRESS),
        )
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()?.cause).isInstanceOf(NullPointerException::class.java)
    }

    @Test
    fun updateAccountPasswordShouldSuccessWhenApiSuccess() = runTest {
        val result = repository.updateAccountPassword(
            userId = USER_ID,
            oldPassword = OLD_PASSWORD,
            newPassword = NEW_PASSWORD,
        )
        then(accountIdentityApi).should().updateAccountPassword(
            userId = USER_ID,
            updatePasswordRequest = UpdatePasswordRequest(
                oldPassword = OLD_PASSWORD,
                newPassword = NEW_PASSWORD,
            ),
        )
        assertThat(result.isSuccess).isTrue()
    }

    @Test
    fun updateAccountPasswordShouldFailWhenApiFail() = runTest {
        given(accountIdentityApi.updateAccountPassword(any(), any())).willReturn(
            Response.error(400, "".toResponseBody()),
        )
        val result = repository.updateAccountPassword(
            userId = USER_ID,
            oldPassword = OLD_PASSWORD,
            newPassword = NEW_PASSWORD,
        )
        then(accountIdentityApi).should().updateAccountPassword(
            userId = USER_ID,
            updatePasswordRequest = UpdatePasswordRequest(
                oldPassword = OLD_PASSWORD,
                newPassword = NEW_PASSWORD,
            ),
        )
        assertThat(result.isFailure).isTrue()
    }

    @Test
    fun updateAccountPasswordShouldFailWhenException() = runTest {
        given(accountIdentityApi.updateAccountPassword(any(), any())).willThrow(
            NullPointerException(),
        )
        val result = repository.updateAccountPassword(
            userId = USER_ID,
            oldPassword = OLD_PASSWORD,
            newPassword = NEW_PASSWORD,
        )
        then(accountIdentityApi).should().updateAccountPassword(
            userId = USER_ID,
            updatePasswordRequest = UpdatePasswordRequest(
                oldPassword = OLD_PASSWORD,
                newPassword = NEW_PASSWORD,
            ),
        )
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()?.cause).isInstanceOf(NullPointerException::class.java)
    }
}
