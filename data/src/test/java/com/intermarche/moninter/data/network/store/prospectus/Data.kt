package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.network.product.ProductJson.BenefitJson
import com.intermarche.moninter.data.network.product.ProductJson.ProductTypeJson
import com.intermarche.moninter.data.network.product.ProductJson.UnitSalesPriceTypeJson
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.domain.store.prospectus.ProspectusProduct
import com.intermarche.moninter.utils.toZonedDateTime
import org.threeten.bp.ZoneId
import org.threeten.bp.ZonedDateTime

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Json {
        val prospectus1 by lazy {
            HomeProspectusResponseJson.HomeProspectusJson(name = "Les 4 semaines les moins chères de France",
                                                          catalogId = 3255,
                                                          catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
                                                          startDate = "20180112T000006+0100",
                                                          endDate = "20180121T235506+0100",
                                                          validityStartDate = "20180116T000006+0100",
                                                          validityEndDate = "20180121T235506+0100",
                                                          thumbnailUrl = "https://intermarche.webalogues.fr/uploads/catalog/3255/images/3/0.jpg",
                                                          pageCount = 86,
                                                          lastModified = "20180115T103603+0100")
        }
        val prospectus1FFOn by lazy {
            HomeProspectusResponseJson.HomeProspectusJson(name = "Les 4 semaines les moins chères de France",
                                                          catalogId = 3255,
                                                          catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
                                                          startDate = "2018-11-02T00:00:06+01:00",
                                                          endDate = "2018-01-21T23:55:06+01:00",
                                                          validityStartDate = "2018-01-16T00:00:06+01:00",
                                                          validityEndDate = "2018-01-21T23:55:06+01:00",
                                                          thumbnailUrl = "https://intermarche.webalogues.fr/uploads/catalog/3255/images/3/0.jpg",
                                                          pageCount = 86,
                                                          lastModified = "2018-01-15T10:36:03+01:00")
        }

        val prospectus2 by lazy {
            HomeProspectusResponseJson.HomeProspectusJson(name = "En gros, c'est moins cher.",
                                                          catalogId = 3257,
                                                          catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118MGGros_Volume?v=v01",
                                                          startDate = "20180105T000044+0100",
                                                          endDate = "20180121T235523+0100",
                                                          validityStartDate = "20180109T000023+0100",
                                                          validityEndDate = "20180121T235523+0100",
                                                          thumbnailUrl = "https://intermarche.webalogues.fr/uploads/catalog/3257/images/3/0.jpg",
                                                          pageCount = 20,
                                                          lastModified = "20180104T090645+0100")
        }
        val prospectus2FFOn by lazy {
            HomeProspectusResponseJson.HomeProspectusJson(name = "En gros, c'est moins cher.",
                                                          catalogId = 3257,
                                                          catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118MGGros_Volume?v=v01",
                                                          startDate = "2018-01-05T00:00:44+01:00",
                                                          endDate = "2018-01-21T23:55:23+01:00",
                                                          validityStartDate = "2018-01-09T00:00:23+01:00",
                                                          validityEndDate = "2018-01-21T23:55:23+01:00",
                                                          thumbnailUrl = "https://intermarche.webalogues.fr/uploads/catalog/3257/images/3/0.jpg",
                                                          pageCount = 20,
                                                          lastModified = "2018-01-04T09:06:45+01:00")
        }

        val prospectus3 by lazy {
            HomeProspectusResponseJson.HomeProspectusJson(name = "Qui a dit que le petit déj devait être petit ?",
                                                          catalogId = 3290,
                                                          catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118MGPetit_Dejeuner?v=v01",
                                                          startDate = "20180112T000014+0100",
                                                          endDate = "20180128T235514+0100",
                                                          validityStartDate = "20180116T000014+0100",
                                                          validityEndDate = "20180128T235514+0100",
                                                          thumbnailUrl = "https://intermarche.webalogues.fr/uploads/catalog/3290/images/3/0.jpg",
                                                          pageCount = 24,
                                                          lastModified = "20180111T165622+0100")
        }
        val prospectus3FFON by lazy {
            HomeProspectusResponseJson.HomeProspectusJson(name = "Qui a dit que le petit déj devait être petit ?",
                                                          catalogId = 3290,
                                                          catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118MGPetit_Dejeuner?v=v01",
                                                          startDate = "2018-01-12T00:00:14+01:00",
                                                          endDate = "2018-01-28T23:55:14+01:00",
                                                          validityStartDate = "2018-01-16T00:00:14+01:00",
                                                          validityEndDate = "2018-01-28T23:55:14+01:00",
                                                          thumbnailUrl = "https://intermarche.webalogues.fr/uploads/catalog/3290/images/3/0.jpg",
                                                          pageCount = 24,
                                                          lastModified = "2018-01-11T16:56:22+01:00")
        }

        val prospectusDetailResponse by lazy {
            ProspectusResponseJson(message = "API", catalog = ProspectusResponseJson.ProspectusJson(listOf(prospectusDoublePage1, prospectusDoublePage2, prospectusDoublePage3)))
        }

        val prospectusDetail by lazy {
            ProspectusResponseJson.ProspectusJson(listOf(prospectusDoublePage1, prospectusDoublePage2, prospectusDoublePage3))
        }

        val prospectusDoublePage1 by lazy {
            ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson(pageNumber = "00",
                                                                           doublepage = listOf(ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson.ProspectusPageJson(prospectusPageUrl = "page0.jpg"),
                                                                                               ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson.ProspectusPageJson(prospectusPageUrl = "page0.jpg")))
        }

        val prospectusDoublePage2 by lazy {
            ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson(pageNumber = "02",
                                                                           doublepage = listOf(ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson.ProspectusPageJson(prospectusPageUrl = "page1.jpg"),
                                                                                               ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson.ProspectusPageJson(prospectusPageUrl = "page2.jpg")))
        }

        val prospectusDoublePage3 by lazy {
            ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson(pageNumber = "04",
                                                                           doublepage = listOf(ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson.ProspectusPageJson(prospectusPageUrl = "page3.jpg"),
                                                                                               ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson.ProspectusPageJson(prospectusPageUrl = "page4.jpg")))
        }

        val prospectusProductListResponse by lazy {
            ProspectusProductListResponseJson(
                    products = listOf(prospectusProduct1),
                    universes = listOf(ProspectusUniverseJson(53, "Saumon fumé")),
                    marks = listOf("Labeyrie")
            )
        }
        val prospectusProductListResponseFFOn by lazy {
            ProspectusProductListResponseJson(
                    products = listOf(prospectusProduct1FFON),
                    universes = listOf(ProspectusUniverseJson(53, "Saumon fumé")),
                    marks = listOf("Labeyrie")
            )
        }

        val prospectusProduct1 by lazy {
            ProspectusProductJson(
                    productId = 1,
                    label = "Saumon Labeyrie",
                    brand = "Labeyrie",
                    price = null,
                    priceLegacy = "12.5",
                    strikethroughPrice = null,
                    strikethroughPriceLegacy = "13.5",
                    universeId = 53,
                    universe = "Saumon fumé",
                    description = "C'est du bon saumon fumé",
                    description2 = "Fumé, je veux dire avec de la fumée",
                    description3 = "Pas avec du chicha",
                    origin = "Suède - Norvège, enfin les pays froids toussa...",
                    ean13 = "516574987321876",
                    packaging = "Avec plein de déchets plastique",
                    images = listOf(ProspectusImageJson("http://zoom.url", "http://middle.url", "http://thumb.url")),
                    benefits = listOf(BenefitJson("PROSPECTUS", "", 0.0, 0.0, "20201203T101530+0100", null, 4)),
                    mentions = "*Dans les magasins équipés d’un rayon traiteur traditionnel. (3)Espèces et origines des Saint- Jacques : Zygochlamys (Argentine, USA), Chlamys opercularis (Royaume-Uni).",
                    prosperctusPageId = 200,
                    publicId = 39,
                    slug = "39-saumon-frais-bio-sous-emballage-plastique",
                    type = ProductTypeJson(code = "PU", value = "PU"),
                    maxAmount = 10,
                    minWeight = 0,
                    pviIncrement = 1
            )
        }
        val prospectusProduct1FFON by lazy {
            ProspectusProductJson(
                    productId = 1,
                    label = "Saumon Labeyrie",
                    brand = "Labeyrie",
                    price = 12.5,
                    maxAmount = 10,
                    priceLegacy = null,
                    strikethroughPrice = 13.5,
                    strikethroughPriceLegacy = null,
                    universeId = 53,
                    universe = "Saumon fumé",
                    description = "C'est du bon saumon fumé",
                    description2 = "Fumé, je veux dire avec de la fumée",
                    description3 = "Pas avec du chicha",
                    origin = "Suède - Norvège, enfin les pays froids toussa...",
                    ean13 = "516574987321876",
                    packaging = "Avec plein de déchets plastique",
                    images = listOf(ProspectusImageJson("http://zoom.url", "http://middle.url", "http://thumb.url")),
                    benefits = listOf(BenefitJson("PROSPECTUS", "", 0.0, 0.0, "2020-12-03T10:15:30+01:00", null, 4)),
                    mentions = "*Dans les magasins équipés d’un rayon traiteur traditionnel. (3)Espèces et origines des Saint- Jacques : Zygochlamys (Argentine, USA), Chlamys opercularis (Royaume-Uni).",
                    prosperctusPageId = 200,
                    publicId = 39,
                    slug = "39-saumon-frais-bio-sous-emballage-plastique",
                    type = ProductTypeJson(code = "PU", value = "PU"),
                    minWeight = 1,
                    pviIncrement=1,
                    unitSalesPriceType = UnitSalesPriceTypeJson(value = "Kg")
            )
        }
    }

    class Domain {
        val prospectus1 by lazy {
            HomeProspectus(name = "Les 4 semaines les moins chères de France",
                           thumbnailUrl = "https://intermarche.webalogues.fr/uploads/catalog/3255/images/3/0.jpg",
                           validityStartDate = ZonedDateTime.of(2018, 1, 16, 0, 0, 6, 0, ZoneId.of("+01:00")),
                           validityEndDate = ZonedDateTime.of(2018, 1, 21, 23, 55, 6, 0, ZoneId.of("+01:00")),
                           catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118GRJanvier2?v=v01",
                           catalogId = 3255)
        }

        val prospectus2 by lazy {
            HomeProspectus(name = "En gros, c'est moins cher.",
                           thumbnailUrl = "https://intermarche.webalogues.fr/uploads/catalog/3257/images/3/0.jpg",
                           validityStartDate = ZonedDateTime.of(2018, 1, 9, 0, 0, 23, 0, ZoneId.of("+01:00")),
                           validityEndDate = ZonedDateTime.of(2018, 1, 21, 23, 55, 23, 0, ZoneId.of("+01:00")),
                           catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118MGGros_Volume?v=v01",
                           catalogId = 3257)
        }

        val prospectus3 by lazy {
            HomeProspectus(name = "Qui a dit que le petit déj devait être petit ?",
                           thumbnailUrl = "https://intermarche.webalogues.fr/uploads/catalog/3290/images/3/0.jpg",
                           validityStartDate = ZonedDateTime.of(2018, 1, 16, 0, 0, 14, 0, ZoneId.of("+01:00")),
                           validityEndDate = ZonedDateTime.of(2018, 1, 28, 23, 55, 14, 0, ZoneId.of("+01:00")),
                           catalogUrl = "https://www.intermarche.com/home/prospectus.html/proximite/0118MGPetit_Dejeuner?v=v01",
                           catalogId = 3290)
        }

        val prospectusDetail by lazy {
            Prospectus(listOf(ProspectusPage(pageImageUrl = "page0.jpg", position = 0),
                              ProspectusPage(pageImageUrl = "page1.jpg", position = 1),
                              ProspectusPage(pageImageUrl = "page2.jpg", position = 2),
                              ProspectusPage(pageImageUrl = "page3.jpg", position = 3),
                              ProspectusPage(pageImageUrl = "page4.jpg", position = 4)))
        }

        val prospectusProduct1 = ProspectusProduct(
                id = 1,
                label = "Saumon Labeyrie",
                brand = "Labeyrie",
                price = 12.5,
                oldPrice = 13.5,
                universeId = 53,
                universe = "Saumon fumé",
                fullDescription = "C'est du bon saumon fumé\nFumé, je veux dire avec de la fumée\nPas avec du chicha",
                description = "C'est du bon saumon fumé",
                origin = "Suède - Norvège, enfin les pays froids toussa...",
                ean13 = "516574987321876",
                conditioning = "Avec plein de déchets plastique",
                thumbnailUrl = "http://thumb.url",
                zoomImageUrl = "http://zoom.url",
                advantage = CurrentlyBenefit(4, startDate = null, expirationDate = "2020-12-03T10:15:30+01:00".toZonedDateTime()),
                mentions = "*Dans les magasins équipés d’un rayon traiteur traditionnel. (3)Espèces et origines des Saint- Jacques : Zygochlamys (Argentine, USA), Chlamys opercularis (Royaume-Uni).",
                type = PU,
                pricePerUnitLabel = "Kg",
                firstQuantityIncrement = 1,
                maxQuantityIncrementCount = 10,
                quantityIncrement = 1
        )


    }
}