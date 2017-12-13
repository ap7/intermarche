package com.intermarche.moninter.data.network.account

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.BadRequestException
import com.intermarche.moninter.data.network.UnexpectedException
import com.intermarche.moninter.data.network.account.AccountJson.CorporationJson
import com.intermarche.moninter.data.network.account.AccountJson.OptinJson
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.Account.Country
import com.intermarche.moninter.domain.account.Account.Gender
import com.intermarche.moninter.utils.DateFormatter
import io.reactivex.Completable
import io.reactivex.Single
import org.threeten.bp.LocalDate
import java.util.Locale

interface AccountService {
    fun validateFields(account: AccountRequest): Completable
    fun createAccount(account: AccountRequest): Completable
    fun updateAccount(accountId: String, account: AccountRequest): Completable
    fun identifyCard(accountId: String, account: AccountRequest): Completable
    fun getAccount(accountId: String): Single<Account>
}

class NetworkAccountService(private val accountApi: AccountApi,
                            private val onlinePreferences: OnlinePreferences,
                            private val genders: List<Gender>,
                            private val countries: List<Country>,
                            private val gson: Gson,
                            private val locale: Locale) : AccountService {

    override fun getAccount(accountId: String): Single<Account> {
        return accountApi.getAccount(accountId).map { it.toAccount(genders, countries) }
    }

    override fun identifyCard(accountId: String, account: AccountRequest): Completable {
        return Completable.create { emitter ->
            try {
                Thread.sleep(1000)
            } catch (e: InterruptedException) {
            } finally {
                emitter.onComplete()
            }
        }
    }

    override fun createAccount(account: AccountRequest): Completable {
        return account.toJson().flatMapCompletable { accountApi.createAccount(it).onErrorResumeNext(this::handleError) }
    }

    override fun updateAccount(accountId: String, account: AccountRequest): Completable {
        return account.toJson().flatMapCompletable { it ->
            accountApi.updateAccount(accountId, it)
                    .andThen(accountApi.getAccount(accountId)
                                     .doOnSuccess { accountJson -> onlinePreferences.saveAccount(accountJson.toAccount(genders, countries)) }
                                     .toCompletable())
        }
    }

    override fun validateFields(account: AccountRequest): Completable {
        return account.toJson().flatMapCompletable { accountApi.validateFields(it).onErrorResumeNext(this::handleError) }
    }

    private fun handleError(t: Throwable): Completable {
        return when (t) {
            is BadRequestException -> {
                try {
                    Completable.error(gson.fromJson(t.body.charStream(), FieldValidationException::class.java))
                } catch (e: Exception) {
                    Completable.error(UnexpectedException(e))
                }
            }
            else -> Completable.error(t)
        }
    }

    private fun AccountRequest.toJson(): Single<AccountJson> {
        return Single.create<AccountJson> { emitter ->
            try {
                val json = AccountJson(
                        storeId = storeId,
                        cellPhone = cellPhone,
                        phone = phone,
                        gender = gender?.value,
                        lastName = lastName,
                        firstName = firstName,
                        birthDate = birthDate,
                        email = email,
                        password = password,
                        address = address,
                        building = building,
                        sublocality = sublocality,
                        postCode = postCode,
                        city = city,
                        country = country?.code,
                        addressValidationDate = DateFormatter.format(LocalDate.now(), locale),
                        emailValidationDate = DateFormatter.format(LocalDate.now(), locale),
                        addressValidationStatus = 1,
                        loyaltyCardNumber = loyaltyCardNumber,
                        loyaltyStoreId = loyaltyStoreId,
                        isCreatingLoyaltyCard = isCreatingLoyaltyCard,
                        loyaltyCardStatus = loyaltyCardStatus,
                        optins = optins?.run {
                            listOf(OptinJson("email", email),
                                   OptinJson("mobile", sms),
                                   OptinJson("courrier", mail),
                                   OptinJson("partenaires", shareDetails),
                                   OptinJson("fixe", false))
                        },
                        corporation = corporation?.let { CorporationJson(companyName = it.companyName, siren = it.siren) }
                )
                emitter.onSuccess(json)
            } catch (e: Exception) {
                emitter.onError(e)
            }
        }
    }

    data class FieldValidationException(@SerializedName("err") val errors: List<FieldError>) : Exception()
    data class FieldError(val code: String, val message: String)
}