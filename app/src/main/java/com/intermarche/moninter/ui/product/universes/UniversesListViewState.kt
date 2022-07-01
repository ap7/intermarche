package com.intermarche.moninter.ui.product.universes

import com.intermarche.moninter.ui.product.universes.view.UniverseItemViewHolder

sealed class UniversesListViewState(
    val isLoading: Boolean,
    val universesItemMap: Map<UniversesItemType, List<UniverseItemViewHolder>>?
) {
    object NoEcommerce : UniversesListViewState(false, null)
    data class Loading(val map: Map<UniversesItemType, List<UniverseItemViewHolder>>?) :
        UniversesListViewState(true, map)

    data class ListState(val map: Map<UniversesItemType, List<UniverseItemViewHolder>>?) :
        UniversesListViewState(false, map)
}
