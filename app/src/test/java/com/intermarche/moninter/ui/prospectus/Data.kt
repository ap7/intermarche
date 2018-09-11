package com.intermarche.moninter.ui.prospectus

import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.ui.product.Data

class Data {
    val domain by lazy { Data.Domain() }

    class Domain {
        val prospectus by lazy {
            Prospectus(listOf(ProspectusPage(pageImageUrl = "page0.jpg", position = 0),
                              ProspectusPage(pageImageUrl = "page1.jpg", position = 1),
                              ProspectusPage(pageImageUrl = "page2.jpg", position = 2),
                              ProspectusPage(pageImageUrl = "page3.jpg", position = 3),
                              ProspectusPage(pageImageUrl = "page4.jpg", position = 4)))
        }
    }
}
