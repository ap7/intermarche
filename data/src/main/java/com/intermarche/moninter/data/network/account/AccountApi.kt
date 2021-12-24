package com.intermarche.moninter.data.network.account

import com.intermarche.moninter.data.network.account.management.AccountJson
import com.intermarche.moninter.data.network.account.management.UserAddressesJson
import com.intermarche.moninter.data.network.account.management.UserAddressesJson.UserAddressJson
import com.intermarche.moninter.data.network.account.newsletter.NewsletterOptionsJson
import com.intermarche.moninter.data.network.account.restPasword.EmailRequestJson
import com.intermarche.moninter.data.network.account.restPasword.NewPasswordRequestJson
import com.intermarche.moninter.data.network.account.score.SmartConsoPreferencesQuestionnaireAnsweredValueJson
import com.intermarche.moninter.data.network.store.StoreJson
import com.intermarche.moninter.domain.account.MeansOfPaymentResponse
import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface AccountApi {

    @POST("gestiondecompte/v2/moncompte/validation")
    fun validateFields(
        @Body fields: AccountJson,
        @Header(CAPTCHA_HEADER_KEY) captchaToken: String?
    ): Completable

    @POST("gestiondecompte/v1/moncompte")
    fun createAccount(@Body account: AccountJson): Completable

    @GET("gestiondecompte/v1/moncompte/{accountId}")
    fun getAccount(@Path("accountId") accountId: String): Single<AccountJson>

    @PUT("gestiondecompte/v1/moncompte/{accountId}")
    fun updateAccount(@Path("accountId") accountId: String, @Body account: AccountJson): Completable

    @DELETE("gestiondecompte/v1/moncompte/{accountId}")
    fun delete(@Path("accountId") accountId: String): Completable

    /* *********************************************
     * Addresses
     * *********************************************/

    @GET("gestiondecompte/v1/moncompte/{accountId}/adresses")
    fun getUserAddresses(@Path("accountId") accountId: String): Single<UserAddressesJson>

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

    @DELETE("gestiondecompte/v1/moncompte/{accountId}/adresses/{addressId}")
    fun deleteUserAddress(
        @Path("accountId") accountId: String,
        @Path("addressId") addressId: Int
    ): Completable

    /* *****************************************************
     * Favorite pdvs
     * *****************************************************/
    @GET("gestiondecompte/v1/moncompte/{accountId}/favorite-pdvs")
    fun getUserFavoriteStores(@Path("accountId") accountId: String): Single<List<StoreJson>>

    /* *****************************************************
     * wallet
     * *****************************************************/
    @GET("gestiondecompte/v1/accounts/{accountId}/wallets")
    fun getPELWalletUrl(@Path("accountId") accountId: String): Single<MeansOfPaymentResponse>

    /* *****************************************************
   * Questionnaire Preferences
     * *****************************************************/
    @GET("preferences")
    fun getQuestionnairePreferencesAnswered(): Single<List<SmartConsoPreferencesQuestionnaireAnsweredValueJson>>

    @GET("gestiondecompte/v1/moncompte/activation")
    fun activationEmail(@Query("jeton") token: String): Completable

    @GET("gestiondecompte/v1/moncompte/{accountId}/newsletters")
    fun getNewsletterOptions(@Path("accountId") accountId: String): Single<NewsletterOptionsJson>

    @POST("gestiondecompte/v1/moncompte/{accountId}/newsletters")
    fun updateNewsletterOptions(
        @Path("accountId") accountId: String,
        @Body options: NewsletterOptionsJson
    ): Completable

    @POST("registration/v1/users/password_reset")
    fun requestRestPassword(@Body request: EmailRequestJson): Completable

    @POST("registration/v1/users/renew_activation")
    fun requestNewActivationEmailToken(@Body request: EmailRequestJson): Completable

    @POST("registration/v1/users/validate_password")
    fun requestNewPassword(@Body requestJson: NewPasswordRequestJson): Completable
}

const val CAPTCHA_HEADER_KEY = "X-ITM-CAPTCHA"
