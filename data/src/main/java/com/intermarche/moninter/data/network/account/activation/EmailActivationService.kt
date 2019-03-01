package com.intermarche.moninter.data.network.account.activation

import com.google.gson.Gson
import com.intermarche.moninter.data.network.BadRequestException
import com.intermarche.moninter.domain.account.EmailActivationRepository
import io.reactivex.Completable

class NetworkEmailActivationService(private val emailActivationRepository: EmailActivationRepository) : EmailActivationService {
    companion object {
        const val ERROR_CODE_ALREADY_ACTIVATED = "erreur.compte.deja.active"
    }


    override fun activateEmail(token: String): Completable = emailActivationRepository.emailActivation(token)
            .onErrorResumeNext {
                if (it.checkIfMailIsAlreadyActivated()) {
                    Completable.error(EmailAlreadyActivatedException())
                } else {
                    Completable.error(it)
                }
            }


}

private fun Throwable.checkIfMailIsAlreadyActivated(): Boolean {
    if (this is BadRequestException) {
        this.errorBody?.let { error ->
            Gson().fromJson<ErrorBody>(error, ErrorBody::class.java)?.code?.let {
                return it == NetworkEmailActivationService.ERROR_CODE_ALREADY_ACTIVATED
            } ?: return false
        } ?: return false
    } else {
        return false
    }
}

interface EmailActivationService {
    fun activateEmail(token: String): Completable
}

class EmailAlreadyActivatedException : Throwable()

data class ErrorBody(val code: String?, val message: String?)

