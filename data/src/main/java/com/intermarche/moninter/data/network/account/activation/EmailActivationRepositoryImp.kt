package com.intermarche.moninter.data.network.account.activation

import com.intermarche.moninter.domain.account.EmailActivationRepository

class EmailActivationRepositoryImp(val emailActivationApi: EmailActivationApi) : EmailActivationRepository {
    override fun emailActivation(token: String) = emailActivationApi.activationEmail(token)
}