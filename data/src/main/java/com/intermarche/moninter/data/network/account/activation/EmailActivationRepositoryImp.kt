package com.intermarche.moninter.data.network.account.activation

import com.intermarche.moninter.data.network.account.AccountApi
import com.intermarche.moninter.data.network.account.restPasword.EmailRequestJson
import com.intermarche.moninter.domain.account.EmailActivationRepository
import io.reactivex.Completable

class EmailActivationRepositoryImp(val accountApi: AccountApi) : EmailActivationRepository {
    override fun emailActivation(token: String) = accountApi.activationEmail(token)
    override fun requestNewActivationToken(email: String): Completable =
        accountApi.requestNewActivationEmailToken(EmailRequestJson(email))
}
