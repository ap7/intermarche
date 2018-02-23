package com.intermarche.moninter.tools.analytics.atinternet

import com.intermarche.moninter.tools.analytics.TagContextParam.CONNECTED
import com.intermarche.moninter.tools.analytics.TagContextParam.CUSTOMER_TYPE_CRM
import com.intermarche.moninter.tools.analytics.TagContextParam.PDV_CP
import com.intermarche.moninter.tools.analytics.TagContextParam.PDV_ID
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.ACTION_VIEW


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

            AtTag(id = "Ref#13",
                  level2 = 3,
                  chapter1 = "accueil_mon_compte",
                  name = "accueil_mon_compte_non_connecte",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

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

            AtTag(id = "Ref#18",
                  level2 = 3,
                  chapter1 = "infos",
                  name = "mes_infos",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps),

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

            AtTag(id = "Ref#35",
                  level2 = 5,
                  name = "identite_de_particulier",
                  action = ACTION_VIEW),

            AtTag(id = "Ref#108",
                  level2 = 13,
                  name = "panier_vide",
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = defaultCustomVarApps)

    ).associateBy { it.id }
}
