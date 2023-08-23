package com.intermarche.moninter.ui.product.details.stateproduct

import com.intermarche.moninter.R
import com.intermarche.moninter.system.AndroidResources

const val STATE_NEW = R.string.market_place_state_new_product_state
const val STATE_RECONDITIONED_AS_NEW = R.string.marketplace_state_refurbished_like_new_title
const val STATE_RECONDITIONED_VERY_GOOD_CONDITION = R.string.marketplace_state_refurbished_very_good_title
const val STATE_RECONDITIONED_GOOD_CONDITION = R.string.marketplace_state_refurbished_good_title
const val STATE_RECONDITIONED_CORRECT_CONDITION = R.string.marketplace_state_reconditioned_correct_condition
const val STATE_USED_AS_NEW_CONDITION = R.string.marketplace_state_used_as_new_condition
const val STATE_USED_VERY_GOOD_CONDITION = R.string.marketplace_state_used_very_good_condition
const val STATE_USED_GOOD_CONDITION = R.string.marketplace_state_refurbished_fair_title

val stateExplanationMap: Map<Int, Int> = mapOf(
    STATE_NEW to R.string.marketplace_state_new_description,
    STATE_RECONDITIONED_AS_NEW to R.string.marketplace_state_refurbished_like_new_description,
    STATE_RECONDITIONED_VERY_GOOD_CONDITION to R.string.marketplace_state_refurbished_good_description,
    STATE_RECONDITIONED_GOOD_CONDITION to R.string.marketplace_state_refurbished_fair_description,
    STATE_RECONDITIONED_CORRECT_CONDITION to R.string.marketplace_state_refurbished_fair_description,
    STATE_USED_AS_NEW_CONDITION to R.string.marketplace_state_used_as_new_explanation,
    STATE_USED_VERY_GOOD_CONDITION to R.string.marketplace_state_used_very_good_explanation,
    STATE_USED_GOOD_CONDITION to R.string.marketplace_state_used_good_explanation,
)

/**
 * Map state product to uidata
 *
 * If the state does not match any key, return null directly.
 * If the state matches a key, but the value is null, return null directly.
 * @param androidResources
 * @param state
 * @return
 */
fun mapStateProductUIData(androidResources: AndroidResources, state: String): StateProductUIData? {
    val stateKeys = stateExplanationMap.keys.find {
        androidResources.getString(it).equals(state, ignoreCase = true)
    }
    return stateKeys?.let {
        val explanationText = androidResources.getString(stateExplanationMap[stateKeys] ?: return null)
        StateProductUIData(state, explanationText)
    }
}

data class StateProductUIData(
    val state: String,
    val stateExplanation: String,
)
