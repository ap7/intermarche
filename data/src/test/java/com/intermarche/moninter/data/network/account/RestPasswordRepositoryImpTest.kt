package com.intermarche.moninter.data.network.account

import com.google.gson.Gson
import com.intermarche.moninter.data.network.account.resetPassword.EmailRequestJson
import com.intermarche.moninter.data.network.account.resetPassword.NewPasswordRequestJson
import com.intermarche.moninter.data.network.account.resetPassword.ResetPasswordRepositoryImp
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.account.ResetPasswordActivationError
import com.intermarche.moninter.domain.account.TokenNewPasswordNotValidError
import com.intermarche.moninter.utils.given
import io.reactivex.Completable
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class RestPasswordRepositoryImpTest {
    @Mock
    lateinit var api: AccountApi
    lateinit var restPasswordRepositoryImp: ResetPasswordRepositoryImp

    @Before
    fun before() {
        restPasswordRepositoryImp = ResetPasswordRepositoryImp(api, Gson())
    }

    @Test
    fun should_skip_error_mail_not_found() {
        given(api.requestRestPassword(EmailRequestJson(email = "email"))).willReturn(
            Completable.error(
                BadRequestException(
                    errorBody = "{\n" +
                        "\t\"errors\": [{\n" +
                        "\t\t\"message\": \"The email yhwhhjjk@yopmail.com does not belong to any account\",\n" +
                        "\t\t\"code\": \"EMAIL_NOT_FOUND\"\n" +
                        "\t}]\n" +
                        "}",
                    throwable = Throwable(),
                ),
            ),
        )
        restPasswordRepositoryImp.resetPasswordRequest("email").test()
            .assertNoErrors()
    }

    @Test
    fun should_have_an_error_when_user_not_activited() {
        given(api.requestRestPassword(EmailRequestJson(email = "email"))).willReturn(
            Completable.error(
                BadRequestException(
                    errorBody = "{\n" +
                        "\t\"errors\": [{\n" +
                        "\t\t\"message\": \"The email yhwhhjjk@yopmail.com does not belong to any account\",\n" +
                        "\t\t\"code\": \"USER_NOT_ACTIVATED\"\n" +
                        "\t}]\n" +
                        "}",
                    throwable = Throwable(),
                ),
            ),
        )
        restPasswordRepositoryImp.resetPasswordRequest("email").test()
            .assertError {
                it is ResetPasswordActivationError && it.email == "email"
            }
    }

    @Test
    fun should_have_an_error_when_token_not_valid() {
        given(
            api.requestNewPassword(
                NewPasswordRequestJson(
                    password = "password",
                    token = "token",
                ),
            ),
        ).willReturn(
            Completable.error(
                BadRequestException(
                    errorBody = "{\n" +
                        "\t\"errors\": [{\n" +
                        "\t\t\"message\": \"The email yhwhhjjk@yopmail.com does not belong to any account\",\n" +
                        "\t\t\"code\": \"TOKEN_NOT_VALID\"\n" +
                        "\t}]\n" +
                        "}",
                    throwable = Throwable(),
                ),
            ),
        )
        restPasswordRepositoryImp.setNewPassword("token", password = "password").test()
            .assertError {
                it is TokenNewPasswordNotValidError
            }
    }
}
