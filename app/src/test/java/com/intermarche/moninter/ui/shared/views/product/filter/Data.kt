package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.BRAND
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.CATEGORY
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.CRITERIA
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.PROMO
import java.net.Proxy.Type

class Data {
    val domain by lazy { Domain() }
    val ui by lazy { Ui(domain) }

    class Domain {
        val filter11 = Query.Filter("11", Query.Filter.Type.CATEGORY, "nom11", 110)
        val filter21 = Query.Filter("21", PROMO, "nom21", 210)
        val filter31 = Query.Filter("31", Query.Filter.Type.CRITERIA, "nom31", 310)
        val filter41 = Query.Filter("41", Query.Filter.Type.BRAND, "nom41", 410)
        val filter12 = Query.Filter("12", Query.Filter.Type.CRITERIA, "nom12", 120)
        val filter22 = Query.Filter("22", Query.Filter.Type.BRAND, "nom22", 220)
        val filter32 = Query.Filter("32", Query.Filter.Type.CATEGORY, "nom32", 320)
        val filter42 = Query.Filter("42", PROMO, "nom42", 420)

        val all = listOf(filter11,
                         filter21,
                         filter31,
                         filter41,
                         filter12,
                         filter22,
                         filter32,
                         filter42)
    }

    class Ui(domain: Domain) {
        val filter11 = UiFilter(domain.filter11, "nom11", "nom11 (110)", "(110)")
        val filter21 = UiFilter(domain.filter21, "nom21", "nom21 (210)", "(210)")
        val filter31 = UiFilter(domain.filter31, "nom31", "nom31 (310)", "(310)")
        val filter41 = UiFilter(domain.filter41, "nom41", "nom41 (410)", "(410)")
        val filter12 = UiFilter(domain.filter12, "nom12", "nom12 (120)", "(120)")
        val filter22 = UiFilter(domain.filter22, "nom22", "nom22 (220)", "(220)")
        val filter32 = UiFilter(domain.filter32, "nom32", "nom32 (320)", "(320)")
        val filter42 = UiFilter(domain.filter42, "nom42", "nom42 (420)", "(420)")

        val allInSearch = listOf(UiFilterGroup(R.string.search_filter_group_brands, R.string.search_filter_group_brands, listOf(filter41, filter22), R.color.filter_brand, BRAND),
                                 UiFilterGroup(R.string.search_filter_group_universes, R.string.search_filter_group_universes, listOf(filter11, filter32), R.color.filter_category, CATEGORY),
                                 UiFilterGroup(R.string.search_filter_group_criterias, R.string.search_filter_group_criterias, listOf(filter31, filter12), R.color.filter_criteria, CRITERIA),
                                 UiFilterGroup(R.string.search_filter_group_promos, R.string.search_filter_group_promos, listOf(filter21, filter42), R.color.filter_promo, PROMO))

        val allInFamilies = listOf(UiFilterGroup(R.string.search_filter_group_brands, R.string.search_filter_group_brands, listOf(filter41, filter22), R.color.filter_brand, BRAND),
                                   UiFilterGroup(R.string.search_filter_group_subfamilies, R.string.search_filter_group_subfamilies, listOf(filter11, filter32), R.color.filter_category, CATEGORY),
                                   UiFilterGroup(R.string.search_filter_group_criterias, R.string.search_filter_group_criterias, listOf(filter31, filter12), R.color.filter_criteria, CRITERIA),
                                   UiFilterGroup(R.string.search_filter_group_promos, R.string.search_filter_group_promos, listOf(filter21, filter42), R.color.filter_promo, PROMO))
    }

}

