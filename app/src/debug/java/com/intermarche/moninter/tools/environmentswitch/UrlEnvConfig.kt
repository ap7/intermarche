package com.intermarche.moninter.tools.environmentswitch

class UrlEnvConfig private constructor(
        val signInApiBaseUrl: String,
        val accountApiBaseUrl: String,
        val loyaltyApiBaseUrl: String,
        val storeApiBaseUrl: String,
        val productApiBaseUrl: String,
        val productCategoryApiBaseUrl: String,
        val checkoutApiBaseUrl: String,
        val shoppingCartApiBaseUrl: String,
        val ordersPlacedApiBaseUrl: String,
        val appVersionApiBaseUrl: String,
        val appProspectusApiBaseUrl: String,
        val itmConnectDiscoveryUrl: String,
        val loyaltyAdvantagesUrl: String,
        val termsOfServiceUrl: String) {


    companion object {
        val DEV = wsConfig(baseUrl = "http://qa-api-red.mousquetaires.com",
                           appVersionApiBaseUrl = "http://api-mobile-versions.int.red.mousquetaires.com/",
                           appProspectusApiBaseUrl = "https://intermarche.webalogues.fr/",
                           itmConnectDiscoveryUrl = "https://uat-itmconnect.mousquetaires.com/auth/realms/red-mobile/.well-known/openid-configuration",
                           loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/la-carte/programme-fidelite.adaptative.html",
                           termsOfServiceUrl = "http://www.coolhunting.com/tech/leblox-3d-app/")

        val INTEG = wsConfig(baseUrl = "http://api-int-red.mousquetaires.com",
                             appVersionApiBaseUrl = "http://api-mobile-versions.int.red.mousquetaires.com/",
                             appProspectusApiBaseUrl = "https://intermarche.webalogues.fr/",
                             itmConnectDiscoveryUrl = "https://int2-itmconnect.mousquetaires.com/auth/realms/red-mobile/.well-known/openid-configuration",
                             loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/la-carte/programme-fidelite.adaptative.html",
                             termsOfServiceUrl = "http://www.coolhunting.com/tech/leblox-3d-app/")

        val PREPROD = DEV

        val PROD = DEV


        private fun wsConfig(baseUrl: String,
                             appVersionApiBaseUrl: String,
                             appProspectusApiBaseUrl: String,
                             itmConnectDiscoveryUrl: String,
                             loyaltyAdvantagesUrl: String,
                             termsOfServiceUrl: String) = UrlEnvConfig(signInApiBaseUrl = baseUrl,
                                                                       accountApiBaseUrl = baseUrl,
                                                                       loyaltyApiBaseUrl = baseUrl,
                                                                       storeApiBaseUrl = baseUrl,
                                                                       productApiBaseUrl = baseUrl,
                                                                       productCategoryApiBaseUrl = baseUrl,
                                                                       checkoutApiBaseUrl = baseUrl,
                                                                       shoppingCartApiBaseUrl = baseUrl,
                                                                       ordersPlacedApiBaseUrl = baseUrl,
                                                                       appVersionApiBaseUrl = appVersionApiBaseUrl,
                                                                       appProspectusApiBaseUrl = appProspectusApiBaseUrl,
                                                                       itmConnectDiscoveryUrl = itmConnectDiscoveryUrl,
                                                                       loyaltyAdvantagesUrl = loyaltyAdvantagesUrl,
                                                                       termsOfServiceUrl = termsOfServiceUrl)
    }
}
