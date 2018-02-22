package com.intermarche.moninter.tools.analytics.atinternet

import com.intermarche.moninter.tools.analytics.TagContextParam.CONNECTED
import com.intermarche.moninter.tools.analytics.TagContextParam.CUSTOMER_TYPE_CRM
import com.intermarche.moninter.tools.analytics.TagContextParam.PDV_CP
import com.intermarche.moninter.tools.analytics.TagContextParam.PDV_ID
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.ACTION_VIEW


class AtTagFactory {

    val tagsMap: Map<String, AtTag> = arrayOf(
            AtTag(id = "Ref#1",
                  name = "lancement",
                  level2 = 1,
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = listOf(CONNECTED, PDV_ID, CUSTOMER_TYPE_CRM, PDV_CP)),

            AtTag(id = "Ref#2",
                  name = "fermeture",
                  level2 = 1,
                  action = ACTION_VIEW,
                  userId = "USER_ID",
                  userCategId = -1,
                  customVarApps = listOf(CONNECTED, PDV_ID, CUSTOMER_TYPE_CRM, PDV_CP))

    ).associateBy { it.id }
}
