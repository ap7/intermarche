package com.intermarche.moninter.data.store.prospectus

import com.intermarche.moninter.data.network.store.prospectus.ProspectusResponseJson
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Json {
        val prospectus1 by lazy {
            ProspectusResponseJson.ProspectusJson(name = "Les 4 semaines les moins chères de France",
                                                  catalogId = 3255,
                                                  catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
                                                  type = 1,
                                                  startDate = "20180112T000006+0100",
                                                  endDate = "20180121T235506+0100",
                                                  validityStartDate = "20180116T000006+0100",
                                                  validityEndDate = "20180121T235506+0100",
                                                  thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
                                                  pageCount = 86,
                                                  lastModified = "20180115T103603+0100")
        }

        val prospectus2 by lazy {
            ProspectusResponseJson.ProspectusJson(name = "En gros, c'est moins cher.",
                                                  catalogId = 3257,
                                                  catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118MGGros_Volume?v=v01",
                                                  type = 1,
                                                  startDate = "20180105T000044+0100",
                                                  endDate = "20180121T235523+0100",
                                                  validityStartDate = "20180109T000023+0100",
                                                  validityEndDate = "20180121T235523+0100",
                                                  thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3257/images/3/0.jpg",
                                                  pageCount = 20,
                                                  lastModified = "20180104T090645+0100")
        }

        val prospectus3 by lazy {
            ProspectusResponseJson.ProspectusJson(name = "Qui a dit que le petit déj devait être petit ?",
                                                  catalogId = 3290,
                                                  catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118MGPetit_Dejeuner?v=v01",
                                                  type = 1,
                                                  startDate = "20180112T000014+0100",
                                                  endDate = "20180128T235514+0100",
                                                  validityStartDate = "20180116T000014+0100",
                                                  validityEndDate = "20180128T235514+0100",
                                                  thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3290/images/3/0.jpg",
                                                  pageCount = 24,
                                                  lastModified = "20180111T165622+0100")
        }
    }

    class Domain {
        val prospectus1 by lazy {
            Prospectus(name = "Les 4 semaines les moins chères de France",
                       thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3255/images/3/0.jpg",
                       validityStartDate = ZonedDateTime.of(2018, 1, 16, 0, 0, 6, 0, ZoneId.of("+01:00")),
                       validityEndDate = ZonedDateTime.of(2018, 1, 21, 23, 55, 6, 0, ZoneId.of("+01:00")),
                       catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01")
        }

        val prospectus2 by lazy {
            Prospectus(name = "En gros, c'est moins cher.",
                       thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3257/images/3/0.jpg",
                       validityStartDate = ZonedDateTime.of(2018, 1, 9, 0, 0, 23, 0, ZoneId.of("+01:00")),
                       validityEndDate = ZonedDateTime.of(2018, 1, 21, 23, 55, 23, 0, ZoneId.of("+01:00")),
                       catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118MGGros_Volume?v=v01")
        }

        val prospectus3 by lazy {
            Prospectus(name = "Qui a dit que le petit déj devait être petit ?",
                       thumbnailUrl = "https://www.intermarche.com/home/prospectus.html/proximite/uploads/catalog/3290/images/3/0.jpg",
                       validityStartDate = ZonedDateTime.of(2018, 1, 16, 0, 0, 14, 0, ZoneId.of("+01:00")),
                       validityEndDate = ZonedDateTime.of(2018, 1, 28, 23, 55, 14, 0, ZoneId.of("+01:00")),
                       catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118MGPetit_Dejeuner?v=v01")
        }
    }
}