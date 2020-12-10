package com.intermarche.moninter.data.network.store.delivery

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson
import com.intermarche.moninter.data.network.cart.ShoppingCartSynchronizeResponseJson.ShoppingCartJson.MetaDataJson
import com.intermarche.moninter.data.network.store.delivery.DeliveryMethodJson.TimeSlotJson
import com.intermarche.moninter.domain.store.delivery.PartnerType

data class StoreDeliveryJson(
        @SerializedName("fidActive") val isLoyaltyActive: Boolean?,
        @SerializedName("codeReductionActif") val isDiscountActive: Boolean?,
        @SerializedName("livraisonADomicile") val shipping: DeliveryMethodJson?,
        @SerializedName("drive") val drive: DeliveryMethodJson?,
        @SerializedName("drive24") val drive24: DeliveryMethodJson?,
        @SerializedName("retraitMagasin") val pickup: DeliveryMethodJson?,
        @SerializedName("metaData") val metaData: MetaDataStoreDeliveryJson? = null)

data class MetaDataStoreDeliveryJson(
        @SerializedName("invalid") val invalid: InvalidMetaDataStoreDeliveryJson?,
        @SerializedName("statuts") val status: StoreDeliveryStatusDataJson?
)

data class InvalidMetaDataStoreDeliveryJson(@SerializedName("panier") val shoppingCartJson: ShoppingCartJson?)

data class StoreDeliveryStatusDataJson(
        @SerializedName("fid") val fidStoreDelivery: String?,
        @SerializedName("promos") val promoStoreDelivery: String?
)

data class DeliveryMethodJson(
        @SerializedName("typeLivraison") val deliveryType: String,
        @SerializedName("etatService") val serviceStatus: String?,
        @SerializedName("fraisVolume") val volumeFees: Double?,
        @SerializedName("fraisHabitation") val locationFees: Double?,
        @SerializedName("montantMinimumCommande") val minAmount: Double = 0.0,
        @SerializedName("messagePremiereLivraison") val firstDeliveryMsg: String?,
        @SerializedName("seuilPanierPetit") val smallCartThreshold: Int?,
        @SerializedName("seuilPanierGros") val bigCartThreshold: Int?,
        @SerializedName("tarificationNormalePanierPetit") val smallCartNormalPricing: Double?,
        @SerializedName("tarificationNormalePanierNormal") val normalCartNormalPricing: Double?,
        @SerializedName("tarificationNormalePanierGros") val bigCartNormalPricing: Double?,
        @SerializedName("tarificationMajoreePanierPetit") val smallCartIncreasedPricing: Double?,
        @SerializedName("tarificationMajoreePanierNormal") val normalCartIncreasedPricing: Double?,
        @SerializedName("tarificationMajoreePanierGros") val bigCartIncreasedPricing: Double?,
        @SerializedName("tarificationPromoPanierPetit") val smallCartPromoPricing: Double?,
        @SerializedName("tarificationPromoPanierNormal") val normalCartPromoPricing: Double?,
        @SerializedName("tarificationPromoPanierGros") val bigCartPromoPricing: Double?,
        @SerializedName("montantSurcoutHabitationActif") val hasLocationExtraCost: Boolean?,
        @SerializedName("montantSurcoutHabitation") val locationExtraCostAmount: Double?,
        @SerializedName("typeEtage") val floorType: Int?,
        @SerializedName("montantSurcoutVolumeActif") val hasVolumeExtraCost: Boolean?,
        @SerializedName("montantSurcoutVolume") val volumeExtraCostAmount: Double?,
        @SerializedName("volumeSurcout") val volumeExtraCost: Int?,
        @SerializedName("jours") val daysList: List<DayJson>?,
        @SerializedName("paiementsDisponibles") val paymentsList: List<PaymentOptionJson>?,
        @SerializedName("parkingMobileActif") val hasMobileParking: Boolean?,
        @SerializedName("carrierMetaData") val serviceProviderMetaDataJson: List<ServiceProvideMetaDataJson>? = null) {


    data class PaymentOptionJson(@SerializedName("moyenDePaiement") val paymentMethod: String,
                                 @SerializedName("typeDePaiement") val type: String,
                                 @SerializedName("blocageMontantCommandeActif") val isBlockingOrderAmount: Boolean?,
                                 @SerializedName("montantMaxCommande") val maxOrderAmount: Double?,
                                 @SerializedName("blocageMontantPremiereCommandeActif") val isBlockingFirstOrderAmount: Boolean?,
                                 @SerializedName("montantMaxPremiereCommande") val maxFirstOrderAmount: Double?,
                                 @SerializedName("blocageMontantAlcoolActif") val isBlockingAlcoholOrderAmount: Boolean?,
                                 @SerializedName("montantMaxAlcool") val maxAlcoholOrderAmount: Double?,
                                 @SerializedName("cartesDisponibles") val paymentCardsList: List<String>?)

    data class DayJson(@SerializedName("date") val date: String,
                       @SerializedName("creneaux") val timeSlots: List<TimeSlotJson>?)

    data class TimeSlotJson(@SerializedName("heureDebut") val start: String?,
                            @SerializedName("heureFin") val end: String?,
                            @SerializedName("idCreneau") val id: Int,
                            @SerializedName("frais") val fees: Double?,
                            @SerializedName("fraisMin") val feesMin: Double? = null,
                            @SerializedName("prestataires") val serviceProviderJson: List<ServiceProviderJson>? = null,
                            @SerializedName("typePeriode") val type: String?,
                            @SerializedName("statut") val status: String?,
                            @SerializedName("rayons") val rayonJson: List<RayonJson> = emptyList(),
                            @SerializedName("fraisOfferts") val freeShipping: Boolean?)

    data class ServiceProviderJson(
            @SerializedName("id") val id: String,
            @SerializedName("fraisMin") val feesMin: Double?,
            @SerializedName("privateData") val privateData: String?,
            @SerializedName("deliveryCost") val deliveryCost: DeliveryCostJson?)

    data class ServiceProvideMetaDataJson(
            @SerializedName("id") val idServiceProvider: String,
            @SerializedName("logoUrl") val image: String?,
            @SerializedName("libelleMobile") val label: String?,
            @SerializedName("descriptionMobile") val description: String?,
            @SerializedName("typePrestataire") val partnerType: PartnerType?
    )

    data class RayonJson(@SerializedName("id") val id: Int,
                         @SerializedName("libelle") val labelRayon: String?,
                         @SerializedName("produits") val productsIds: List<String>?,
                         @SerializedName("status") val status: String?)

    enum class StatusRayonJson {
        OUVERT, FERME
    }

    data class DeliveryCostJson(@SerializedName("housingExtraTax") val locationFees: Double?,
                                @SerializedName("volumeExtraTax") val volumeFees: Double?,
                                @SerializedName("totalCost") val totalCost: Double?,
                                @SerializedName("cost") val cost: Double?)
}


data class OrderResponseJson(@SerializedName("numeroCommande") val orderNumber: String?,
                             @SerializedName("url") val url: String?)

data class NextTimeSlotJson(
        @SerializedName("date") val date: String,
        @SerializedName("creneau") val timeSlots: TimeSlotJson,
        @SerializedName("typeLivraison") val deliveryType: String?)


