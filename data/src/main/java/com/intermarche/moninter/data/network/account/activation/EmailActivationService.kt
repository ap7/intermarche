package com.intermarche.moninter.data.network.account.activation

import com.intermarche.moninter.domain.account.EmailActivationRepository
import com.intermarche.moninter.domain.account.EmailActivationService
import io.reactivex.Completable

class NetworkEmailActivationService(
    private val emailActivationRepository: EmailActivationRepository,
) :
    EmailActivationService {
    companion object {
        const val ERROR_CODE_ALREADY_ACTIVATED = "erreur.compte.deja.active"
    }

    override suspend fun activateEmail(token: String): Result<Unit> =
        emailActivationRepository.emailActivation(token)

    override fun requestNewActivationToken(email: String): Completable {
        return emailActivationRepository.requestNewActivationToken(email)
    }

    override suspend fun requestNewActivationLink(email: String): Result<Unit> {
        return emailActivationRepository.requestNewActivationLink(email)
    }
}

class EmailAlreadyActivatedException : Throwable()

data class ErrorBody(val code: String?, val message: String?)
