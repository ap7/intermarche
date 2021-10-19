package com.intermarche.moninter.ui.shared.views.product.filter

import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.PROMO

class Data {
    val domain by lazy { Domain() }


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
}
