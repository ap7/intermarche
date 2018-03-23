package com.intermarche.moninter.tools.analytics.atinternet

import com.intermarche.moninter.tools.analytics.TagParam.CONNECTED
import com.intermarche.moninter.tools.analytics.TagParam.CUSTOMER_TYPE_CRM
import com.intermarche.moninter.tools.analytics.TagParam.PDV_CP
import com.intermarche.moninter.tools.analytics.TagParam.PDV_ID
import com.intermarche.moninter.tools.analytics.TagParam.SELECTED_STORE_ID
import com.intermarche.moninter.tools.analytics.TagParam.SELECTED_STORE_NAME
import com.intermarche.moninter.tools.analytics.TagParam.SELECTED_STORE_PICKUP_MODES
import com.intermarche.moninter.tools.analytics.TagParam.SELECTED_STORE_ZIP_CODE
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.ACTION_VIEW
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.NAVIGATION
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.TOUCH


class AtTagFactory {

    private val defaultCustomVarApps = listOf(CONNECTED, PDV_ID, CUSTOMER_TYPE_CRM, PDV_CP)

    val tagsMap: Map<String, AtTag> = arrayOf(
            AtTag(id = "Ref#1",
                  level2 = 1,
                  name = "lancement",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#2",
                  level2 = 1,
                  name = "fermeture",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#3",
                  level2 = 1,
                  name = "arriere_plan",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#4",
                  level2 = 1,
                  name = "premier_plan",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#7",
                  level2 = 7,
                  name = "bouton_magasin",
                  action = NAVIGATION),

            AtTag(id = "Ref#8",
                  level2 = 7,
                  name = "bouton_rayons",
                  action = NAVIGATION),

            AtTag(id = "Ref#9",
                  level2 = 7,
                  name = "bouton_mes_produits",
                  action = NAVIGATION),

            AtTag(id = "Ref#10",
                  level2 = 7,
                  name = "bouton_fidelite",
                  action = NAVIGATION),

            AtTag(id = "Ref#11",
                  level2 = 7,
                  name = "bouton_compte",
                  action = NAVIGATION),

            AtTag(id = "Ref#13",
                  level2 = 3,
                  chapter1 = "accueil_mon_compte",
                  name = "accueil_mon_compte_non_connecte",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#14",
                  level2 = 3,
                  chapter1 = "accueil_mon_compte",
                  name = "me_connecter",
                  action = TOUCH),

            AtTag(id = "Ref#15",
                  level2 = 3,
                  name = "identification",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#16",
                  level2 = 3,
                  chapter1 = "accueil_mon_compte",
                  name = "accueil_mon_compte_connecte",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#17",
                  level2 = 3,
                  chapter1 = "accueil_mon_compte",
                  name = "me_deconnecter",
                  action = TOUCH),

            AtTag(id = "Ref#18",
                  level2 = 3,
                  chapter1 = "infos",
                  name = "mes_infos",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#19",
                  level2 = 3,
                  chapter1 = "infos",
                  chapter2 = "mon_profil",
                  name = "details_profil",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#20",
                  level2 = 3,
                  chapter1 = "infos",
                  chapter2 = "mes_adresses",
                  name = "accueil_mes_adresses",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#21",
                  level2 = 3,
                  chapter1 = "infos",
                  name = "mes_identifiants",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#22",
                  level2 = 3,
                  chapter1 = "commandes",
                  name = "liste_des_commandes",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#23",
                  level2 = 3,
                  chapter1 = "commandes",
                  name = "liste_des_commandes_vide",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#24",
                  level2 = 3,
                  chapter1 = "commandes",
                  name = "recapitulatif_commande",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#27",
                  level2 = 3,
                  chapter1 = "infos",
                  chapter2 = "aide_et_contact",
                  name = "accueil_aide_et_contact",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

            AtTag(id = "Ref#29",
                  level2 = 5,
                  name = "magasin_et_identifiant_bienvenue",
                  action = ACTION_VIEW),

            AtTag(id = "Ref#30",
                  level2 = 5,
                  name = "popin_adresse_deja_utilisee",
                  action = ACTION_VIEW),

            AtTag(id = "Ref#31",
                  level2 = 5,
                  name = "magasin_et_identifiant_bienvenue_ok_virtuelle",
                  action = ACTION_VIEW),

            AtTag(id = "Ref#32",
                  level2 = 5,
                  name = "magasin_et_identifiant",
                  action = ACTION_VIEW),

            AtTag(id = "Ref#34",
                  level2 = 5,
                  name = "magasin_et_identifiant_ok_virtuelle",
                  action = ACTION_VIEW),

            AtTag(id = "Ref#35",
                  level2 = 5,
                  name = "identite_de_particulier",
                  action = ACTION_VIEW),

            AtTag(id = "Ref#36",
                  level2 = 5,
                  name = "identite_de_professionnel_1",
                  action = ACTION_VIEW),

            AtTag(id = "Ref#37",
                  level2 = 5,
                  name = "identite_de_professionnel_2",
                  action = ACTION_VIEW),

            AtTag(id = "Ref#67",
                  level2 = 11,
                  chapter1 = "fiche_magasin",
                  name = "fiche_magasin",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps,
                  customVarScreens = listOf(SELECTED_STORE_ID, SELECTED_STORE_NAME, SELECTED_STORE_ZIP_CODE, SELECTED_STORE_PICKUP_MODES)),

            AtTag(id = "Ref#108",
                  level2 = 13,
                  name = "panier_vide",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps)

    ).associateBy { it.id }
}
