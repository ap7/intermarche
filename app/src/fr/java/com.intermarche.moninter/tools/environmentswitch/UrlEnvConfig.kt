package com.intermarche.moninter.tools.environmentswitch

import com.intermarche.moninter.BuildConfig

class UrlEnvConfig private constructor(
    val accountApiBaseUrl: String,
    val geolocationApiBaseUrl: String,
    val loyaltyApiBaseUrl: String,
    val loyaltyApiBaseUrlLegacy: String,
    val storeApiBaseUrl: String,
    val productApiBaseUrl: String,
    val productCategoryApiBaseUrl: String,
    val checkoutApiBaseUrl: String,
    val checkoutTunnelApiBaseUrl: String,
    val shoppingCartApiBaseUrl: String,
    val cartApiBaseUrl: String,
    val ordersPlacedApiBaseUrl: String,
    val animationsApiBaseUrl: String,
    val appVersionApiBaseUrl: String,
    val appProspectusApiBaseUrl: String,
    val itmConnectBaseUrl: String,
    val loyaltyAdvantagesUrl: String,
    val termsOfServiceUrl: String,
    val couponApiBaseUrl: String,
    val catalinaBaseUrl: String,
    val catalinaKey: String,
    val mkpStep1Cart: String,
    val mkpOrders: String,
    val favouriteListsUrl: String,
    val dataLayerUrl: String,
    val luckyCartBaseUrl: String,
    val luckyCartGameUrl: String,
    val luckyCartShopperEventsUrl: String = "https://shopper-events.luckycart.com",
    val luckyCartShopperExperienceUrl: String = "https://shopper-experience.luckycart.com",
    val paymentBaseUrl: String,
    val smartConsoPrefrencesUrl: String,
    val bilanConsoBaseUrl: String,
    val appVersionBaseUrl: String,
    val gasStationBaseUrl: String,
    val dmpBaseUrl: String = "https://wamfactory.solution.weborama.fr",
    val prospectusWsApi: String,
    val xanderApiBaseUrl: String,
    val mkpSellerBaseUrl: String,
    val mkpSellerRatingBaseUrl: String,
    val remoteIncidentDataBaseUrl: String
) {

    companion object {
        val QA = wsConfig(
            baseUrl = "https://qa-api.intermarche.com",
            appVersionApiBaseUrl = "https://qa-api.intermarche.com/mobileversions/develop/",
            appProspectusApiBaseUrl = "https://api-out-prod-intermarche.e-catalogues.pro/",
            itmConnectBaseUrl = "https://qa-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_POST_PROD",
            loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/" +
                "la-carte/programme-fidelite.adaptative.html",
            termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
            loyaltyBasePath = "/cartefidelite/v1/",
            loyaltyBasePathLegacy = "/cartefidelite/ReferentielMetaService/card/v1/",
            catalinaUrl = "https://itm-preprod.intermarche.uat.couponnetwork.fr",
            catalinaKey = "1320686422602744",
            mkpStep1Cart = "https://uat-mkt.mousquetaires.com/op/order/delivery?connect=true",
            mkpOrders = "https://uat-mkt.mousquetaires.com/op/orders?connect=true",
            favouriteListsUrl = "/consommateur/v1/consommateurs/",
            luckyCartUrl = "https://promomatching.luckycart.com/" +
                "${BuildConfig.LUCKY_CART_SITE_KEY}/",
            luckyCartGameUrl = "https://api.luckycart.com/${BuildConfig.LUCKY_CART_SITE_KEY}/",
            paymentEnv = "/payment/v1/payments/",
            remoteIncidentDataBaseUrl = "https://qua-incidents-intermarche.europe-west1.firebasedatabase.app"
        )

        val INTEG = wsConfig(
            baseUrl = "https://int-api.intermarche.com",
            appVersionApiBaseUrl = "https://int-api.intermarche.com/mobileversions/develop/",
            appProspectusApiBaseUrl = "https://api-out-prod-intermarche.e-catalogues.pro/",
            itmConnectBaseUrl = "https://int-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/" +
                "la-carte/programme-fidelite.adaptative.html",
            termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
            loyaltyBasePath = "/cartefidelite/v1/",
            loyaltyBasePathLegacy = "/cartefidelite/ReferentielMetaService/card/env/7/v1/",
            catalinaUrl = "https://itm-preprod.intermarche.uat.couponnetwork.fr",
            catalinaKey = "1320686422602744",
            mkpStep1Cart = "https://int-mkt.mousquetaires.com/op/order/delivery?connect=true",
            mkpOrders = "https://int-mkt.mousquetaires.com/op/order/delivery?connect=true",
            favouriteListsUrl = "/consommateur/v1/consommateurs/",
            luckyCartUrl = "https://promomatching.luckycart.com/" +
                "${BuildConfig.LUCKY_CART_SITE_KEY}/",
            luckyCartGameUrl = "https://api.luckycart.com/${BuildConfig.LUCKY_CART_SITE_KEY}/",
            paymentEnv = "/payment/v1/payments/",
            remoteIncidentDataBaseUrl = "https://int-incidents-intermarche.europe-west1.firebasedatabase.app/"
        )

        val PREPROD = wsConfig(
            baseUrl = "https://ppr-api.intermarche.com",
            appVersionApiBaseUrl = "https://ppr-api.intermarche.com/mobileversions/",
            appProspectusApiBaseUrl = "https://api-out-preprod-intermarche.e-catalogues.pro/",
            itmConnectBaseUrl = "https://ppr-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/" +
                "la-carte/programme-fidelite.adaptative.html",
            termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
            loyaltyBasePath = "/cartefidelite/v1/",
            loyaltyBasePathLegacy = "/cartefidelite/ReferentielMetaService/card/v1/",
            catalinaUrl = "https://itm-preprod.intermarche.uat.couponnetwork.fr",
            catalinaKey = "1320686422602744",
            mkpStep1Cart = "https://ppr-www.intermarche-shopping.fr/op/order/delivery?connect=true",
            mkpOrders = "https://ppr-www.intermarche-shopping.fr/op/orders?connect=true",
            favouriteListsUrl = "/consommateur/v1/consommateurs/",
            luckyCartUrl = "https://promomatching.luckycart.com/" +
                "${BuildConfig.LUCKY_CART_SITE_KEY}/",
            luckyCartGameUrl = "https://api.luckycart.com/${BuildConfig.LUCKY_CART_SITE_KEY}/",
            paymentEnv = "/payment/v1/payments/",
            remoteIncidentDataBaseUrl = "https://ppr-incidents-intermarche.europe-west1.firebasedatabase.app"
        )

        val HOMOLOGATION = wsConfig(
            baseUrl = "https://hml-api.internal.intermarche.com",
            appVersionApiBaseUrl = "https://hml-api.internal.intermarche.com/mobileversions/",
            appProspectusApiBaseUrl = "https://api-out-prod-intermarche.e-catalogues.pro/",
            itmConnectBaseUrl = "https://homologation-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_HOMOLOGATION",
            loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/" +
                "la-carte/programme-fidelite.adaptative.html",
            termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
            loyaltyBasePath = "/cartefidelite/v1/",
            loyaltyBasePathLegacy = "/cartefidelite/ReferentielMetaService/card/v1/",
            catalinaUrl = "https://itm-preprod.intermarche.uat.couponnetwork.fr",
            catalinaKey = "1320686422602744",
            mkpStep1Cart = "https://ppr-www.intermarche-shopping.fr/op/order/delivery?connect=true",
            mkpOrders = "https://ppr-www.intermarche-shopping.fr/op/orders?connect=true",
            favouriteListsUrl = "/consommateur/v1/consommateurs/",
            luckyCartUrl = "https://promomatching.luckycart.com/" +
                "${BuildConfig.LUCKY_CART_SITE_KEY}/",
            luckyCartGameUrl = "https://api.luckycart.com/${BuildConfig.LUCKY_CART_SITE_KEY}/",
            paymentEnv = "/payment/v1/payments/",
            remoteIncidentDataBaseUrl = "https://hml-incidents-intermarche.europe-west1.firebasedatabase.app"
        )

        // For partners whitelisted (hml-api.internal only accessible by vpn)
        val HOMOLOGATION_EXTERNAL = wsConfig(
            baseUrl = "https://homologation-api.intermarche.com",
            appVersionApiBaseUrl = "https://homologation-api.intermarche.com/mobileversions/",
            appProspectusApiBaseUrl = "https://api-out-prod-intermarche.e-catalogues.pro/",
            itmConnectBaseUrl = "https://homologation-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_HOMOLOGATION",
            loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/" +
                "la-carte/programme-fidelite.adaptative.html",
            termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
            loyaltyBasePath = "/cartefidelite/v1/",
            loyaltyBasePathLegacy = "/cartefidelite/ReferentielMetaService/card/v1/",
            catalinaUrl = "https://itm-preprod.intermarche.uat.couponnetwork.fr",
            catalinaKey = "1320686422602744",
            mkpStep1Cart = "https://ppr-www.intermarche-shopping.fr/op/order/delivery?connect=true",
            mkpOrders = "https://ppr-www.intermarche-shopping.fr/op/orders?connect=true",
            favouriteListsUrl = "/consommateur/v1/consommateurs/",
            luckyCartUrl = "https://promomatching.luckycart.com/" +
                "${BuildConfig.LUCKY_CART_SITE_KEY}/",
            luckyCartGameUrl = "https://api.luckycart.com/${BuildConfig.LUCKY_CART_SITE_KEY}/",
            paymentEnv = "/payment/v1/payments/",
            remoteIncidentDataBaseUrl = "https://hml-incidents-intermarche.europe-west1.firebasedatabase.app"
        )
        val POSTPROD = wsConfig(
            baseUrl = "https://postprod-api.intermarche.com",
            appVersionApiBaseUrl = "https://postprod-api.intermarche.com/mobileversions/",
            appProspectusApiBaseUrl = "https://api-out-prod-intermarche.e-catalogues.pro/",
            itmConnectBaseUrl = "https://postprod-itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            loyaltyAdvantagesUrl = "https://pp-www.intermarche.com/contents/" +
                "la-carte/programme-fidelite.adaptative.html",
            termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
            loyaltyBasePath = "/cartefidelite/v1/",
            loyaltyBasePathLegacy = "/cartefidelite/ReferentielMetaService/card/v1/",
            catalinaUrl = "https://itm-preprod.intermarche.uat.couponnetwork.fr",
            catalinaKey = "1320686422602744",
            mkpStep1Cart = "https://ppr-www.intermarche-shopping.fr/op/order/delivery?connect=true",
            mkpOrders = "https://ppr-www.intermarche-shopping.fr/op/orders?connect=true",
            favouriteListsUrl = "/consommateur/v1/consommateurs/",
            luckyCartUrl = "https://promomatching.luckycart.com/" +
                "${BuildConfig.LUCKY_CART_SITE_KEY}/",
            luckyCartGameUrl = "https://api.luckycart.com/${BuildConfig.LUCKY_CART_SITE_KEY}/",
            paymentEnv = "/payment/v1/payments/",
            remoteIncidentDataBaseUrl = "https://prd-incidents.europe-west1.firebasedatabase.app"
        )

        val PROD = wsConfig(
            baseUrl = "https://api.intermarche.com",
            appVersionApiBaseUrl = "https://api.intermarche.com/mobileversions/",
            appProspectusApiBaseUrl = "https://api-out-prod-intermarche.e-catalogues.pro/",
            itmConnectBaseUrl = "https://itmconnect.intermarche.com/auth/" +
                "realms/$REALM_ITM_CONNECT_DEFAULT",
            loyaltyAdvantagesUrl = "https://www.intermarche.com/contents/" +
                "la-carte/programme-fidelite.adaptative.html",
            termsOfServiceUrl = "https://www.intermarche.com/home.getCguData.do/",
            loyaltyBasePath = "/cartefidelite/v1/",
            loyaltyBasePathLegacy = "/cartefidelite/ReferentielMetaService/card/v1/",
            catalinaUrl = "https://www.bons.intermarche.com",
            catalinaKey = "1320686422602744",
            mkpStep1Cart = "https://www.intermarche-shopping.fr/op/order/delivery?connect=true",
            mkpOrders = "https://www.intermarche-shopping.fr/op/orders?connect=true",
            favouriteListsUrl = "/consommateur/v1/consommateurs/",
            luckyCartUrl = "https://promomatching.luckycart.com/" +
                "${BuildConfig.LUCKY_CART_SITE_KEY}/",
            luckyCartGameUrl = "https://api.luckycart.com/${BuildConfig.LUCKY_CART_SITE_KEY}/",
            paymentEnv = "/payment/v1/payments/",
            remoteIncidentDataBaseUrl = "https://prd-incidents-intermarche.europe-west1.firebasedatabase.app"
        )

        private fun wsConfig(
            baseUrl: String,
            appVersionApiBaseUrl: String,
            appProspectusApiBaseUrl: String,
            itmConnectBaseUrl: String,
            loyaltyBasePathLegacy: String,
            loyaltyBasePath: String,
            loyaltyAdvantagesUrl: String,
            termsOfServiceUrl: String,
            catalinaUrl: String,
            catalinaKey: String,
            mkpStep1Cart: String,
            mkpOrders: String,
            favouriteListsUrl: String,
            luckyCartUrl: String,
            luckyCartGameUrl: String,
            paymentEnv: String,
            gasStationPath: String = "/gasstation/",
            remoteIncidentDataBaseUrl: String
        ) = UrlEnvConfig(
            accountApiBaseUrl = baseUrl,
            geolocationApiBaseUrl = baseUrl,
            loyaltyApiBaseUrl = baseUrl + loyaltyBasePath,
            loyaltyApiBaseUrlLegacy = baseUrl + loyaltyBasePathLegacy,
            storeApiBaseUrl = baseUrl,
            productApiBaseUrl = baseUrl,
            productCategoryApiBaseUrl = baseUrl,
            checkoutApiBaseUrl = baseUrl,
            checkoutTunnelApiBaseUrl = baseUrl,
            shoppingCartApiBaseUrl = baseUrl,
            cartApiBaseUrl = baseUrl,
            ordersPlacedApiBaseUrl = baseUrl,
            animationsApiBaseUrl = baseUrl,
            appVersionApiBaseUrl = appVersionApiBaseUrl,
            appProspectusApiBaseUrl = appProspectusApiBaseUrl,
            itmConnectBaseUrl = itmConnectBaseUrl,
            loyaltyAdvantagesUrl = loyaltyAdvantagesUrl,
            termsOfServiceUrl = termsOfServiceUrl,
            couponApiBaseUrl = baseUrl,
            catalinaBaseUrl = catalinaUrl,
            catalinaKey = catalinaKey,
            mkpStep1Cart = mkpStep1Cart,
            mkpOrders = mkpOrders,
            favouriteListsUrl = baseUrl + favouriteListsUrl,
            dataLayerUrl = baseUrl,
            luckyCartBaseUrl = luckyCartUrl,
            luckyCartGameUrl = luckyCartGameUrl,
            paymentBaseUrl = baseUrl + paymentEnv,
            smartConsoPrefrencesUrl = "$baseUrl/consommateur/v1/customers/",
            bilanConsoBaseUrl = "$baseUrl/consommateur/v1/",
            appVersionBaseUrl = baseUrl,
            gasStationBaseUrl = baseUrl + gasStationPath,
            prospectusWsApi = baseUrl,
            xanderApiBaseUrl = "https://mediation.adnxs.com/",
            mkpSellerBaseUrl = baseUrl,
            mkpSellerRatingBaseUrl = baseUrl,
            remoteIncidentDataBaseUrl = remoteIncidentDataBaseUrl
        )
    }
}

const val REALM_ITM_CONNECT_DEFAULT = "red-mobile"
const val REALM_ITM_CONNECT_HOMOLOGATION = "red-mobile-homologation"
const val REALM_ITM_CONNECT_POST_PROD = "red-mobile-postprod"
