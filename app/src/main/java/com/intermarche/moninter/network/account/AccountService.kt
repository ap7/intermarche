package com.intermarche.moninter.network.account

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.network.BadRequestException
import com.intermarche.moninter.network.UnexpectedException
import io.reactivex.Completable

interface AccountService {
    fun validateFields(account: Account): Completable
}

class NetworkAccountService(private val accountApi: AccountApi,
                            private val gson: Gson) : AccountService {

    override fun validateFields(account: Account): Completable {
        return accountApi.validateFields(account.toMap())
                .onErrorResumeNext { t ->
                    when (t) {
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
    }

    data class FieldValidationException(@SerializedName("err") val errors: List<FieldError>) : Exception()
    data class FieldError(val code: String,
                          val message: String)
}

class Account {

    private val map = hashMapOf<String, Any?>()


    var email: String?
        get() = map["email"] as? String
        set(value) {
            map["email"] = value
        }

    var password: String?
        get() = map["mdp"] as? String
        set(value) {
            map["mdp"] = value
        }

    var gender: Gender?
        get() = Gender.values().find { it.value == map["civilite"] }
        set(value) {
            map["civilite"] = value?.value
        }

    fun toMap(): Map<String, Any?> = map

    enum class Gender(val value: Int) {
        MALE(1), FEMALE(2)
    }
}