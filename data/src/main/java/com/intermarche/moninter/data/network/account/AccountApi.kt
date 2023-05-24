package com.intermarche.moninter.data.network.account

import com.intermarche.moninter.data.network.ErrorJson
import com.intermarche.moninter.data.network.account.activation.EmailActivationRequestJson
import com.intermarche.moninter.data.network.account.entity.NewAccountJson
import com.intermarche.moninter.data.network.account.management.AccountCreationRequestJson
import com.intermarche.moninter.data.network.account.management.AccountJson
import com.intermarche.moninter.data.network.account.management.UserAddressesJson
import com.intermarche.moninter.data.network.account.management.UserAddressesJson.UserAddressJson
import com.intermarche.moninter.data.network.account.newsletter.NewsletterOptionsJson
import com.intermarche.moninter.data.network.account.resetPassword.EmailRequestJson
import com.intermarche.moninter.data.network.account.resetPassword.NewPasswordRequestJson
import com.intermarche.moninter.data.network.store.StoreJson
import com.intermarche.moninter.domain.account.wallet.MeansOfPaymentRequestJson
import com.intermarche.moninter.domain.account.wallet.MeansOfPaymentResponseJson
import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AccountApi {

    @GET("/auth/v2/identity/verify_email")
    suspend fun validateEmail(
        @Query("email", encoded = true) email: String,
        @Query("scope") scope: String = VERIFY_EMAIL_SCOPE,
        @Header(CAPTCHA_HEADER_KEY) captchaToken: String?,
        @Header(CAPTCHA_HEADER_VERSION_KEY) captchaVersion: String?
    ): Response<Unit>

    @POST("gestiondecompte/v2/moncompte/validation")
    suspend fun validateFields(
        @Body fields: AccountJson,
        @Header(CAPTCHA_HEADER_KEY) captchaToken: String?
    ): Response<Unit>

    @POST("registration/v2/users")
    suspend fun createAccount(
        @Body request: AccountCreationRequestJson,
        @Header(CAPTCHA_HEADER_KEY) captchaToken: String?,
        @Header(CAPTCHA_HEADER_VERSION_KEY) captchaVersion: String?
    ): Response<ErrorJson>

    @GET("profile/v1/profiles/{accountId}")
    fun getAccount(@Path("accountId") accountId: String): Single<NewAccountJson>

    @PUT("gestiondecompte/v1/moncompte/{accountId}")
    fun updateAccount(@Path("accountId") accountId: String, @Body account: AccountJson): Completable

    @PUT("profile/v1/profiles/{accountId}")
    suspend fun updateSocialAccount(
        @Path("accountId") accountId: String,
        @Body accountRequest: NewAccountJson
    ): NewAccountJson

    @PATCH("profile/v1/profiles/{accountId}")
    suspend fun updateAccountNew(
        @Path("accountId") accountId: String,
        @Body account: NewAccountJson
    ): NewAccountJson

    @DELETE("profile/v1/profiles/{accountId}")
    suspend fun delete(@Path("accountId") accountId: String)

    /* *********************************************
     * Addresses
     * *********************************************/

    @GET("gestiondecompte/v1/moncompte/{accountId}/adresses")
    fun getUserAddresses(
        @Path("accountId") accountId: String,
        @Query("cart") fromCheckout: Boolean?
    ): Single<UserAddressesJson>

    @POST("gestiondecompte/v1/moncompte/{accountId}/adresses")
    fun createUserAddress(
        @Path("accountId") accountId: String,
        @Body userAddress: UserAddressJson
    ): Completable

    @PUT("gestiondecompte/v1/moncompte/{accountId}/adresses/{addressId}")
    fun updateUserAddress(
        @Path("accountId") accountId: String,
        @Path("addressId") addressId: Int,
        @Body userAddress: UserAddressJson
    ): Completable

    @DELETE("profile/v1/profiles/{accountId}/addresses/{addressId}")
    suspend fun deleteUserAddress(
        @Path("accountId") accountId: String,
        @Path("addressId") addressId: Int
    ): Response<Unit>

    /* *****************************************************
     * Favorite pdvs
     * *****************************************************/
    @GET("gestiondecompte/v1/moncompte/{accountId}/favorite-pdvs")
    fun getUserFavoriteStores(@Path("accountId") accountId: String): Single<List<StoreJson>>

    /* *****************************************************
     * wallet
     * *****************************************************/
    @POST("payment/v2/wallets")
    suspend fun getPELWalletUrl(@Body meansOfPaymentRequestJson: MeansOfPaymentRequestJson):
        MeansOfPaymentResponseJson

    @POST("registration/v2/users/activate_account")
    suspend fun activationEmail(@Body request: EmailActivationRequestJson): Response<Unit>

    @GET("profile/v1/profiles/{userId}/newsletters")
    fun getNewsletterOptions(@Path("userId") accountId: String): Single<NewsletterOptionsJson>

    @PATCH("profile/v1/profiles/{userId}/newsletters")
    fun updateNewsletterOptions(
        @Path("userId") accountId: String,
        @Body options: NewsletterOptionsJson
    ): Completable

    @POST("registration/v1/users/password_reset")
    fun requestRestPassword(@Body request: EmailRequestJson): Completable

    @POST("registration/v1/users/renew_activation")
    fun requestNewActivationEmailToken(@Body request: EmailRequestJson): Completable

    @POST("registration/v1/users/validate_password")
    fun requestNewPassword(@Body requestJson: NewPasswordRequestJson): Completable

    @POST("registration/v2/users/renew_activation")
    suspend fun requestAccountActivationEmail(@Body request: EmailRequestJson): Response<Unit>
}

const val CAPTCHA_HEADER_KEY = "X-ITM-CAPTCHA"
const val CAPTCHA_HEADER_VERSION_KEY = "X-Recaptcha-Version"
const val VERIFY_EMAIL_SCOPE = "IDENTITY_CREATION"
