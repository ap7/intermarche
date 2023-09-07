package com.intermarche.moninter.tools.environmentswitch

class UrlEnvConfig private constructor(
    val baseUrl: String,
    val appVersionApiBaseUrl: String,
    val itmConnectBaseUrl: String,
    val loyaltyAdvantagesUrl: String,
    val termsOfServiceUrl: String,
    val catalinaBaseUrl: String,
    val catalinaKey: String,
    val luckyCartBaseUrl: String = STUB_URL,
    val luckyCartGameUrl: String = STUB_URL,
    val luckyCartShopperEventsUrl: String = STUB_URL,
    val luckyCartShopperExperienceUrl: String = STUB_URL,
    val dmpBaseUrl: String = STUB_URL,
    val xanderApiBaseUrl: String,
    val remoteIncidentDataBaseUrl: String,
    val baseAuthorizationDomain: String = "intermarche.pt",
    val itmConnectWithSocialLoginBaseUrl: String,
    val courbeIsoCoordinatesUrl: String = STUB_URL,
    val retailMediaAdsServerUrl: String = STUB_URL,
) {

    companion object {
        val defautTermsOfServiceUrl = "https://www.loja-online.intermarche.pt/stores/tos"
        val defautLoyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/" +
            "la-carte/programme-fidelite.adaptative.html"
        val catalinaKey = "1320686422602744"
        val catalinaUrlDev = "https://itm-preprod.intermarche.uat.couponnetwork.fr"
        val QA = wsConfig(
            baseUrl = "https://qa-api.dev.intermarche.pt",
            appVersionApiBaseUrl = "https://qa-api.dev.intermarche.pt/mobileversions/develop/",
            itmConnectBaseUrl = "https://qa-itmconnect.intermarche.pt/auth/" +
                "realms/$REALM_ITM_CONNECT_POST_PROD",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://intermarche-pt-dev-default-rtdb.europe-west1.firebasedatabase.app",
        )

        val INTEG = wsConfig(
            baseUrl = "https://int-api.dev.intermarche.pt",
            appVersionApiBaseUrl = "https://int-api.dev.intermarche.pt/mobileversions/develop/",
            itmConnectBaseUrl = "https://int-itmconnect.intermarche.pt/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://intermarche-pt-dev-default-rtdb.europe-west1.firebasedatabase.app",
        )

        val PREPROD = wsConfig(
            baseUrl = "https://ppr-api.dev.intermarche.pt",
            appVersionApiBaseUrl = "https://ppr-api.dev.intermarche.pt/mobileversions/",
            itmConnectBaseUrl = "https://ppr-itmconnect.dev.intermarche.pt/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://intermarche-pt-recette-default-rtdb.europe-west1.firebasedatabase.app",
        )

        val HOMOLOGATION = wsConfig(
            baseUrl = "https://hml-api.dev.intermarche.pt",
            appVersionApiBaseUrl = "https://hml-api.dev.intermarche.pt/mobileversions/",
            itmConnectBaseUrl = "https://homologation-itmconnect.intermarche.pt/auth/" +
                "realms/$REALM_ITM_CONNECT_HOMOLOGATION",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://intermarche-pt-recette-default-rtdb.europe-west1.firebasedatabase.app",
        )

        // For partners whitelisted (hml-api.internal only accessible by vpn)
        val HOMOLOGATION_EXTERNAL = wsConfig(
            baseUrl = "https://hml-api.dev.intermarche.pt",
            appVersionApiBaseUrl = "https://hml-api.dev.intermarche.pt/mobileversions/",
            itmConnectBaseUrl = "https://homologation-itmconnect.intermarche.pt/auth/" +
                "realms/$REALM_ITM_CONNECT_HOMOLOGATION",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://intermarche-pt-recette-default-rtdb.europe-west1.firebasedatabase.app",
        )
        val POSTPROD = wsConfig(
            baseUrl = "https://postprod-api.dev.intermarche.pt",
            appVersionApiBaseUrl = "https://postprod-api.dev.intermarche.pt/mobileversions/",
            itmConnectBaseUrl = "https://postprod-itmconnect.intermarche.pt/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://intermarche-pt-prod-default-rtdb.europe-west1.firebasedatabase.app",
        )

        val PROD = wsConfig(
            baseUrl = "https://api.intermarche.pt",
            appVersionApiBaseUrl = "https://api.intermarche.pt/mobileversions/",
            itmConnectBaseUrl = "https://itmconnect.intermarche.pt/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            catalinaUrl = "https://www.bons.intermarche.com",
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://intermarche-pt-prod-default-rtdb.europe-west1.firebasedatabase.app",
        )

        private fun wsConfig(
            baseUrl: String,
            appVersionApiBaseUrl: String,
            itmConnectBaseUrl: String,
            catalinaUrl: String,
            catalinaKey: String,
            remoteIncidentDataBaseUrl: String,
        ) = UrlEnvConfig(
            baseUrl = baseUrl,
            appVersionApiBaseUrl = appVersionApiBaseUrl,
            itmConnectBaseUrl = itmConnectBaseUrl,
            loyaltyAdvantagesUrl = defautLoyaltyAdvantagesUrl,
            termsOfServiceUrl = defautTermsOfServiceUrl,
            catalinaBaseUrl = catalinaUrl,
            catalinaKey = catalinaKey,
            xanderApiBaseUrl = STUB_URL,
            remoteIncidentDataBaseUrl = remoteIncidentDataBaseUrl,
            itmConnectWithSocialLoginBaseUrl = itmConnectBaseUrl,
        )
    }
}

const val REALM_ITM_CONNECT_DEFAULT = "customers"
const val REALM_ITM_CONNECT_HOMOLOGATION = "red-mobile-homologation"
const val REALM_ITM_CONNECT_POST_PROD = "red-mobile-postprod"
const val STUB_URL = "https://api.intermarche.pt/404/"
