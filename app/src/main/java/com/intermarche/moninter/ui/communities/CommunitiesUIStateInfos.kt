package com.intermarche.moninter.ui.communities

import com.intermarche.moninter.R

@Suppress("LongParameterList")
enum class CommunitiesUIStateInfos(
    val iconID: Int,
    val titleID: Int,
    val descID: Int,
    val conditionsID: List<Int>,
    val explanationID: Int?,
) {

    BABY(
        R.drawable.ic_community_baby,
        R.string.communities_baby_title,
        R.string.communities_baby_desc,
        arrayListOf(
            R.string.communities_baby_conditions_1,
        ),
        R.string.communities_baby_explanation,
    ),
    FAMILY(
        R.drawable.ic_community_family,
        R.string.communities_family_title,
        R.string.communities_family_desc,
        arrayListOf(
            R.string.communities_family_conditions_1,
            R.string.communities_family_conditions_2,
            R.string.communities_family_conditions_3,
        ),
        R.string.communities_family_explanation,
    ),
    BUDGET(
        R.drawable.ic_community_budget,
        R.string.communities_budget_title,
        R.string.communities_budget_desc,
        arrayListOf(
            R.string.communities_budget_title_check_condition_1,
            R.string.communities_budget_title_check_condition_2,
            R.string.communities_budget_title_check_condition_3,
        ),
        null,
    ),
}
