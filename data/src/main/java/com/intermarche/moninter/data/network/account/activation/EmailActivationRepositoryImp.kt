package com.intermarche.moninter.data.network.account.activation

import com.google.gson.Gson
import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.account.resetPassword.EmailRequestJson
import com.intermarche.moninter.data.network.executeNoBodyApiResponse
import com.intermarche.moninter.domain.BadRequestException
import com.intermarche.moninter.domain.account.EmailActivationRepository
import io.reactivex.Completable

class EmailActivationRepositoryImp(val accountApi: AccountApi) : EmailActivationRepository {
    override suspend fun emailActivation(token: String) =
        executeNoBodyApiResponse {
            accountApi.activationEmail(EmailActivationRequestJson(token))
        }.recoverCatching {
            throw if (it.checkIfMailIsAlreadyActivated()) {
                EmailAlreadyActivatedException()
            } else {
                it
            }
        }

    private fun Throwable.checkIfMailIsAlreadyActivated(): Boolean {
        return if (this is BadRequestException) {
            this.errorBody?.let { error ->
                Gson().fromJson(error, ErrorBody::class.java)?.code?.let {
                    it == NetworkEmailActivationService.ERROR_CODE_ALREADY_ACTIVATED
                } ?: false
            } ?: false
        } else {
            false
        }
    }

    override fun requestNewActivationToken(email: String): Completable =
        accountApi.requestNewActivationEmailToken(EmailRequestJson(email))

    override suspend fun requestNewActivationLink(email: String): Result<Unit> =
        executeNoBodyApiResponse {
            accountApi.requestAccountActivationEmail(EmailRequestJson(email))
        }
}
