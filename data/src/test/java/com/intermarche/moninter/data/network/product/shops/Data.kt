package com.intermarche.moninter.data.network.product.shops

import com.intermarche.moninter.data.network.product.CatalogProduct.PDV
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.product.search.ProductSearchFilterJson
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.search.ProductList
import com.intermarche.moninter.domain.product.search.Query.Filter
import com.intermarche.moninter.domain.product.search.Query.Filter.Type.BRAND
import com.intermarche.moninter.domain.store.shop.Gallery
import com.intermarche.moninter.domain.store.shop.HomeGalleries
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.domain.store.shop.HomeShops
import com.intermarche.moninter.domain.store.shop.Shop
import com.intermarche.moninter.domain.store.shop.Shop.ShopImg
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZonedDateTime

class Data {

    val domain by lazy { Domain() }
    val json by lazy { Json() }

    class Json {

        val product = ProductJson(
                ean13 = "1111000000008",
                productId = "1111000000008",
                type = ProductJson.ProductTypeJson("PU", "Pièce unitaire"),
                unitSalesPriceType = ProductJson.UnitSalesPriceTypeJson(null, "€/Pièce"),
                pviIncrement = 1,
                weightVolume = null,
                minWeight = 0,
                maxAmount = 3,
                brand = "Paquito",
                label = "Lv hétérogène peu de coupon - 1111000000008 - Paquito",
                packaging = "Le lot",
                price = 6.3100,
                pricePerUnit = 6.3100,
                strikethroughPrice = 7.4100,
                stock = 999999,
                isSubstitutable = true,
                privateData = "{\"nfProductId\":102778}",
                imageUrls = listOf("http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png"),
                benefits = listOf(ProductJson.BenefitJson("RI", "DEVISE",
                                                          null,
                                                          1.1000,
                                                          "1577919599",
                                                          null,
                                                          3,
                                                          startDate = "1451602800")),
                isDrive24Compatible = true,
                universeId = 159,
                shelveId = 15,
                familyId = 18,
                pictograms = listOf(ProductJson.PictogramJson(10946, 6,
                                                              "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png",
                                                              1, "100% Lait Français"),
                                    ProductJson.PictogramJson(11377, 26,
                                                              "Capacité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png",
                                                              1, "")
                ),
                isAvailableInStore = true,
                isCollectorPartners = false,
                offers = null,
                collectorPoint = 0,
                marketPlace = null,
                catalog = PDV,
                productIdNtf = "",
                lotListProductsJson = null)


        val benefits = ShopLightJson(shopId = "PROMOTIONS",
                                     title = "PROMOTIONS",
                                     description = "",
                                     imageUrls = ShopImages(shopHeader = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/header9725.png", shopMain = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png"))
        val newProducts = ShopLightJson(shopId = "985",
                                        title = "Les nouveautés",
                                        description = "",
                                        imageUrls = ShopImages(shopHeader = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/header12552.png", shopMain = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/12552.png"))
        val organic = ShopLightJson(shopId = "222",
                                    title = "Notre sélection Bio",
                                    description = "",
                                    imageUrls = ShopImages(shopHeader = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/header12477.png", shopMain = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/12477.png"))

        val shopsLightResponse = ShopsLightJson(shops = listOf(benefits, newProducts, organic))

        private val categoryAll = ShopJson.CategoryLightJson(id = "-1", title = "Tous")
        val categoryBeauty = ShopJson.CategoryLightJson(id = "2875", title = "Beauté & hygiène")
        private val categoryDrinks = ShopJson.CategoryLightJson(id = "159", title = "Boissons")
        private val categoryMaintenance = ShopJson.CategoryLightJson(id = "2215", title = "Entretien")
        private val categoryFresh = ShopJson.CategoryLightJson(id = "2217", title = "Mon marché frais")

        val categories = listOf(categoryAll, categoryBeauty, categoryDrinks, categoryMaintenance, categoryFresh)

        val imgsShop = ShopImages("imageUrl", "imageUrl")

        val shopResponse = ShopJson(shopId = "PROMOTIONS",
                                    title = "PROMOTIONS",
                                    description = null,
                                    categories = categories,
                                    defaultCategoryProducts = listOf(product),
                                    imageUrls = imgsShop)


        val shopProductsByCategory = ShopJson.CategoryJson(id = "2875",
                                                           title = "Beauté & hygiène",
                                                           products = listOf(product),
                                                           metadata = null,
                                                           filters = listOf(ProductSearchFilterJson(id = 10, type = 1, name = "Marque Repère", productCount = 1)))

        val gallery = ShopGalleryJson(id = "HOME", title = "title", text = "text", imageUrl = "imageURL",
                                      shops = listOf(benefits, newProducts))

        val promoGallery = ShopGalleryJson(id = "PROMOTIONS", title = "title", text = "text", imageUrl = "imageURL",
                                           shops = listOf(benefits))

        val galleries = ShopGaleriesJson(listOf(promoGallery, gallery))
    }

    class Domain {
        val qualityPictogram = Product.Pictogram(10946, 6, "Qualité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/13525.png", 1, "100% Lait Français")
        val pictogram = Product.Pictogram(11377, 26, "Capacité", "http://ecorct1-img1.mousquetaires.com/fr/Ressources/images/publication/14038.png", 1, "")

        private val expirationDate = ZonedDateTime.of(LocalDateTime.of(2020, 1, 1, 23, 59, 59, 0), ZONE_ID_PARIS)
        private val startDate = ZonedDateTime.of(LocalDateTime.of(2016, 1, 1, 0, 0, 0, 0), ZONE_ID_PARIS)
        val product = Product(idProduit = "1111000000008",
                              brand = "Paquito",
                              label = "Lv hétérogène peu de coupon - 1111000000008 - Paquito",
                              conditioning = "Le lot",
                              volume = 0,
                              initialPrice = 7.4100,
                              pricePerUnit = 6.3100,
                              firstQuantityIncrement = 1,
                              quantityIncrement = 1,
                              maxQuantityIncrementCount = 3,
                              stock = 999999,
                              type = Product.ProductType.PU,
                              priceUnitLabel = "€/Pièce",
                              imageUrl = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png",
                              privateData = "{\"nfProductId\":102778}",
                              benefits = listOf(ImmediateReduction(BenefitType.AMOUNT, null, 1.1, 3, expirationDate, startDate = startDate)),
                              benefitsJson = "{\"avantages\":[{\"categorie\":\"RI\",\"type\":\"DEVISE\",\"remise\":1.1,\"dateFin\":\"1577919599\",\"maxDeclenchement\":3,\"dateDebut\":\"1451602800\"}]}",
                              isCumbersome = false,
                              shelveId = 15,
                              familyId = 18,
                              universeId = 159,
                              marketPlace = null,
                              offers = emptyList(),
                              pictograms = listOf(qualityPictogram, pictogram),
                              isAvailableInStore = true,
                              collector = null,
                              imageUrls = listOf("http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png"),
                              idProduitNtf = "")


        val benefits = HomeShop(shopId = "PROMOTIONS",
                                title = "PROMOTIONS",
                                description = null,
                                images = HomeShop.ShopImages("http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png",
                                                             "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/header9725.png"))
        private val newProducts = HomeShop(shopId = "985",
                                           title = "Les nouveautés",
                                           description = null,
                                           images = HomeShop.ShopImages("http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/12552.png",
                                                                        "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/header12552.png"))
        private val organic = HomeShop(shopId = "222",
                                       title = "Notre sélection Bio",
                                       description = null,
                                       images = HomeShop.ShopImages("http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/12477.png",
                                                                    "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/header12477.png"))

        val homeShops = HomeShops(shops = listOf(benefits, newProducts, organic))

        private val categoryAll = Shop.Category(id = "-1", title = "Tous", productsCount = 0)
        val categoryBeauty = Shop.Category(id = "2875", title = "Beauté & hygiène", productsCount = 0)
        private val categoryDrinks = Shop.Category(id = "159", title = "Boissons", productsCount = 0)
        private val categoryMaintenance = Shop.Category(id = "2215", title = "Entretien", productsCount = 0)
        private val categoryFresh = Shop.Category(id = "2217", title = "Mon marché frais", productsCount = 0)

        val categories = listOf(categoryAll, categoryBeauty, categoryDrinks, categoryMaintenance, categoryFresh)
        val imgsShop = ShopImg("imageUrl", "imageUrl")
        val shop = Shop(shopId = "PROMOTIONS",
                        title = "PROMOTIONS",
                        categories = categories,
                        defaultCategoryProducts = listOf(product),
                        imageUrl = "http://ecorct5-img1.mousquetaires.com/fr/Ressources/images/publicationMcommerce/9725.png",
                        images = imgsShop)

        val productList = ProductList(1,
                                      1,
                                      1,
                                      listOf(product),
                                      listOf(Filter(id = "10", type = BRAND, name = "Marque Repère", productCount = 1)),
                                      containsAlcohol = false)

        val gallery = Gallery(id = "HOME", title = "title", text = "text", imageUrl = "imageURL",
                              shops = listOf(benefits, newProducts))


        val promoGallery = Gallery(id = "PROMOTIONS", title = "title", text = "text", imageUrl = "imageURL",
                                   shops = listOf(benefits))

        val galleries = HomeGalleries(
                promoGallery = promoGallery,
                homeGallery = gallery

        )

    }
}
