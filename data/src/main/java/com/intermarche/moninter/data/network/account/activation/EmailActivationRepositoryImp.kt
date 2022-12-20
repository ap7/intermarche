package com.intermarche.moninter.data.network.account.activation

import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.account.resetPassword.EmailRequestJson
import com.intermarche.moninter.data.network.executeNoBodyApiResponse
import com.intermarche.moninter.domain.account.EmailActivationRepository
import io.reactivex.Completable

class EmailActivationRepositoryImp(val accountApi: AccountApi) : EmailActivationRepository {
    override fun emailActivation(token: String) = accountApi.activationEmail(token)

    override fun requestNewActivationToken(email: String): Completable =
        accountApi.requestNewActivationEmailToken(EmailRequestJson(email))

    override suspend fun requestNewActivationLink(email: String): Result<Unit> =
        executeNoBodyApiResponse {
            accountApi.requestAccountActivationEmail(EmailRequestJson(email))
        }
}
