package com.intermarche.moninter.domain.product.search

class Data {

    val filter11 by lazy { Query.Filter("11", Query.Filter.Type.CATEGORY, "nom11", 110) }
    val filter21 by lazy { Query.Filter("21", Query.Filter.Type.PROMO, "nom21", 210) }
    val filter31 by lazy { Query.Filter("31", Query.Filter.Type.CRITERIA, "nom31", 310) }
    val filter41 by lazy { Query.Filter("41", Query.Filter.Type.BRAND, "nom41", 410) }
    val filter12 by lazy { Query.Filter("12", Query.Filter.Type.CRITERIA, "nom12", 120) }
    val filter22 by lazy { Query.Filter("22", Query.Filter.Type.BRAND, "nom22", 220) }
    val filter32 by lazy { Query.Filter("32", Query.Filter.Type.CATEGORY, "nom32", 320) }
    val filter42 by lazy { Query.Filter("42", Query.Filter.Type.PROMO, "nom42", 420) }

    val all by lazy {
        listOf(
            filter11,
            filter21,
            filter31,
            filter41,
            filter12,
            filter22,
            filter32,
            filter42
        )
    }
}
