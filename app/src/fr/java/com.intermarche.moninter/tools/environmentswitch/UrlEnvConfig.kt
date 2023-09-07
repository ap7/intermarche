package com.intermarche.moninter.tools.environmentswitch

import com.intermarche.moninter.BuildConfig

class UrlEnvConfig private constructor(
    val baseUrl: String,
    val appVersionApiBaseUrl: String,
    val itmConnectBaseUrl: String,
    val itmConnectWithSocialLoginBaseUrl: String,
    val loyaltyAdvantagesUrl: String,
    val termsOfServiceUrl: String,
    val catalinaBaseUrl: String,
    val catalinaKey: String,
    val luckyCartBaseUrl: String = "https://promomatching.luckycart.com/" +
        "${BuildConfig.LUCKY_CART_SITE_KEY}/",
    val luckyCartGameUrl: String = "https://api.luckycart.com/${BuildConfig.LUCKY_CART_SITE_KEY}/",
    val luckyCartShopperEventsUrl: String = "https://shopper-events.luckycart.com",
    val luckyCartShopperExperienceUrl: String = "https://shopper-experience.luckycart.com",
    val dmpBaseUrl: String = "https://wamfactory.solution.weborama.fr",
    val xanderApiBaseUrl: String,
    val remoteIncidentDataBaseUrl: String,
    val baseAuthorizationDomain: String = "intermarche.com",
    val courbeIsoCoordinatesUrl: String,
    val retailMediaAdsServerUrl: String,
) {

    companion object {
        val defautTermsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/"
        val defautLoyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/" +
            "la-carte/programme-fidelite.adaptative.html"
        val catalinaKey = "1320686422602744"
        val catalinaUrlDev = "https://itm-preprod.intermarche.uat.couponnetwork.fr"
        val QA = wsConfig(
            baseUrl = "https://qa-api.intermarche.com",
            appVersionApiBaseUrl = "https://qa-api.intermarche.com/mobileversions/develop/",
            itmConnectBaseUrl = "https://qa-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_POST_PROD",
            itmConnectWithSocialLoginBaseUrl = "https://qa-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_WITH_SOCIAL_LOGIN_DEFAULT",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://qua-incidents-intermarche.europe-west1.firebasedatabase.app",
            courbeIsoCoordinatesUrl = "https://qa-www.dev.intermarche.com/deliveryMap",
            retailMediaAdsServerUrl = "https://b53-halogen-lacing-371509.ew.r.appspot.com",
        )

        val INTEG = wsConfig(
            baseUrl = "https://int-api.intermarche.com",
            appVersionApiBaseUrl = "https://int-api.intermarche.com/mobileversions/develop/",
            itmConnectBaseUrl = "https://int-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            itmConnectWithSocialLoginBaseUrl = "https://int-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_WITH_SOCIAL_LOGIN_DEFAULT",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://int-incidents-intermarche.europe-west1.firebasedatabase.app",
            courbeIsoCoordinatesUrl = "https://int-www.dev.intermarche.com/deliveryMap",
            retailMediaAdsServerUrl = "https://b53-halogen-lacing-371509.ew.r.appspot.com",
        )

        val PREPROD = wsConfig(
            baseUrl = "https://ppr-api.intermarche.com",
            appVersionApiBaseUrl = "https://ppr-api.intermarche.com/mobileversions/",
            itmConnectBaseUrl = "https://ppr-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            itmConnectWithSocialLoginBaseUrl = "https://ppr-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_WITH_SOCIAL_LOGIN_DEFAULT",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://ppr-incidents-intermarche.europe-west1.firebasedatabase.app",
            courbeIsoCoordinatesUrl = "https://ppr-www.dev.intermarche.com/deliveryMap",
            retailMediaAdsServerUrl = "https://b53-halogen-lacing-371509.ew.r.appspot.com",
        )

        val HOMOLOGATION = wsConfig(
            baseUrl = "https://hml-api.internal.intermarche.com",
            appVersionApiBaseUrl = "https://hml-api.internal.intermarche.com/mobileversions/",
            itmConnectBaseUrl = "https://homologation-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_HOMOLOGATION",
            itmConnectWithSocialLoginBaseUrl = "https://homologation-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_WITH_SOCIAL_LOGIN_DEFAULT",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://hml-incidents-intermarche.europe-west1.firebasedatabase.app",
            courbeIsoCoordinatesUrl = "https://hml-www.dev.intermarche.com/deliveryMap",
            retailMediaAdsServerUrl = "https://b53-halogen-lacing-371509.ew.r.appspot.com",
        )

        // For partners whitelisted (hml-api.internal only accessible by vpn)
        val HOMOLOGATION_EXTERNAL = wsConfig(
            baseUrl = "https://homologation-api.intermarche.com",
            appVersionApiBaseUrl = "https://homologation-api.intermarche.com/mobileversions/",
            itmConnectBaseUrl = "https://homologation-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_HOMOLOGATION",
            itmConnectWithSocialLoginBaseUrl = "https://homologation-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_WITH_SOCIAL_LOGIN_DEFAULT",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://hml-incidents-intermarche.europe-west1.firebasedatabase.app",
            courbeIsoCoordinatesUrl = "https://hml-www.dev.intermarche.com/deliveryMap",
            retailMediaAdsServerUrl = "https://b53-halogen-lacing-371509.ew.r.appspot.com",
        )
        val POSTPROD = wsConfig(
            baseUrl = "https://postprod-api.intermarche.com",
            appVersionApiBaseUrl = "https://postprod-api.intermarche.com/mobileversions/",
            itmConnectBaseUrl = "https://postprod-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            itmConnectWithSocialLoginBaseUrl = "https://postprod-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_WITH_SOCIAL_LOGIN_DEFAULT",
            catalinaUrl = catalinaUrlDev,
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://prd-incidents.europe-west1.firebasedatabase.app",
            courbeIsoCoordinatesUrl = "https://postprod-www.dev.intermarche.com/deliveryMap",
            retailMediaAdsServerUrl = "https://b53-rcap-376511.ew.r.appspot.com",
        )

        val PROD = wsConfig(
            baseUrl = "https://api.intermarche.com",
            appVersionApiBaseUrl = "https://api.intermarche.com/mobileversions/",
            itmConnectBaseUrl = "https://itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            itmConnectWithSocialLoginBaseUrl = "https://itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_WITH_SOCIAL_LOGIN_DEFAULT",
            catalinaUrl = "https://www.bons.intermarche.com",
            catalinaKey = catalinaKey,
            remoteIncidentDataBaseUrl = "https://prd-incidents-intermarche.europe-west1.firebasedatabase.app",
            courbeIsoCoordinatesUrl = "https://www.intermarche.com/deliveryMap",
            retailMediaAdsServerUrl = "https://b53-rcap-376511.ew.r.appspot.com",
        )

        private fun wsConfig(
            baseUrl: String,
            appVersionApiBaseUrl: String,
            itmConnectBaseUrl: String,
            itmConnectWithSocialLoginBaseUrl: String,
            catalinaUrl: String,
            catalinaKey: String,
            remoteIncidentDataBaseUrl: String,
            courbeIsoCoordinatesUrl: String,
            retailMediaAdsServerUrl: String,
        ) = UrlEnvConfig(
            baseUrl = baseUrl,
            appVersionApiBaseUrl = appVersionApiBaseUrl,
            itmConnectBaseUrl = itmConnectBaseUrl,
            itmConnectWithSocialLoginBaseUrl = itmConnectWithSocialLoginBaseUrl,
            loyaltyAdvantagesUrl = defautLoyaltyAdvantagesUrl,
            termsOfServiceUrl = defautTermsOfServiceUrl,
            catalinaBaseUrl = catalinaUrl,
            catalinaKey = catalinaKey,
            xanderApiBaseUrl = "https://mediation.adnxs.com/",
            remoteIncidentDataBaseUrl = remoteIncidentDataBaseUrl,
            courbeIsoCoordinatesUrl = courbeIsoCoordinatesUrl,
            retailMediaAdsServerUrl = retailMediaAdsServerUrl,
        )
    }
}

const val REALM_ITM_CONNECT_WITH_SOCIAL_LOGIN_DEFAULT = "customers"
const val REALM_ITM_CONNECT_DEFAULT = "red-mobile"
const val REALM_ITM_CONNECT_HOMOLOGATION = "red-mobile-homologation"
const val REALM_ITM_CONNECT_POST_PROD = "red-mobile-postprod"
