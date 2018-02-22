package com.intermarche.moninter.tools.analytics.atinternet

import com.intermarche.moninter.tools.analytics.TagContextParam


data class AtTag(val id: String,
                 val level2: Int,
                 val name: String,
                 val action: AtActionType,
                 val chapter1: String? = null,
                 val chapter2: String? = null,
                 val chapter3: String? = null,
                 val userId: String? = null,
                 val userCategId: Int? = -1,
                 val customVarApps: List<TagContextParam>? = listOf())

enum class AtActionType {
    ACTION_VIEW,
    NAVIGATION,
    TOUCH,
    EXIT
}
