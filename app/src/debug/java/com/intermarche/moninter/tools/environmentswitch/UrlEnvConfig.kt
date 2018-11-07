package com.intermarche.moninter.tools.environmentswitch

class UrlEnvConfig private constructor(
        val signInApiBaseUrl: String,
        val accountApiBaseUrl: String,
        val geolocationApiBaseUrl: String,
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
        val termsOfServiceUrl: String,
        val couponApiBaseUrl: String,
        val catalinaBaseUrl: String,
        val catalinaKey: String
) {


    companion object {
        val QA = wsConfig(baseUrl = "https://qa-api-red.mousquetaires.com",
                          appVersionApiBaseUrl = "https://qa-api-red.mousquetaires.com/mobileversions/develop/",
                          appProspectusApiBaseUrl = "https://intermarche.webalogues.fr/",
                          itmConnectDiscoveryUrl = "https://uat-itmconnect.mousquetaires.com/auth/realms/red-mobile/.well-known/openid-configuration",
                          loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/la-carte/programme-fidelite.adaptative.html",
                          termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
                          loyaltyBasePath = "/cartefidelite/ReferentielMetaService/card/env/8/v1/",
                          catalinaUrl = "https://itm-preprod.intermarche.uat.couponnetwork.fr",
                          catalinaKey = "1320686422602744"
        )

        val INTEG = wsConfig(baseUrl = "https://int-api-red.mousquetaires.com",
                             appVersionApiBaseUrl = "https://qa-api-red.mousquetaires.com/mobileversions/develop/",
                             appProspectusApiBaseUrl = "https://intermarche.webalogues.fr/",
                             itmConnectDiscoveryUrl = "https://int2-itmconnect.mousquetaires.com/auth/realms/red-mobile/.well-known/openid-configuration",
                             loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/la-carte/programme-fidelite.adaptative.html",
                             termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
                             loyaltyBasePath = "/cartefidelite/ReferentielMetaService/card/env/7/v1/",
                             catalinaUrl = "https://itm-preprod.intermarche.uat.couponnetwork.fr",
                             catalinaKey = "1320686422602744")

        val PREPROD = wsConfig(baseUrl = "https://pp-api-red.mousquetaires.com",
                               appVersionApiBaseUrl = "https://pp-api-red.mousquetaires.com/mobileversions/",
                               appProspectusApiBaseUrl = "https://intermarche.webalogues.fr/",
                               itmConnectDiscoveryUrl = "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile/.well-known/openid-configuration",
                               loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/la-carte/programme-fidelite.adaptative.html",
                               termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
                               loyaltyBasePath = "/cartefidelite/ReferentielMetaService/card/v1/",
                               catalinaUrl = "https://itm-preprod.intermarche.uat.couponnetwork.fr",
                               catalinaKey = "1320686422602744")

        val POSTPROD = wsConfig(baseUrl = "https://pp-gcp-api-red.mousquetaires.com",
                                appVersionApiBaseUrl = "https://pp-api-red.mousquetaires.com/mobileversions/",
                                appProspectusApiBaseUrl = "https://intermarche.webalogues.fr/",
                                itmConnectDiscoveryUrl = "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile-postprod/.well-known/openid-configuration",
                                loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/la-carte/programme-fidelite.adaptative.html",
                                termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
                                loyaltyBasePath = "/cartefidelite/ReferentielMetaService/card/v1/",
                                catalinaUrl = "https://itm-preprod.intermarche.uat.couponnetwork.fr",
                                catalinaKey = "1320686422602744")

        val PROD = wsConfig(baseUrl = "https://api-red.mousquetaires.com",
                            appVersionApiBaseUrl = "https://api-red.mousquetaires.com/mobileversions/",
                            appProspectusApiBaseUrl = "https://intermarche.webalogues.fr/",
                            itmConnectDiscoveryUrl = "https://itmconnect.mousquetaires.com/auth/realms/red-mobile/.well-known/openid-configuration",
                            loyaltyAdvantagesUrl = "https://www.intermarche.com/contents/la-carte/programme-fidelite.adaptative.html",
                            termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
                            loyaltyBasePath = "/cartefidelite/ReferentielMetaService/card/v1/",
                            catalinaUrl = "https://www.bons.intermarche.com",
                            catalinaKey = "1320686422602744")

        val GCPPREPROD = wsConfig(baseUrl = "https://pp-gcp-api-red.mousquetaires.com",
                                  appVersionApiBaseUrl = "https://pp-api-red.mousquetaires.com/mobileversions/",
                                  appProspectusApiBaseUrl = "https://intermarche.webalogues.fr/",
                                  itmConnectDiscoveryUrl = "https://ppr-itmconnect.mousquetaires.com/auth/realms/red-mobile/.well-known/openid-configuration",
                                  loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/la-carte/programme-fidelite.adaptative.html",
                                  termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
                                  loyaltyBasePath = "/cartefidelite/ReferentielMetaService/card/v1/",
                                  catalinaUrl = "https://itm-preprod.intermarche.uat.couponnetwork.fr",
                                  catalinaKey = "1320686422602744")

        private fun wsConfig(baseUrl: String,
                             appVersionApiBaseUrl: String,
                             appProspectusApiBaseUrl: String,
                             itmConnectDiscoveryUrl: String,
                             loyaltyBasePath: String,
                             loyaltyAdvantagesUrl: String,
                             termsOfServiceUrl: String,
                             catalinaUrl: String,
                             catalinaKey: String) = UrlEnvConfig(signInApiBaseUrl = baseUrl,
                                                                 accountApiBaseUrl = baseUrl,
                                                                 geolocationApiBaseUrl = baseUrl,
                                                                 loyaltyApiBaseUrl = baseUrl + loyaltyBasePath,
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
                                                                 termsOfServiceUrl = termsOfServiceUrl,
                                                                 couponApiBaseUrl = baseUrl,
                                                                 catalinaBaseUrl = catalinaUrl,
                                                                 catalinaKey = catalinaKey)
    }
}
