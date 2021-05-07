package com.intermarche.moninter.data.network.auth

import android.net.Uri
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.auth.AuthRepository
import com.intermarche.moninter.domain.auth.AuthServiceConfiguration
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single
import net.openid.appauth.AuthState
import net.openid.appauth.AuthorizationServiceConfiguration



class AuthRepositoryImpl(
        private val itmConnectDiscoveryUrl: String,
        private val itmConnectDiscoveryLegacyUrl: String
): AuthRepository {
    override fun fetchServiceConfiguration(): Single<AuthServiceConfiguration> {
        return Single.create {  emitter ->
            AuthorizationServiceConfiguration.fetchFromUrl(Uri.parse(
                if (FeatureFlippingConfig.isNewItmConnectEnabled()) itmConnectDiscoveryUrl
                else itmConnectDiscoveryLegacyUrl)) { serviceConfiguration, authorizationException ->
            if (authorizationException == null && serviceConfiguration != null) {
                val data = AuthServiceConfiguration(
                        endSessionEndPoint = serviceConfiguration.discoveryDoc?.docJson
                                            ?.get("end_session_endpoint")?.toString(),
                        jsonValue = serviceConfiguration.toJsonString())

                emitter.onSuccess(data)
            } else {
                emitter.onError(Exception("failed to fetch auth configuration"))
            }
        }
    }
    }
}