package com.intermarche.moninter.data.network.store.delivery

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson
import com.intermarche.moninter.data.network.shopAnimations.ShopAnimationJson
import com.intermarche.moninter.data.network.store.delivery.DeliveryMethodJson.TimeSlotJson
import com.intermarche.moninter.data.network.store.delivery.StoreDeliveryJson.ShoppingCartJson
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.delivery.DeliveryType
import com.intermarche.moninter.domain.store.delivery.PartnerType
import org.threeten.bp.ZonedDateTime

@Keep
data class StoreDeliveryJson(
    @SerializedName("fidActive", alternate = ["loyaltyActivated"]) val isLoyaltyActive: Boolean?,
    @SerializedName(
        "codeReductionActif",
        alternate = ["discountCodeActivated"],
    ) val isDiscountActive: Boolean?,
    @SerializedName(
        "livraisonADomicile",
        alternate = ["homeDelivery"],
    ) val shipping: DeliveryMethodJson?,
    @SerializedName("drive") val drive: DeliveryMethodJson?,
    @SerializedName("drive24") val drive24: DeliveryMethodJson?,
    @SerializedName("retraitMagasin", alternate = ["storePickUp"]) val pickup: DeliveryMethodJson?,
    @SerializedName("metaData") val metaData: MetaDataStoreDeliveryJson? = null,
) {
    @Keep
    data class ShoppingCartJson(
        @SerializedName("lastSynchronizedDate") val lastSynchronizedDate: ZonedDateTime,
        @SerializedName("products") val products: List<ItemJson>,
        @SerializedName("valorisation") val valorization: ValorizationJson?,
        @SerializedName("animations") val animations: List<ShopAnimationJson>?,
        @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean?,
        @SerializedName("montantPanierTotal") val totalPrice: Double?,
        @SerializedName("detailPaniers") val detailPaniers: DetailsPaniersJson? = null,
        @SerializedName("identifiantPanier") val cartId: String? = null,
        @SerializedName("metaData") val metaData: MetaDataJson? = null,
        @SerializedName("lots") val lotProductsList: List<ItemLotJson>? = null,
        @SerializedName("isPresentAlcoholProduct") val isPresentAlcoholProduct: Boolean? = null,
    ) {

        @Keep
        data class ItemJson(
            @SerializedName("product") val product: ProductJson,
            @SerializedName("quantity") val quantity: Int,
            @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean,
            @SerializedName("montant") val price: Double?,
            @SerializedName("commentaire") val comment: String?,
        )

        @Keep
        data class ItemLotJson(
            @SerializedName("quantity") val quantity: Int,
            @SerializedName("produitEan13") val productId: String,
            @SerializedName("typeLot") val typeLot: Product.LotType,
        )

        @Keep
        data class ValorizationJson(
            @SerializedName("montantTotalBRI") val totalDiscount: Double,
            @SerializedName("statutCalculBRI") val totalDiscountStatus: String,
            @SerializedName("montantTotalFID") val totalLoyaltyCardBenefit: Double,
            @SerializedName("statutCalculFID") val totalLoyaltyCardBenefitStatus: String,
            @SerializedName("collectors") val collectors: List<CollectorJson>,
        )

        @Keep
        data class CollectorJson(
            @SerializedName("idCollector") val collectorId: Int,
            @SerializedName("libelleVignette") val libelleCollector: String,
            @SerializedName("nbVignette") val vignetteNumber: Int,
            @SerializedName("pictoCollector") val vignettePicto: String?,
        )

        @Keep
        data class MetaDataJson(
            @SerializedName("valid") val valid: List<String>? = emptyList(),
            @SerializedName("invalid") val invalid: CheckoutConflictsJson,
        )

        @Keep
        data class CheckoutConflictsJson(
            @SerializedName("avantage") val invalidAdvantagesProducts: List<String> = emptyList(),
            @SerializedName("indisponible") val unavailableProducts: List<String> = emptyList(),
            @SerializedName("stock") val noStockProducts: List<String> = emptyList(),
            @SerializedName("stockPartiel") val stockChanged: List<String> = emptyList(),
        )

        @Keep
        data class DetailsPaniersJson(
            @SerializedName("mkp") val markertPlaceCart: CartInfoJson?,
            @SerializedName("pdv") val pdvCartJson: CartInfoJson?,
        )

        @Keep
        data class CartInfoJson(
            @SerializedName("montantTotalPanier") val montantTotalPanier: Double?,
            @SerializedName("nombreArticles") val nombreArticles: Int?,
            @SerializedName("valorisation") val valorisation: CartValorizationJson?,
        )

        @Keep
        data class CartValorizationJson(
            @SerializedName("collectors") val collectors: List<CollectorJson>?,
            @SerializedName("montantTotalBRI") val montantTotalBRI: Double?,
            @SerializedName("montantTotalFID") val montantTotalFID: Double?,
            @SerializedName("statutCalculBRI") val statutCalculBRI: String?,
            @SerializedName("statutCalculCollectors") val statutCalculCollectors: String?,
            @SerializedName("statutCalculFID") val statutCalculFID: String?,
        )
    }
}

@Keep
data class MetaDataStoreDeliveryJson(
    @SerializedName("invalid") val invalid: InvalidMetaDataStoreDeliveryJson?,
    @SerializedName("statuts") val status: StoreDeliveryStatusDataJson?,
)

@Keep
data class InvalidMetaDataStoreDeliveryJson(
    @SerializedName("panier") val shoppingCartJson: ShoppingCartJson?,
)

@Keep
data class StoreDeliveryStatusDataJson(
    @SerializedName("fid") val fidStoreDelivery: String?,
    @SerializedName("promos") val promoStoreDelivery: String?,
)

@Keep
data class DeliveryMethodJson(
    @SerializedName("typeLivraison", alternate = ["deliveryType"]) val deliveryType: DeliveryType?,
    @SerializedName("etatService", alternate = ["serviceStatus"]) val serviceStatus: String?,
    @SerializedName("fraisVolume", alternate = ["volumeCosts"]) val volumeFees: Double?,
    @SerializedName("fraisHabitation", alternate = ["housingCosts"]) val locationFees: Double?,
    @SerializedName(
        "montantMinimumCommande",
        alternate = ["minimumOrderAmount"],
    ) val minAmount: Double = 0.0,
    @SerializedName(
        "messagePremiereLivraison",
        alternate = ["firstDeliveryMessage"],
    ) val firstDeliveryMsg: String?,
    @SerializedName(
        "seuilPanierPetit",
        alternate = ["smallCartThreshold"],
    ) val smallCartThreshold: Int?,
    @SerializedName("seuilPanierGros", alternate = ["bigCartThreshold"]) val bigCartThreshold: Int?,
    @SerializedName(
        "tarificationNormalePanierPetit",
        alternate = ["smallCartNormalPricing"],
    ) val smallCartNormalPricing: Double?,
    @SerializedName(
        "tarificationNormalePanierNormal",
        alternate = ["normalCartNormalPricing"],
    ) val normalCartNormalPricing: Double?,
    @SerializedName(
        "tarificationNormalePanierGros",
        alternate = ["bigCartNormalPricing"],
    ) val bigCartNormalPricing: Double?,
    @SerializedName(
        "tarificationMajoreePanierPetit",
        alternate = ["smallCartEnhancedPricing"],
    ) val smallCartIncreasedPricing: Double?,
    @SerializedName(
        "tarificationMajoreePanierNormal",
        alternate = ["normalCartEnhancedPricing"],
    ) val normalCartIncreasedPricing: Double?,
    @SerializedName(
        "tarificationMajoreePanierGros",
        alternate = ["bigCartEnhancedPricing"],
    ) val bigCartIncreasedPricing: Double?,
    @SerializedName(
        "tarificationPromoPanierPetit",
        alternate = ["smallCartPromoPricing"],
    ) val smallCartPromoPricing: Double?,
    @SerializedName(
        "tarificationPromoPanierNormal",
        alternate = ["normalCartPromoPricing"],
    ) val normalCartPromoPricing: Double?,
    @SerializedName(
        "tarificationPromoPanierGros",
        alternate = ["bigCartPromoPricing"],
    ) val bigCartPromoPricing: Double?,
    @SerializedName(
        "montantSurcoutHabitationActif",
        alternate = ["housingExtraCostAmountEnabled"],
    ) val hasLocationExtraCost: Boolean?,
    @SerializedName(
        "montantSurcoutHabitation",
        alternate = ["housingExtraCostAmount"],
    ) val locationExtraCostAmount: Double?,
    @SerializedName("typeEtage", alternate = ["floorType"]) val floorType: Int?,
    @SerializedName(
        "montantSurcoutVolumeActif",
        alternate = ["volumeExtraCostAmountEnabled"],
    ) val hasVolumeExtraCost: Boolean?,
    @SerializedName(
        "montantSurcoutVolume",
        alternate = ["volumeExtraCostAmount"],
    ) val volumeExtraCostAmount: Double?,
    @SerializedName("volumeSurcout", alternate = ["extraCostVolume"]) val volumeExtraCost: Int?,
    @SerializedName("jours", alternate = ["days"]) val daysList: List<DayJson>?,
    @SerializedName(
        "paiementsDisponibles",
        alternate = ["availablePaymentTypes"],
    ) val paymentsList: List<PaymentOptionJson>?,
    @SerializedName("exceptionalPaymentTypes")
    val exceptionalPaymentTypes: List<PaymentOptionJson>?,
    @SerializedName("parkingMobileActif") val hasMobileParking: Boolean?,
    @SerializedName("isMovingForThePlanet") val isMovingForThePlanet: Boolean?,
    @SerializedName(
        "carrierMetaData",
        alternate = ["providerMetaData"],
    ) val serviceProviderMetaDataJson: List<ServiceProvideMetaDataJson>? = null,
) {

    @Keep
    data class PaymentOptionJson(
        @SerializedName(
            "moyenDePaiement",
            alternate = ["paymentMethod"],
        ) val paymentMethod: String?,
        @SerializedName("typeDePaiement", alternate = ["paymentType"]) val type: String?,
        @SerializedName(
            "blocageMontantCommandeActif",
            alternate = ["blockingOnOrderAmountEnabled"],
        ) val isBlockingOrderAmount: Boolean?,
        @SerializedName(
            "montantMaxCommande",
            alternate = ["orderMaxAmount"],
        ) val maxOrderAmount: Double?,
        @SerializedName(
            "blocageMontantPremiereCommandeActif",
            alternate = ["blockingOnFirstOrderAmountEnabled"],
        ) val isBlockingFirstOrderAmount: Boolean?,
        @SerializedName(
            "montantMaxPremiereCommande",
            alternate = ["firstOrderMaxAmount"],
        ) val maxFirstOrderAmount: Double?,
        @SerializedName(
            "blocageMontantAlcoolActif",
            alternate = ["blockingOnAlcoholAmountEnabled"],
        ) val isBlockingAlcoholOrderAmount: Boolean?,
        @SerializedName(
            "montantMaxAlcool",
            alternate = ["alcoholMaxAmount"],
        ) val maxAlcoholOrderAmount: Double?,
        @SerializedName(
            "cartesDisponibles",
            alternate = ["availableCards"],
        ) val paymentCardsList: List<String>?,
        @SerializedName("exceptionalPayment") val exceptionalPayment: Boolean,
    )

    @Keep
    data class DayJson(
        @SerializedName("date") val date: String,
        @SerializedName("creneaux", alternate = ["timeSlots"]) val timeSlots: List<TimeSlotJson>?,
    )

    @Keep
    data class TimeSlotJson(
        @SerializedName(
            "heureDebut",
            alternate = ["deliveryTimeSlotStartDateTime"],
        ) val start: String?,
        @SerializedName("heureFin", alternate = ["deliveryTimeSlotEndDateTime"]) val end: String?,
        @SerializedName("idCreneau", alternate = ["timeSlotId"]) val id: Int,
        @SerializedName("frais", alternate = ["costs"]) val fees: Double?,
        @SerializedName("fraisMin", alternate = ["minimumCosts"]) val feesMin: Double? = null,
        @SerializedName(
            "prestataires",
            alternate = ["deliveryProvider"],
        ) val serviceProviderJson: List<ServiceProviderJson>? = null,
        @SerializedName("typePeriode", alternate = ["periodType"]) val type: String?,
        @SerializedName("statut", alternate = ["status"]) val status: String?,
        @SerializedName(
            "rayons",
            alternate = ["saleDepartments"],
        ) val rayonJson: List<RayonJson>? = emptyList(),
        @SerializedName("fraisOfferts", alternate = ["costsOffered"]) val freeShipping: Boolean?,
    )

    @Keep
    data class ServiceProviderJson(
        @SerializedName("id", alternate = ["deliveryProviderId"]) val id: String,
        @SerializedName("fraisMin") val feesMin: Double?,
        @SerializedName("privateData") val privateData: String?,
        @SerializedName("deliveryCost") val deliveryCost: DeliveryCostJson?,
    )

    @Keep
    data class ServiceProvideMetaDataJson(
        @SerializedName("id") val idServiceProvider: String,
        @SerializedName("logoUrl") val image: String?,
        @SerializedName("libelleMobile", alternate = ["mobileLabel"]) val label: String?,
        @SerializedName(
            "descriptionMobile",
            alternate = ["mobileDescription"],
        ) val description: String?,
        @SerializedName(
            "typePrestataire",
            alternate = ["providerType"],
        ) val partnerType: PartnerType?,
    )

    @Keep
    data class RayonJson(
        @SerializedName("id") val id: Int,
        @SerializedName("libelle", alternate = ["label"]) val labelRayon: String?,
        @SerializedName("produits", alternate = ["items"]) val productsIds: List<String>?,
        @SerializedName("status") val status: String?,
    )

    @Keep
    enum class StatusRayonJson {
        OUVERT, FERME
    }

    @Keep
    data class DeliveryCostJson(
        @SerializedName("housingExtraTax") val locationFees: Double?,
        @SerializedName("volumeExtraTax") val volumeFees: Double?,
        @SerializedName("totalCost") val totalCost: Double?,
        @SerializedName("cost") val cost: Double?,
    )
}

@Keep
data class OrderResponseJson(
    @SerializedName("numeroCommande") val orderNumber: String?,
    @SerializedName("url") val url: String?,
)

@Keep
data class NextTimeSlotJson(
    @SerializedName("date") val date: String,
    @SerializedName("creneau") val timeSlots: TimeSlotJson,
    @SerializedName("typeLivraison") val deliveryType: DeliveryType?,
    @SerializedName("firstOrderDelivery") val firstOrderFreeDelivery: Boolean?,
    @SerializedName("freeDeliveryThresholdAmount") val freeDeliveryThresholdAmount: Double?,
    @SerializedName("existExtraCost") val existExtraCost: Boolean?,
    @SerializedName("existIncreasedPricing") val existIncreasedPricing: Boolean?,
)
