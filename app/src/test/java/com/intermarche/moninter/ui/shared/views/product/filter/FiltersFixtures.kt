package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.domain.product.ProductsFilters
import com.intermarche.moninter.domain.product.Sort
import com.intermarche.moninter.domain.product.search.FilterType
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.ui.shared.views.product.filter.QueryFixtures.filterOriginFrance

object QueryFixtures {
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
    val filterOriginFrance by lazy {
        Query.Filter(
            id = "602",
            type = FilterType.CustomType("nom6", 2, 60),
            name = "origine France",
            productCount = 420,
        )
    }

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

object ProductsFiltersFixtures {
    val productsFilter1 = ProductsFilters(
        filters = listOf(
            QueryFixtures.filter11,
            QueryFixtures.filter12,
            QueryFixtures.filter32,
        ),
        totalProductCount = 12,
    )

    val productsFilters2 = ProductsFilters(
        filters = listOf(
            QueryFixtures.filter11,
            QueryFixtures.filter32,
        ),
        totalProductCount = 10,
    )
    val productsFilterWithOriginFrance = ProductsFilters(
        filters = listOf(
            QueryFixtures.filterOriginFrance,
            QueryFixtures.filter11,
            QueryFixtures.filter12,
            QueryFixtures.filter32,
        ),
        totalProductCount = 12,
    )

    val localProducerFilter = QueryFixtures.filter.copy(
        type = FilterType.CustomType("producteur d'ici", 2, 34),
        id = "34",
        name = "producteur d'ici",
    )

    val localProducerFilterFixture = ProductsFilters(
        filters = listOf(
            QueryFixtures.filter11,
            QueryFixtures.filter12,
            localProducerFilter,
            QueryFixtures.filter32,
        ),
        totalProductCount = 12,
    )
}

object FixturesFiltersModel {

    val sortGroup by lazy {
        ChipsGroupModel(
            label = if (BuildConfig.FLAVOR == "fr") "Trier par" else "Ordenar por",
            type = null,
            expanded = false,
            filters = listOf(
                SortChipsModel(
                    sort = Sort.DEFAULT,
                    label = if (BuildConfig.FLAVOR == "fr") "Pertinence" else "Pertinência",
                    state = Query.FilterState.SELECTED,
                ),
                SortChipsModel(
                    sort = Sort.PRICE_PER_KILO_ASCENDING,
                    label = if (BuildConfig.FLAVOR == "fr") "Prix KG/L croissant" else "Preço KG/L ascendente",
                    state = Query.FilterState.ENABLED,
                ),
                SortChipsModel(
                    sort = Sort.PRICE_PER_KILO_DESCENDING,
                    label = if (BuildConfig.FLAVOR == "fr") "Prix KG/L décroissant" else "Preço KG/L descendente",
                    state = Query.FilterState.ENABLED,
                ),
                SortChipsModel(
                    sort = Sort.PRICE_ASCENDING,
                    label = if (BuildConfig.FLAVOR == "fr") "Prix croissant" else "Preço ascendente",
                    state = Query.FilterState.ENABLED,
                ),
                SortChipsModel(
                    sort = Sort.PRICE_DESCENDING,
                    label = if (BuildConfig.FLAVOR == "fr") "Prix décroissant" else "Preço descendente",
                    state = Query.FilterState.ENABLED,
                ),
            ),
        )
    }

    val filterChips11 by lazy {
        FilterChipsModel(
            filter = QueryFixtures.filter11,
            label = "nom11 (110)",
            state = Query.FilterState.ENABLED,
        )
    }

    val filterChips12 by lazy {
        FilterChipsModel(
            filter = QueryFixtures.filter12,
            label = "nom12 (120)",
            state = Query.FilterState.SELECTED,
        )
    }

    val filterChips32 by lazy {
        FilterChipsModel(
            filter = QueryFixtures.filter32,
            label = "nom32",
            state = Query.FilterState.DISABLED,
        )
    }

    val chipsGroup1 by lazy {
        ChipsGroupModel(
            label = if (BuildConfig.FLAVOR == "fr") "Catégories" else "Categorias",
            FilterType.CATEGORY,
            expanded = true,
            filters = listOf(filterChips11, filterChips32),
        )
    }

    val chipsGroup2 by lazy {
        ChipsGroupModel(
            label = if (BuildConfig.FLAVOR == "fr") "Préférences" else "Preferências",
            FilterType.CRITERIA,
            expanded = false,
            filters = listOf(filterChips12),
        )
    }

    val originFranceFilterViewModel by lazy {
        FilterSwitchViewModel(
            label = "Afficher uniquement les produits d’origine France \uD83C\uDDEB\uD83C\uDDF7",
            filter = filterOriginFrance,
            state = Query.FilterState.ENABLED,
        )
    }
    val originFranceFilterViewModelFFOff by lazy {
        FilterChipsModel(
            label = "${filterOriginFrance.name} (420)",
            filter = filterOriginFrance,
            state = Query.FilterState.ENABLED,
        )
    }

    val stateReady1 by lazy {
        FiltersViewModel.State.Ready(
            filters = listOf(sortGroup, chipsGroup1, chipsGroup2),
            hasSelectedFilter = true,
            productCount = 12,
        )
    }
    val stateReadyOriginFrance by lazy {
        FiltersViewModel.State.Ready(
            filters = listOf(sortGroup, chipsGroup1, chipsGroup2, originFranceFilterViewModel),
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
