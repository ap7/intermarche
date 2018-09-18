package com.intermarche.moninter.ui.prospectus

import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.ui.product.Data

class Data {
    val domain by lazy { Data.Domain() }

    class Domain {
        val prospectus by lazy {
            Prospectus((1..100).map { ProspectusPage(pageImageUrl = "page$it.jpg", position = it) })
        }
    }
}
