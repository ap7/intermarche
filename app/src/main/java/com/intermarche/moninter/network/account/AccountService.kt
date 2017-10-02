package com.intermarche.moninter.network.account

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.account.Account
import com.intermarche.moninter.network.BadRequestException
import com.intermarche.moninter.network.UnexpectedException
import com.intermarche.moninter.network.account.AccountJson.CorporationJson
import com.intermarche.moninter.network.account.AccountJson.OptinJson
import io.reactivex.Completable
import io.reactivex.Single
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

interface AccountService {
    fun validateFields(account: Account): Completable
    fun createAccount(account: Account): Completable
}

class NetworkAccountService(private val accountApi: AccountApi,
                            private val gson: Gson) : AccountService {

    private val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    override fun createAccount(account: Account): Completable {
        return account.toJson().flatMapCompletable { accountApi.createAccount(it).onErrorResumeNext(this::handleError) }
    }

    override fun validateFields(account: Account): Completable {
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

    private fun Account.toJson(): Single<AccountJson> {
        return Single.create<AccountJson> { emitter ->
            try {
                val json = AccountJson(
                        storeId = storeId,
                        cellPhone = cellPhone,
                        phone = phone,
                        gender = gender?.value,
                        lastName = lastName,
                        firstName = firstName,
                        birthDate = birthdate,
                        email = email,
                        password = password,
                        address = address,
                        building = building,
                        sublocality = sublocality,
                        postCode = postCode,
                        locality = locality,
                        country = country?.code,
                        addressValidationDate = dateFormatter.format(Date()),
                        addressValidationStatus = 1,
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