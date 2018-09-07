package com.intermarche.moninter.tools.analytics.atinternet

import com.intermarche.moninter.tools.analytics.TagParam.CONNECTED
import com.intermarche.moninter.tools.analytics.TagParam.CUSTOMER_TYPE_CRM
import com.intermarche.moninter.tools.analytics.TagParam.HAS_LOYALTY
import com.intermarche.moninter.tools.analytics.TagParam.ITM_BON_ACHAT_UTILISE
import com.intermarche.moninter.tools.analytics.TagParam.ITM_DELIVERY_DATE
import com.intermarche.moninter.tools.analytics.TagParam.ITM_DELIVERY_SLOT
import com.intermarche.moninter.tools.analytics.TagParam.ITM_FOLLOWING_ORDER
import com.intermarche.moninter.tools.analytics.TagParam.ITM_SOLDE_FIDELITE_UTILISE
import com.intermarche.moninter.tools.analytics.TagParam.PDV_CP
import com.intermarche.moninter.tools.analytics.TagParam.PDV_ID
import com.intermarche.moninter.tools.analytics.TagParam.PDV_NAME
import com.intermarche.moninter.tools.analytics.TagParam.PICKUP_MODE
import com.intermarche.moninter.tools.analytics.TagParam.PICKUP_MODE_MINIMUM_MESSAGE
import com.intermarche.moninter.tools.analytics.TagParam.SELECTED_STORE_ID
import com.intermarche.moninter.tools.analytics.TagParam.SELECTED_STORE_NAME
import com.intermarche.moninter.tools.analytics.TagParam.SELECTED_STORE_PICKUP_MODES
import com.intermarche.moninter.tools.analytics.TagParam.SELECTED_STORE_ZIP_CODE
import com.intermarche.moninter.tools.analytics.TagReference
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_ADDRESSES_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_AUTHENTICATION_CONNECT_TOUCH
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_AUTHENTICATION_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_CREDENTIALS_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_HELP_CONTACT_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_HOME_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_INFO_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_LOG_OUT_TOUCH
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_ORDERS_EMPTY_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_ORDERS_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_ORDER_DETAIL_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_PROFILE_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_EXISTING_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_FIRST_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_VALID_FIRST_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_VALID_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_SIGN_UP_CREDENTIALS_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_SIGN_UP_PRO_STEP1_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ACCOUNT_SIGN_UP_PRO_STEP2_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.APP_GOES_BACKGROUND
import com.intermarche.moninter.tools.analytics.TagReference.APP_GOES_FOREGROUND
import com.intermarche.moninter.tools.analytics.TagReference.APP_LAUNCH
import com.intermarche.moninter.tools.analytics.TagReference.AUTHENTICATION_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.BOTTOM_BAR_ACCOUNT_NAVIGATION
import com.intermarche.moninter.tools.analytics.TagReference.BOTTOM_BAR_FAVOURITES_NAVIGATION
import com.intermarche.moninter.tools.analytics.TagReference.BOTTOM_BAR_LOYALTY_NAVIGATION
import com.intermarche.moninter.tools.analytics.TagReference.BOTTOM_BAR_SHELVES_NAVIGATION
import com.intermarche.moninter.tools.analytics.TagReference.BOTTOM_BAR_STORE_NAVIGATION
import com.intermarche.moninter.tools.analytics.TagReference.CART_EMPTY_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.CLOSE_APP
import com.intermarche.moninter.tools.analytics.TagReference.DRIVE_24_MINIMUM_ORDER_MESSAGE_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.DRIVE_MINIMUM_ORDER_MESSAGE_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.EDIT_BILLING_ADDRESS_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.ORDER_RECAP
import com.intermarche.moninter.tools.analytics.TagReference.ORDER_RECAP_V2
import com.intermarche.moninter.tools.analytics.TagReference.PICKUP_MINIMUM_ORDER_MESSAGE_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.PART_ACCOUNT_CREATION_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.PAYMENT_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.SHIPPING_ADDRESS_SELECTION_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.SHIPPING_MINIMUM_ORDER_MESSAGE_VIEW
import com.intermarche.moninter.tools.analytics.TagReference.STORE_DETAIL_VIEW
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.ACTION_VIEW
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.NAVIGATION
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.TOUCH
import com.intermarche.moninter.tools.analytics.atinternet.AtTag.AtEventTag


class AtTagFactory {

    private val defaultCustomVarApps = listOf(CONNECTED, PDV_ID, CUSTOMER_TYPE_CRM, PDV_CP)

    val tagsMap: Map<TagReference, AtTag> = mapOf(
            APP_LAUNCH to
                    AtEventTag(id = "Ref#1",
                               level2 = 1,
                               name = "lancement",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            CLOSE_APP to
                    AtEventTag(id = "Ref#2",
                               level2 = 1,
                               name = "fermeture",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            APP_GOES_BACKGROUND to
                    AtEventTag(id = "Ref#3",
                               level2 = 1,
                               name = "arriere_plan",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            APP_GOES_FOREGROUND to
                    AtEventTag(id = "Ref#4",
                               level2 = 1,
                               name = "premier_plan",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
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
                               chapter1 = "accueil_mon_compte",
                               name = "accueil_mon_compte_non_connecte",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            ACCOUNT_AUTHENTICATION_CONNECT_TOUCH to
                    AtEventTag(id = "Ref#14",
                               level2 = 3,
                               chapter1 = "accueil_mon_compte",
                               name = "me_connecter",
                               action = TOUCH),

            AUTHENTICATION_VIEW to
                    AtEventTag(id = "Ref#15",
                               level2 = 3,
                               name = "identification",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            ACCOUNT_HOME_VIEW to
                    AtEventTag(id = "Ref#16",
                               level2 = 3,
                               chapter1 = "accueil_mon_compte",
                               name = "accueil_mon_compte_connecte",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            ACCOUNT_LOG_OUT_TOUCH to
                    AtEventTag(id = "Ref#17",
                               level2 = 3,
                               chapter1 = "accueil_mon_compte",
                               name = "me_deconnecter",
                               action = TOUCH),

            ACCOUNT_INFO_VIEW to
                    AtEventTag(id = "Ref#18",
                               level2 = 3,
                               chapter1 = "infos",
                               name = "mes_infos",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            ACCOUNT_PROFILE_VIEW to
                    AtEventTag(id = "Ref#19",
                               level2 = 3,
                               chapter1 = "infos",
                               chapter2 = "mon_profil",
                               name = "details_profil",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            ACCOUNT_ADDRESSES_VIEW to
                    AtEventTag(id = "Ref#20",
                               level2 = 3,
                               chapter1 = "infos",
                               chapter2 = "mes_adresses",
                               name = "accueil_mes_adresses",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            ACCOUNT_CREDENTIALS_VIEW to
                    AtEventTag(id = "Ref#21",
                               level2 = 3,
                               chapter1 = "infos",
                               name = "mes_identifiants",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            ACCOUNT_ORDERS_VIEW to
                    AtEventTag(id = "Ref#22",
                               level2 = 3,
                               chapter1 = "commandes",
                               name = "liste_des_commandes",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            ACCOUNT_ORDERS_EMPTY_VIEW to
                    AtEventTag(id = "Ref#23",
                               level2 = 3,
                               chapter1 = "commandes",
                               name = "liste_des_commandes_vide",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            ACCOUNT_ORDER_DETAIL_VIEW to
                    AtEventTag(id = "Ref#24",
                               level2 = 3,
                               chapter1 = "commandes",
                               name = "recapitulatif_commande",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            ACCOUNT_HELP_CONTACT_VIEW to
                    AtEventTag(id = "Ref#27",
                               level2 = 3,
                               chapter1 = "infos",
                               chapter2 = "aide_et_contact",
                               name = "accueil_aide_et_contact",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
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
                               chapter1 = "fiche_magasin",
                               name = "fiche_magasin",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps,
                               customVarScreens = listOf(SELECTED_STORE_ID, SELECTED_STORE_NAME, SELECTED_STORE_ZIP_CODE, SELECTED_STORE_PICKUP_MODES)),

            CART_EMPTY_VIEW to
                    AtEventTag(id = "Ref#108",
                               level2 = 13,
                               name = "panier_vide",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            DRIVE_MINIMUM_ORDER_MESSAGE_VIEW to
                    AtEventTag(id = "Ref#118",
                               level2 = 6,
                               name = "message_minimum_commande",
                               chapter1 = "retrait_et_creneau",
                               chapter2 = "drive",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps,
                               customVarScreens = listOf(PICKUP_MODE_MINIMUM_MESSAGE)),

            DRIVE_24_MINIMUM_ORDER_MESSAGE_VIEW to
                    AtEventTag(id = "Ref#118",
                               level2 = 6,
                               name = "message_minimum_commande",
                               chapter1 = "retrait_et_creneau",
                               chapter2 = "drive24",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps,
                               customVarScreens = listOf(PICKUP_MODE_MINIMUM_MESSAGE)),

            SHIPPING_MINIMUM_ORDER_MESSAGE_VIEW to
                    AtEventTag(id = "Ref#118",
                               level2 = 6,
                               name = "message_minimum_commande",
                               chapter1 = "retrait_et_creneau",
                               chapter2 = "livraison",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps,
                               customVarScreens = listOf(PICKUP_MODE_MINIMUM_MESSAGE)),

            PICKUP_MINIMUM_ORDER_MESSAGE_VIEW to
                    AtEventTag(id = "Ref#118",
                               level2 = 6,
                               name = "message_minimum_commande",
                               chapter1 = "retrait_et_creneau",
                               chapter2 = "drive_pieton",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps,
                               customVarScreens = listOf(PICKUP_MODE_MINIMUM_MESSAGE)),

            SHIPPING_ADDRESS_SELECTION_VIEW to
                    AtEventTag(id = "Ref#122",
                               level2 = 6,
                               name = "selection_adresse",
                               chapter1 = "retrait_et_creneau",
                               chapter2 = "livraison",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            PAYMENT_VIEW to
                    AtEventTag(id = "Ref#124",
                               level2 = 6,
                               name = "paiement",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps),

            ORDER_RECAP to
                    AtEventTag(id = "Ref#125",
                               level2 = 6,
                               name = "recapitulatif",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps,
                               customVarScreens = listOf(PDV_ID, PDV_NAME, PDV_CP, HAS_LOYALTY, ITM_DELIVERY_DATE, ITM_DELIVERY_SLOT)),

            ORDER_RECAP_V2 to
                    AtEventTag(id = "Ref#226",
                               level2 = 6,
                               chapter1 = "confirmation_achat",
                               name = "confirmation_achat",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = listOf(CONNECTED, PDV_ID, CUSTOMER_TYPE_CRM, PDV_CP, HAS_LOYALTY),
                               customVarScreens = listOf(PDV_ID, PDV_CP, ITM_DELIVERY_DATE, ITM_DELIVERY_SLOT, PICKUP_MODE, ITM_FOLLOWING_ORDER, ITM_SOLDE_FIDELITE_UTILISE, ITM_BON_ACHAT_UTILISE)),


            EDIT_BILLING_ADDRESS_VIEW to
                    AtEventTag(id = "Ref#148",
                               level2 = 6,
                               name = "modification_adresse_facturation",
                               action = ACTION_VIEW,
                               userId = "USER_ID",
                               userCategId = -1,
                               customVarApps = defaultCustomVarApps)
    )
}
