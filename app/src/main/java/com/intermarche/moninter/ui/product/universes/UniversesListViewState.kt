package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.ui.product.universes.view.UniverseItemViewHolder

sealed class UniversesListViewState(
    open val isLoading: Boolean,
) {
    object NoEcommerce : UniversesListViewState(false)
    object Init :
        UniversesListViewState(true)

    data class SplitListState(
        override val isLoading: Boolean,
        val map: Map<UniversesItemType, List<UniverseItemViewHolder>>,
    ) :
        UniversesListViewState(isLoading)

    data class ListState(override val isLoading: Boolean, val list: List<UniverseItemViewHolder>) :
        UniversesListViewState(isLoading)

    data class EmptyState(override val isLoading: Boolean) : UniversesListViewState(
        isLoading,
    )
}
