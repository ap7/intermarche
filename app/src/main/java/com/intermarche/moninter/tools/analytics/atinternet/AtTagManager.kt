package com.intermarche.moninter.tools.analytics.atinternet

import com.intermarche.moninter.tools.analytics.TagContext


class AtTagManager(private val sender: AtTagSender, private val tagContext: TagContext) {

    private val defaultCustomVarApps
        get() = listOf(
                tagContext.isConnected.toString(),      // 1 : CONNECTED
                tagContext.pdvId ?: "",                 // 2 : PDV_ID
                tagContext.customerTypeCrm.toString(),  // 3 : CUSTOMER_TYPE_CRM
                tagContext.pdvZipCode ?: "",            // 4 : PDV_CP
                if (tagContext.hasLoyalty) "1" else "0" // 5 : HAS_LOYALTY
        )

    private fun screen(name: String,
                       level2: Int,
                       screenVars: List<String> = emptyList(),
                       appVars: List<String> = defaultCustomVarApps,
                       chapter1: String? = null,
                       chapter2: String? = null,
                       chapter3: String? = null) =
            sender.sendScreen(name, level2, screenVars, appVars, chapter1, chapter2, chapter3)

    /**
     * Ref#1
     */
    fun appLaunch() = screen("lancement", 1)


    /**
     * Ref#2
     */
    fun closeApp() = screen("fermeture", 1)

    /**
     * Ref#3
     */
    fun appGoesBackground() = screen("arriere_plan", 1)

    APP_GOES_FOREGROUND to
    AtEventTag(id = "Ref#4",
    level2 = 1,
    name = "premier_plan",
    action = ACTION_VIEW,
    customVarApps = defaultCustomVarApps),

    BOTTOM_BAR_STORE_NAVIGATION to
    AtEventTag(id = "Ref#7",
    level2 = 7,
    name = "bouton_magasin",
    action = NAVIGATION),

    BOTTOM_BAR_SHELVES_NAVIGATION to
    AtEventTag(id = "Ref#8",
    level2 = 7,
    name = "bouton_rayons",
    action = NAVIGATION),

    BOTTOM_BAR_FAVOURITES_NAVIGATION to
    AtEventTag(id = "Ref#9",
    level2 = 7,
    name = "bouton_mes_produits",
    action = NAVIGATION),

    BOTTOM_BAR_LOYALTY_NAVIGATION to
    AtEventTag(id = "Ref#10",
    level2 = 7,
    name = "bouton_fidelite",
    action = NAVIGATION),

    BOTTOM_BAR_ACCOUNT_NAVIGATION to
    AtEventTag(id = "Ref#11",
    level2 = 7,
    name = "bouton_compte",
    action = NAVIGATION),

    ACCOUNT_AUTHENTICATION_VIEW to
    AtEventTag(id = "Ref#13",
    level2 = 3,
    name = "accueil_mon_compte_non_connecte",
    action = ACTION_VIEW,
    chapter1 = "accueil_mon_compte",
    customVarApps = defaultCustomVarApps),

    ACCOUNT_AUTHENTICATION_CONNECT_TOUCH to
    AtEventTag(id = "Ref#14",
    level2 = 3,
    name = "me_connecter",
    action = TOUCH,
    chapter1 = "accueil_mon_compte"),

    AUTHENTICATION_VIEW to
    AtEventTag(id = "Ref#15",
    level2 = 3,
    name = "identification",
    action = ACTION_VIEW,
    customVarApps = defaultCustomVarApps),

    ACCOUNT_HOME_VIEW to
    AtEventTag(id = "Ref#16",
    level2 = 3,
    name = "accueil_mon_compte_connecte",
    action = ACTION_VIEW,
    chapter1 = "accueil_mon_compte",
    customVarApps = defaultCustomVarApps),

    ACCOUNT_LOG_OUT_TOUCH to
    AtEventTag(id = "Ref#17",
    level2 = 3,
    name = "me_deconnecter",
    action = TOUCH,
    chapter1 = "accueil_mon_compte"),

    ACCOUNT_INFO_VIEW to
    AtEventTag(id = "Ref#18",
    level2 = 3,
    name = "mes_infos",
    action = ACTION_VIEW,
    chapter1 = "infos",
    customVarApps = defaultCustomVarApps),

    ACCOUNT_PROFILE_VIEW to
    AtEventTag(id = "Ref#19",
    level2 = 3,
    name = "details_profil",
    action = ACTION_VIEW,
    chapter1 = "infos",
    chapter2 = "mon_profil",
    customVarApps = defaultCustomVarApps),

    ACCOUNT_ADDRESSES_VIEW to
    AtEventTag(id = "Ref#20",
    level2 = 3,
    name = "accueil_mes_adresses",
    action = ACTION_VIEW,
    chapter1 = "infos",
    chapter2 = "mes_adresses",
    customVarApps = defaultCustomVarApps),

    ACCOUNT_CREDENTIALS_VIEW to
    AtEventTag(id = "Ref#21",
    level2 = 3,
    name = "mes_identifiants",
    action = ACTION_VIEW,
    chapter1 = "infos",
    customVarApps = defaultCustomVarApps),

    ACCOUNT_ORDERS_VIEW to
    AtEventTag(id = "Ref#22",
    level2 = 3,
    name = "liste_des_commandes",
    action = ACTION_VIEW,
    chapter1 = "commandes",
    customVarApps = defaultCustomVarApps),

    ACCOUNT_ORDERS_EMPTY_VIEW to
    AtEventTag(id = "Ref#23",
    level2 = 3,

    name = "liste_des_commandes_vide",
    action = ACTION_VIEW,
    chapter1 = "commandes",
    customVarApps = defaultCustomVarApps),

    ACCOUNT_ORDER_DETAIL_VIEW to
    AtEventTag(id = "Ref#24",
    level2 = 3,

    name = "recapitulatif_commande",
    action = ACTION_VIEW,
    chapter1 = "commandes",
    customVarApps = defaultCustomVarApps),

    ACCOUNT_HELP_CONTACT_VIEW to
    AtEventTag(id = "Ref#27",
    level2 = 3,
    name = "accueil_aide_et_contact",
    action = ACTION_VIEW,
    chapter1 = "infos",
    chapter2 = "aide_et_contact",
    customVarApps = defaultCustomVarApps),

    ACCOUNT_SIGN_UP_CREDENTIALS_FIRST_VIEW to
    AtEventTag(id = "Ref#29",
    level2 = 5,
    name = "magasin_et_identifiant_bienvenue",
    action = ACTION_VIEW),

    // same as #33
    ACCOUNT_SIGN_UP_CREDENTIALS_EXISTING_VIEW to
    AtEventTag(id = "Ref#30",
    level2 = 5,
    name = "popin_adresse_deja_utilisee",
    action = ACTION_VIEW),

    ACCOUNT_SIGN_UP_CREDENTIALS_VALID_FIRST_VIEW to
    AtEventTag(id = "Ref#31",
    level2 = 5,
    name = "magasin_et_identifiant_bienvenue_ok_virtuelle",
    action = ACTION_VIEW),

    ACCOUNT_SIGN_UP_CREDENTIALS_VIEW to
    AtEventTag(id = "Ref#32",
    level2 = 5,
    name = "magasin_et_identifiant",
    action = ACTION_VIEW),

    ACCOUNT_SIGN_UP_CREDENTIALS_VALID_VIEW to
    AtEventTag(id = "Ref#34",
    level2 = 5,
    name = "magasin_et_identifiant_ok_virtuelle",
    action = ACTION_VIEW),

    PART_ACCOUNT_CREATION_VIEW to
    AtEventTag(id = "Ref#35",
    level2 = 5,
    name = "identite_de_particulier",
    action = ACTION_VIEW),

    ACCOUNT_SIGN_UP_PRO_STEP1_VIEW to
    AtEventTag(id = "Ref#36",
    level2 = 5,
    name = "identite_de_professionnel_1",
    action = ACTION_VIEW),

    ACCOUNT_SIGN_UP_PRO_STEP2_VIEW to
    AtEventTag(id = "Ref#37",
    level2 = 5,
    name = "identite_de_professionnel_2",
    action = ACTION_VIEW),

    STORE_DETAIL_VIEW to
    AtEventTag(id = "Ref#67",
    level2 = 11,
    name = "fiche_magasin",
    action = ACTION_VIEW,
    chapter1 = "fiche_magasin",
    customVarApps = defaultCustomVarApps,
    customVarScreens = listOf(SELECTED_STORE_ID, SELECTED_STORE_NAME, SELECTED_STORE_ZIP_CODE, SELECTED_STORE_PICKUP_MODES)),

    SIGNUP_SUCCESS_FROM_ACCOUNT_COMPLETION to AtEventTag(id = "Ref#133",
    level2 = 5,
    name = "confirmation_demande_creation_de_compte",
    action = ACTION_VIEW),

    CART_EMPTY_VIEW to
    AtEventTag(id = "Ref#108",
    level2 = 13,
    name = "panier_vide",
    action = ACTION_VIEW,
    customVarApps = defaultCustomVarApps),

    DRIVE_MINIMUM_ORDER_MESSAGE_VIEW to
    AtEventTag(id = "Ref#118",
    level2 = 6,
    name = "message_minimum_commande",
    action = ACTION_VIEW, chapter1 = "retrait_et_creneau",
    chapter2 = "drive",

    customVarApps = defaultCustomVarApps,
    customVarScreens = listOf(PICKUP_MODE_MINIMUM_MESSAGE)),

    DRIVE_24_MINIMUM_ORDER_MESSAGE_VIEW to
    AtEventTag(id = "Ref#118",
    level2 = 6,
    name = "message_minimum_commande",
    action = ACTION_VIEW, chapter1 = "retrait_et_creneau",
    chapter2 = "drive24",

    customVarApps = defaultCustomVarApps,
    customVarScreens = listOf(PICKUP_MODE_MINIMUM_MESSAGE)),

    SHIPPING_MINIMUM_ORDER_MESSAGE_VIEW to
    AtEventTag(id = "Ref#118",
    level2 = 6,
    name = "message_minimum_commande",
    action = ACTION_VIEW, chapter1 = "retrait_et_creneau",
    chapter2 = "livraison",

    customVarApps = defaultCustomVarApps,
    customVarScreens = listOf(PICKUP_MODE_MINIMUM_MESSAGE)),

    PICKUP_MINIMUM_ORDER_MESSAGE_VIEW to
    AtEventTag(id = "Ref#118",
    level2 = 6,
    name = "message_minimum_commande",
    action = ACTION_VIEW, chapter1 = "retrait_et_creneau",
    chapter2 = "drive_pieton",

    customVarApps = defaultCustomVarApps,
    customVarScreens = listOf(PICKUP_MODE_MINIMUM_MESSAGE)),

    SHIPPING_ADDRESS_SELECTION_VIEW to
    AtEventTag(id = "Ref#122",
    level2 = 6,
    name = "selection_adresse",
    action = ACTION_VIEW, chapter1 = "retrait_et_creneau",
    chapter2 = "livraison",

    customVarApps = defaultCustomVarApps),

    PAYMENT_VIEW to
    AtEventTag(id = "Ref#124",
    level2 = 6,
    name = "paiement",
    action = ACTION_VIEW,
    customVarApps = defaultCustomVarApps),

    ORDER_RECAP to
    AtEventTag(id = "Ref#125",
    level2 = 6,
    name = "recapitulatif",
    action = ACTION_VIEW,
    customVarApps = defaultCustomVarApps,
    customVarScreens = listOf(PDV_ID, PDV_NAME, PDV_CP, ITM_DELIVERY_DATE, ITM_DELIVERY_SLOT)),

    ORDER_RECAP_V2 to
    AtEventTag(id = "Ref#226",
    level2 = 6,
    chapter1 = "confirmation_achat",
    name = "confirmation_achat",
    action = ACTION_VIEW,
    customVarApps = listOf(CONNECTED, PDV_ID, CUSTOMER_TYPE_CRM, PDV_CP, HAS_LOYALTY),
    customVarScreens = listOf(PDV_ID, PDV_CP, ITM_DELIVERY_DATE, ITM_DELIVERY_SLOT, PICKUP_MODE, ITM_FOLLOWING_ORDER, ITM_SOLDE_FIDELITE_UTILISE, ITM_BON_ACHAT_UTILISE)),


    EDIT_BILLING_ADDRESS_VIEW to
    AtEventTag(id = "Ref#148",
    level2 = 6,
    name = "modification_adresse_facturation",
    action = ACTION_VIEW,
    customVarApps = defaultCustomVarApps),

    ENTER_CHECKOUT to
    AtEventTag(id = "Ref#214",
    level2 = 6,
    name = "debut_tunnel_achat",
    action = ACTION_VIEW,
    customVarApps = defaultCustomVarApps,
    customVarScreens = listOf(
    PDV_ID, PDV_CP, CART_AMOUNT, CART_TOTAL_QUANTITY_PRODUCTS, CART_DISTINCT_PRODUCTS_COUNT, ITM_PRODUCT_SUBSTITUTION
    ))

}
