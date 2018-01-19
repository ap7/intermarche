package com.intermarche.moninter.ui.shared.views.product.filter

import android.content.Context
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.TextAppearanceSpan
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query


fun Collection<Query.Filter>.toUiModel(context:Context, mode: Mode): List<UiFilterGroup> {
    val filterMap = groupBy { it.type }
    val filterTypeOrder = arrayOf(Query.Filter.Type.BRAND, Query.Filter.Type.CATEGORY, Query.Filter.Type.CRITERIA, Query.Filter.Type.PROMO)
    return filterTypeOrder.fold(mutableListOf<UiFilterGroup>(), { acc, type ->
        acc.apply {
            filterMap[type]?.let { filters ->
                add(UiFilterGroup(type.toName(mode), filters.map { it.toUiModel(context) }))
            }
        }
    }).toList()
}

enum class Mode {
    SEARCH, CATEGORY
}

private fun Query.Filter.toUiModel(context: Context) = UiFilter(
        filter = this,
        name = name,
        label = SpannableStringBuilder()
                .append(name)
                .append(' ')
                .append(SpannableString("($productCount)").apply {
                    setSpan(TextAppearanceSpan(context, R.style.AppTheme_TextAppearance_Legend), 0, length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
                })
)

private fun Query.Filter.Type.toName(mode: Mode): Int = when (this) {
    Query.Filter.Type.BRAND -> R.string.search_filter_group_brands
    Query.Filter.Type.PROMO -> R.string.search_filter_group_promos
    Query.Filter.Type.CATEGORY -> if (mode == Mode.SEARCH) R.string.search_filter_group_universes else R.string.search_filter_group_subfamilies
    Query.Filter.Type.CRITERIA -> R.string.search_filter_group_criterias
}
