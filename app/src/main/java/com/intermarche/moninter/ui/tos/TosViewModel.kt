package com.intermarche.moninter.ui.tos

import androidx.lifecycle.ViewModel
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceApi
import com.intermarche.moninter.data.network.termsofservice.TermsOfServiceResponseJson
import com.intermarche.moninter.tools.environmentswitch.UrlEnvConfig
import io.reactivex.Single

class TosViewModelFactory(
    private val termsOfServiceApi: TermsOfServiceApi,
    private val urlEnvConfig: UrlEnvConfig,
) {
    fun supply(): TosViewModel = TosViewModel(termsOfServiceApi, urlEnvConfig)
}

open class TosViewModel(
    private val termsOfServiceApi: TermsOfServiceApi,
    val urlEnvConfig: UrlEnvConfig,
) : ViewModel() {

    fun observeTermsOfService(): Single<String> {
        return termsOfServiceApi.getTermsOfService(urlEnvConfig.termsOfServiceUrl).map {
            onTermsOfServiceGot(it)
            return@map it.termsOfService.termsOfServiceRaw
        }
    }

    open fun onTermsOfServiceGot(termsOfServiceResponseJson: TermsOfServiceResponseJson) {
    }
}
