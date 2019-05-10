package com.intermarche.moninter.domain.product.details

data class ProductDetails(val informations: ProductInformations?,
                          val nutrition: ProductNutrition?,
                          val nutriscore: ProductNutriscore?,
                          val price: ProductPrice?,
                          val origin: List<ProductOrigin>?,
                          val global: ProductGlobalInfos?,
                          val categorization: ProductCategorization?,
                          val advantages: List<ProductAdvantage>?)

data class ProductNutriscore(val id: String,
                             val pictoUrl: String,
                             val label: String,
                             val details: ProductNutriscoreDetails)

data class ProductNutriscoreDetails(val referenceUnit: String,
                                    val percentage: Int,
                                    val label: String)


data class ProductInformations(val label: String?,
                               val pictoUrl: String?,
                               val sections: List<ProductInfoSection>?)

data class ProductInfoSection(val type: String,
                              val label: String,
                              val value: String)

data class ProductNutrition(val label: String?,
                            val pictoUrl: String?,
                            val sections: List<ProductNutritionSection>?)

data class ProductNutritionSection(val type: String,
                                   val label: String,
                                   val groups: List<List<ProductNutritionSectionValue>>)

data class ProductNutritionSectionValue(val label: String,
                                        val value: String)

data class ProductPrice(val price: Double?,
                        val prixBarre: Double?,
                        val prixKg: Double?)

data class ProductOrigin(val raisedAt: String?,
                         val killedAt: String?,
                         val specie: String?,
                         val origin: String?)

data class ProductGlobalInfos(val blocageMercalys: String?,
                              val capacite: Int?,
                              val collector: List<ProductCollector>?,
                              val compatibleConsigne: Boolean?,
                              val dispoPdv: Boolean?,
                              val ecoparticipationDeee: Int?,
                              val encombrant: Boolean?,
                              val libelle: String?,
                              val conditionnement: String?,
                              val images: List<String>?,
                              val marque: String?,
                              val infoConservation: String?,
                              val pictogrammes: List<ProductPictogramme>?,
                              val description: String?,
                              val ean: String?,
                              val favori: Boolean?,
                              val idProduit: String?,
                              val idTypeStockage: Int?,
                              val nbPiece: Int?,
                              val poidsNet: Int?,
                              val poidsUnite: Int?,
                              val precommande: ProductPrecommande?,
                              val productId: String?,
                              val produitVirtuel: Boolean?,
                              val pviIncrement: Int?,
                              val qteMaxPanier: Int?,
                              val stock: Int?,
                              val typeOrigine: Int?,
                              val typeProduit: ProductGlobalType?,
                              val unitePrixVente: String?)

data class ProductGlobalType(val code: Boolean,
                             val value: String)

data class ProductPrecommande(val dateDebutPrecommande: String,
                              val dateFinPrecommande: String,
                              val precommande: Boolean)

data class ProductPictogramme(val idCategorie: Int?,
                              val idPicto: Int?,
                              val idZone: Int?,
                              val image: String?,
                              val libelleCategorie: String?)

data class ProductCollector(val collectorPartenaire: Boolean?,
                            val pictoCollector: String?,
                            val vignetteCollector: Int?)

data class ProductCategorization(val idSousFamille: Int?,
                                 val idFamille: Int?,
                                 val idRayon: Int?,
                                 val idUnivers: Int?)

data class ProductAdvantage(val endDate: String?,
                            val remise: Double?,
                            val maxDeclenchement: Int?,
                            val beginDate: String?,
                            val categorie: String?,
                            val type: String?,
                            val value: Int?)