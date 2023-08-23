package com.intermarche.moninter.ui.shared.views.product.filter

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.search.FilterType
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ui.designsystem.foundations.MonInterTheme

object QueryStubs {

    val filter by lazy {
        Query.Filter(
            id = "100",
            type = FilterType.UNIVERSE,
            name = "nom100",
            productCount = 100,
            state = Query.FilterState.ENABLED,
        )
    }

    val filter11 by lazy {
        Query.Filter("11", FilterType.CATEGORY, "nom11", 110, Query.FilterState.ENABLED)
    }
    val filter21 by lazy { Query.Filter("21", FilterType.PROMO, "nom21", 210) }
    val filter31 by lazy { Query.Filter("31", FilterType.CRITERIA, "nom31", 310) }
    val filter41 by lazy { Query.Filter("41", FilterType.BRAND, "nom41", 410) }
    val filter12 by lazy {
        Query.Filter(
            "12",
            FilterType.CRITERIA,
            "nom12",
            120,
            Query.FilterState.SELECTED,
        )
    }
    val filter22 by lazy { Query.Filter("22", FilterType.BRAND, "nom22", 220) }
    val filter32 by lazy {
        Query.Filter(
            "32",
            FilterType.CATEGORY,
            "nom32",
            320,
            Query.FilterState.DISABLED,
        )
    }
    val filter42 by lazy { Query.Filter("42", FilterType.PROMO, "nom42", 420) }

    val all by lazy {
        listOf(
            filter11,
            filter21,
            filter31,
            filter41,
            filter12,
            filter22,
            filter32,
            filter42,
        )
    }
}

object FixturesFiltersModel {

    val sortGroup by lazy {
        ChipsGroupModel(
            label = "Trier par",
            type = null,
            expanded = false,
            filters = listOf(
                SortChipsModel(
                    sort = Sort.DEFAULT,
                    label = "Pertinence",
                    state = Query.FilterState.SELECTED,
                ),
                SortChipsModel(
                    sort = Sort.PRICE_ASCENDING,
                    label = "Prix croissant",
                    state = Query.FilterState.ENABLED,
                ),
                SortChipsModel(
                    sort = Sort.PRICE_DESCENDING,
                    label = "Prix décroissant",
                    state = Query.FilterState.ENABLED,
                ),
                SortChipsModel(
                    sort = Sort.PRICE_PER_KILO_ASCENDING,
                    label = "Prix KG/L croissant",
                    state = Query.FilterState.ENABLED,
                ),
                SortChipsModel(
                    sort = Sort.PRICE_PER_KILO_DESCENDING,
                    label = "Prix KG/L décroissant",
                    state = Query.FilterState.ENABLED,
                ),
            ),
        )
    }

    val filterChips11 by lazy {
        FilterChipsModel(
            filter = QueryStubs.filter11,
            label = "Pertinence",
            state = Query.FilterState.ENABLED,
        )
    }

    val filterChips12 by lazy {
        FilterChipsModel(
            filter = QueryStubs.filter12,
            label = "nom12 (120)",
            state = Query.FilterState.SELECTED,
        )
    }

    val filterChips32 by lazy {
        FilterChipsModel(
            filter = QueryStubs.filter32,
            label = "nom32",
            state = Query.FilterState.DISABLED,
        )
    }

    val chipsGroup1 by lazy {
        ChipsGroupModel(
            label = "Trier par",
            FilterType.CATEGORY,
            expanded = true,
            filters = listOf(filterChips11, filterChips32),
        )
    }

    val chipsGroup2 by lazy {
        ChipsGroupModel(
            label = "Préférences",
            FilterType.CRITERIA,
            expanded = false,
            filters = listOf(filterChips12),
        )
    }

    val stateReady1 by lazy {
        FiltersViewModel.State.Ready(
            filters = listOf(sortGroup, chipsGroup1, chipsGroup2),
            hasSelectedFilter = true,
            productCount = 12,
        )
    }

    val stateReady2 by lazy {
        FiltersViewModel.State.Ready(
            filters = listOf(sortGroup, chipsGroup1),
            hasSelectedFilter = false,
            productCount = 10,
        )
    }

    val stateLoading by lazy {
        FiltersViewModel.State.Loading(
            filters = listOf(sortGroup, chipsGroup1, chipsGroup2),
        )
    }

    val stateError by lazy { FiltersViewModel.State.Error("error message") }
}

@Preview
@Composable
private fun FiltersGroupCollapsed() {
    FilterGroup(
        filterGroup = FixturesFiltersModel.chipsGroup1.copy(expanded = false),
        actions = {},
    )
}

@Preview
@Composable
private fun FiltersGroupExpanded() {
    FilterGroup(filterGroup = FixturesFiltersModel.chipsGroup1, actions = {})
}

@Preview
@Composable
private fun FiltersScreenReady() {
    FiltersView(FixturesFiltersModel.stateReady1, {})
}

@Preview
@Composable
private fun FiltersScreenReady2() {
    FiltersView(FixturesFiltersModel.stateReady2, {})
}

@Preview
@Composable
private fun FiltersScreenLoading() {
    FiltersView(FixturesFiltersModel.stateLoading, {})
}

@Preview
@Composable
private fun FiltersScreenError() {
    FiltersView(FixturesFiltersModel.stateError, {})
}

@Preview
@Composable
private fun FiltersScreenInit() {
    FiltersView(FiltersViewModel.State.Init, {})
}

@Preview
@Composable
private fun FilterSwitchPreview() {
    MonInterTheme {
        SwitchFilter(
            label = "Afficher seulement les produits de pays\nd’origine France",
            enabled = true,
            checked = false,
            actions = {},
        )
    }
}
