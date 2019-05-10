package com.intermarche.moninter.data.network.product.details

import com.intermarche.moninter.data.network.product.PICTOGRAM_CATEGORY_QUALITY
import com.intermarche.moninter.domain.product.details.ProductAdvantage
import com.intermarche.moninter.domain.product.details.ProductCategorization
import com.intermarche.moninter.domain.product.details.ProductCollector
import com.intermarche.moninter.domain.product.details.ProductDetails
import com.intermarche.moninter.domain.product.details.ProductGlobalInfos
import com.intermarche.moninter.domain.product.details.ProductGlobalType
import com.intermarche.moninter.domain.product.details.ProductInfoSection
import com.intermarche.moninter.domain.product.details.ProductInformations
import com.intermarche.moninter.domain.product.details.ProductNutriscore
import com.intermarche.moninter.domain.product.details.ProductNutriscoreDetails
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.product.details.ProductNutritionSection
import com.intermarche.moninter.domain.product.details.ProductNutritionSectionValue
import com.intermarche.moninter.domain.product.details.ProductOrigin
import com.intermarche.moninter.domain.product.details.ProductPictogramme
import com.intermarche.moninter.domain.product.details.ProductPrecommande
import com.intermarche.moninter.domain.product.details.ProductPrice

// N.B. Tested in NetworkProductsDetailsRepository

fun ProductDetailsJson.toDomain() =
        ProductDetails(
                informations = ProductInformations(
                        label = informations.label,
                        pictoUrl = informations.pictoUrl,
                        sections = informations.sections.map {
                            it.toDomain()
                        }
                ),
                nutrition = ProductNutrition(
                        label = nutrition.label,
                        pictoUrl = nutrition.pictoUrl,
                        sections = nutrition.sections.map {
                            it.toDomain()
                        }
                ),
                nutriscore = ProductNutriscore(id = nutriscore.id,
                                               pictoUrl = nutriscore.pictoUrl,
                                               label = nutriscore.label,
                                               details = nutriscore.details.toDomain()),
                price = ProductPrice(
                        price = prix.price,
                        prixBarre = prix.prixBarre,
                        prixKg = prix.prixKg
                ),
                origin = origin.map {
                    it.toDomain()
                },
                global = ProductGlobalInfos(
                        blocageMercalys = global.blocageMercalys,
                        capacite = global.capacite,
                        collector = global.collector?.map {
                            it.toDomain()
                        },
                        compatibleConsigne = global.compatibleConsigne,
                        dispoPdv = global.dispoPdv,
                        ecoparticipationDeee = global.ecoparticipationDeee,
                        encombrant = global.encombrant,
                        libelle = global.libelle,
                        conditionnement = global.conditionnement,
                        images = global.images,
                        marque = global.marque,
                        infoConservation = global.infoConservation,
                        pictogrammes = global.pictogrammes.map {
                            it.toDomain()
                        }.filter { it.idCategorie == PICTOGRAM_CATEGORY_QUALITY },
                        description = global.description,
                        ean = global.ean,
                        favori = global.favori,
                        idProduit = global.idProduit,
                        idTypeStockage = global.idTypeStockage,
                        nbPiece = global.nbPiece,
                        poidsNet = global.poidsNet,
                        poidsUnite = global.poidsUnite,
                        precommande = global.precommande?.toDomain(),
                        productId = global.productId,
                        produitVirtuel = global.produitVirtuel,
                        pviIncrement = global.pviIncrement,
                        qteMaxPanier = global.qteMaxPanier,
                        stock = global.stock,
                        typeOrigine = global.typeOrigine,
                        typeProduit = global.typeProduit?.toDomain(),
                        unitePrixVente = global.unitePrixVente
                ),
                categorization = ProductCategorization(
                        idSousFamille = categorization.idSousFamille,
                        idFamille = categorization.idFamille,
                        idRayon = categorization.idRayon,
                        idUnivers = categorization.idUnivers
                ),
                advantages = avantages.map {
                    it.toDomain()
                })

private fun ProductOriginJson.toDomain() = ProductOrigin(origin = origin, raisedAt = raisedAt, killedAt = killedAt, specie = specie)

fun ProductNutriscoreDetailsJson.toDomain() = ProductNutriscoreDetails(referenceUnit = referenceUnit,
                                                                       label = label,
                                                                       percentage = percentage)

private fun ProductGlobalTypeJson.toDomain() = ProductGlobalType(code = code,
                                                                 value = value)

private fun ProductPrecommandeJson.toDomain() = ProductPrecommande(dateDebutPrecommande = dateDebutPrecommande,
                                                                   dateFinPrecommande = dateFinPrecommande,
                                                                   precommande = precommande)

fun ProductPictogrammesJson.toDomain() = ProductPictogramme(idCategorie = idCategorie,
                                                            idPicto = idPicto,
                                                            idZone = idZone,
                                                            image = image,
                                                            libelleCategorie = libelleCategorie)

fun ProductCollectorJson.toDomain() = ProductCollector(
        collectorPartenaire = collectorPartenaire,
        pictoCollector = pictoCollector,
        vignetteCollector = vignetteCollector
)

fun ProductInfoSectionsJson.toDomain() =
        ProductInfoSection(
                type = type,
                label = label,
                value = value
        )

fun ProductNutritionSectionsJson.toDomain() =
        ProductNutritionSection(
                type = type,
                label = label,
                groups = groups.toValuesList().map {
                    it.map { element ->
                        element.toDomain()
                    }
                })


fun ProductNutritionSectionsValuesJson.toDomain() = ProductNutritionSectionValue(label = label,
                                                                                 value = value.checkVal())

private fun String.checkVal(): String {
    return if (this.isEmpty()) {
        "-"
    } else this
}

fun <K, V> Map<K, V>.toValuesList(): List<V> {
    return this.map {
        it.value
    }.toList()
}

fun ProductAdvantagesJson.toDomain() =
        ProductAdvantage(
                endDate = endDate,
                remise = remise,
                maxDeclenchement = maxDeclenchement,
                beginDate = beginDate,
                categorie = categorie,
                type = type,
                value = value
        )
