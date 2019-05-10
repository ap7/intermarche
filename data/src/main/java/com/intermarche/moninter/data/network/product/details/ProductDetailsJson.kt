package com.intermarche.moninter.data.network.product.details

import com.google.gson.annotations.SerializedName

data class ProductDetailsJson(@SerializedName("informations") val informations: ProductInformationsJson,
                              @SerializedName("nutrition") val nutrition: ProductNutritionJson,
                              @SerializedName("nutriscore") val nutriscore: ProductNutriscoreJson,
                              @SerializedName("prix") val prix: ProductPriceJson,
                              @SerializedName("origine") val origin: List<ProductOriginJson>,
                              @SerializedName("global") val global: ProductGlobalJson,
                              @SerializedName("categorisation") val categorization: ProductCategorizationJson,
                              @SerializedName("avantages") val avantages: List<ProductAdvantagesJson>)

data class ProductInformationsJson(@SerializedName("label") val label: String,
                                   @SerializedName("picto") val pictoUrl: String,
                                   @SerializedName("section") val sections: List<ProductInfoSectionsJson>)

data class ProductInfoSectionsJson(@SerializedName("type") val type: String,
                                   @SerializedName("label") val label: String,
                                   @SerializedName("value") val value: String)

data class ProductNutritionJson(@SerializedName("label") val label: String,
                                @SerializedName("picto") val pictoUrl: String,
                                @SerializedName("section") val sections: List<ProductNutritionSectionsJson>)

data class ProductNutriscoreJson(@SerializedName("id") val id: String,
                                 @SerializedName("image") val pictoUrl: String,
                                 @SerializedName("label") val label: String,
                                 @SerializedName("detail") val details: ProductNutriscoreDetailsJson)

data class ProductNutriscoreDetailsJson(@SerializedName("referenceUnit") val referenceUnit: String,
                                        @SerializedName("percentage") val percentage: Int,
                                        @SerializedName("label") val label: String)

data class ProductNutritionSectionsJson(@SerializedName("type") val type: String,
                                        @SerializedName("label") val label: String,
                                        @SerializedName("groups") val groups: Map<String, List<ProductNutritionSectionsValuesJson>>)


data class ProductNutritionSectionsValuesJson(@SerializedName("label") val label: String,
                                              @SerializedName("value") val value: String)

data class ProductPriceJson(@SerializedName("prix") val price: Double,
                            @SerializedName("prixBarre") val prixBarre: Double,
                            @SerializedName("prixKg") val prixKg: Double)

data class ProductOriginJson(@SerializedName("eleveEn") val raisedAt: String,
                             @SerializedName("abattuEn") val killedAt: String,
                             @SerializedName("variete") val specie: String,
                             @SerializedName("origine") val origin: String)

data class ProductGlobalJson(@SerializedName("blocageMercalys") val blocageMercalys: String,
                             @SerializedName("capacite") val capacite: Int,
                             @SerializedName("collector") val collector: List<ProductCollectorJson>?,
                             @SerializedName("compatibleConsigne") val compatibleConsigne: Boolean,
                             @SerializedName("dispoPdv") val dispoPdv: Boolean,
                             @SerializedName("ecoparticipationDeee") val ecoparticipationDeee: Int,
                             @SerializedName("encombrant") val encombrant: Boolean,
                             @SerializedName("libelle") val libelle: String,
                             @SerializedName("conditionnement") val conditionnement: String,
                             @SerializedName("images") val images: List<String>,
                             @SerializedName("marque") val marque: String,
                             @SerializedName("infoConservation") val infoConservation: String,
                             @SerializedName("pictogrammes") val pictogrammes: List<ProductPictogrammesJson>,
                             @SerializedName("description") val description: String,
                             @SerializedName("ean") val ean: String,
                             @SerializedName("favori") val favori: Boolean,
                             @SerializedName("idProduit") val idProduit: String,
                             @SerializedName("idTypeStockage") val idTypeStockage: Int,
                             @SerializedName("nbPiece") val nbPiece: Int,
                             @SerializedName("poidsNet") val poidsNet: Int,
                             @SerializedName("poidsUnite") val poidsUnite: Int,
                             @SerializedName("precommande") val precommande: ProductPrecommandeJson?,
                             @SerializedName("productId") val productId: String,
                             @SerializedName("produitVirtuel") val produitVirtuel: Boolean,
                             @SerializedName("pviIncrement") val pviIncrement: Int,
                             @SerializedName("qteMaxPanier") val qteMaxPanier: Int,
                             @SerializedName("stock") val stock: Int,
                             @SerializedName("typeOrigine") val typeOrigine: Int,
                             @SerializedName("typeProduit") val typeProduit: ProductGlobalTypeJson?,
                             @SerializedName("unitePrixVente") val unitePrixVente: String)

data class ProductGlobalTypeJson(@SerializedName("code") val code: Boolean,
                                 @SerializedName("value") val value: String)

data class ProductPrecommandeJson(@SerializedName("dateDebutPrecommande") val dateDebutPrecommande: String,
                                  @SerializedName("dateFinPrecommande") val dateFinPrecommande: String,
                                  @SerializedName("precommande") val precommande: Boolean)

data class ProductPictogrammesJson(@SerializedName("idCategorie") val idCategorie: Int,
                                   @SerializedName("idPicto") val idPicto: Int,
                                   @SerializedName("idZone") val idZone: Int,
                                   @SerializedName("image") val image: String,
                                   @SerializedName("libelleCategorie") val libelleCategorie: String)

data class ProductCollectorJson(@SerializedName("collectorPartenaire") val collectorPartenaire: Boolean,
                                @SerializedName("pictoCollector") val pictoCollector: String,
                                @SerializedName("vignetteCollector") val vignetteCollector: Int)

data class ProductCategorizationJson(@SerializedName("idSousFamille") val idSousFamille: Int,
                                     @SerializedName("idFamille") val idFamille: Int,
                                     @SerializedName("idRayon") val idRayon: Int,
                                     @SerializedName("idUnivers") val idUnivers: Int)

data class ProductAdvantagesJson(@SerializedName("dateFin") val endDate: String,
                                 @SerializedName("remise") val remise: Double,
                                 @SerializedName("maxDeclenchement") val maxDeclenchement: Int,
                                 @SerializedName("dateDebut") val beginDate: String,
                                 @SerializedName("categorie") val categorie: String,
                                 @SerializedName("type") val type: String,
                                 @SerializedName("valeur") val value: Int)
