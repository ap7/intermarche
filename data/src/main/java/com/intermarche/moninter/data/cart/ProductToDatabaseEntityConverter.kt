package com.intermarche.moninter.data.cart

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.cart.BenefitCategoryEntity.BUNDLE_DISCOUNT
import com.intermarche.moninter.data.cart.BenefitCategoryEntity.GOOD_DEAL
import com.intermarche.moninter.data.cart.BenefitCategoryEntity.IMMEDIATE_REDUCTION
import com.intermarche.moninter.data.cart.BenefitCategoryEntity.LOYALTY_CARD_BENEFIT
import com.intermarche.moninter.data.cart.BenefitCategoryEntity.PROSPECTUS_BENEFIT
import com.intermarche.moninter.data.cart.BenefitTypeEntity.AMOUNT
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.BundleDiscount.Type
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.Delivery
import com.intermarche.moninter.domain.product.GoodDealBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.Collector
import com.intermarche.moninter.domain.product.Product.Pictogram
import com.intermarche.moninter.domain.product.Product.ProductType
import com.intermarche.moninter.domain.product.ProductMarketPlace
import com.intermarche.moninter.domain.product.ProspectusBenefit
import com.intermarche.moninter.domain.product.SimilarOffer
import com.intermarche.moninter.domain.product.Vendeur
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import org.threeten.bp.ZonedDateTime

class ProductToDatabaseEntityConverter(private val gson: Gson) {
    fun toJson(product: Product): String = gson.toJson(product.asEntity())

    fun fromJson(productJson: String): Product = gson.fromJson(productJson, ProductEntity::class.java).asDomain(FeatureFlippingConfig.isEnCeMomentEnabled())
}

private fun ProductEntity.asDomain(isCurrentBenefitEnabled: Boolean = false) = Product(
        idProduit = ean13,
        idProduitNtf = idProductNtf,
        privateData = privateData,
        type = type,
        benefits = benefits.map { it.fromBenefitEntity(isCurrentBenefitEnabled) },
        benefitsJson = benefitsJson,
        brand = brand,
        collector = collector?.fromCollectorEntity(),
        conditioning = conditioning,
        familyId = familyId,
        firstQuantityIncrement = firstQuantityIncrement,
        imageUrl = imageUrl,
        imageUrls = imageUrls,
        initialPrice = initialPrice,
        isAvailableInStore = isAvailableInStore,
        isCumbersome = isCumbersome,
        isSubstitutable = isSubstitutable,
        label = label,
        maxQuantityIncrementCount = maxQuantityIncrementCount,
        pictograms = pictograms.map { it.fromPictogramEntity() },
        pricePerUnit = pricePerUnit,
        priceUnitLabel = priceUnitLabel,
        quantityIncrement = quantityIncrement,
        shelveId = shelveId,
        stock = stock,
        universeId = universeId,
        volume = volume,
        productOrigin = productOrigin,
        offers = offers,
        isMarketPlace = marketPlace != null,
        marketPlace = marketPlace?.asDomaine(),
        libelleGrammage = libelleGrammage,
        isPresentAlcoholProduct = isPresentAlcoholProduct,
        weightUnit = weightUnit,
        itemId = itemId,
        itemParentId = itemParentId
)

private fun Product.asEntity() = ProductEntity(
        ean13 = idProduit,
        privateData = privateData,
        idProductNtf = idProduitNtf,
        type = type,
        benefits = benefits.map { it.toBenefitEntity() },
        benefitsJson = benefitsJson,
        brand = brand,
        collector = collector?.toCollectorEntity(),
        conditioning = conditioning,
        familyId = familyId,
        firstQuantityIncrement = firstQuantityIncrement,
        imageUrl = imageUrl,
        imageUrls = imageUrls,
        initialPrice = initialPrice,
        isAvailableInStore = isAvailableInStore,
        isCumbersome = isCumbersome,
        isSubstitutable = isSubstitutable,
        label = label,
        maxQuantityIncrementCount = maxQuantityIncrementCount,
        pictograms = pictograms.map { it.toPictogramEntity() },
        pricePerUnit = pricePerUnit,
        priceUnitLabel = priceUnitLabel,
        quantityIncrement = quantityIncrement,
        shelveId = shelveId,
        stock = stock,
        universeId = universeId,
        volume = volume,
        productOrigin = productOrigin,
        offers = offers,
        catalog = if (marketPlace != null) "MKP" else "PDV",
        marketPlace = marketPlace?.asEntity(),
        libelleGrammage = libelleGrammage,
        isPresentAlcoholProduct = isPresentAlcoholProduct,
        weightUnit = weightUnit,
        itemId = itemId,
        itemParentId = itemParentId
)

data class SimilarOfferEntity(val bestOffer: Boolean,
                              val delivery: Delivery?,
                              val offerId: String?,
                              val itemId: String? = null,
                              val itemParentId: String? = null,
                              val price: Double,
                              val amount: Double?,
                              val state: String?,
                              val seller: Vendeur?,
                              val prixBarre: Double?,
                              val quantity: Int = 0,
                              val stock: Int?,
                              val benefits: List<BenefitEntity>?)

data class ProductMarketPlaceEntity(val delivery: Delivery?,
                                    val offerId: String?,
                                    val offers: List<SimilarOfferEntity>?,
                                    val state: String?,
                                    val benefits: List<BenefitEntity>?,
                                    val seller: Vendeur?)

fun SimilarOffer.asEntity(): SimilarOfferEntity {
    return SimilarOfferEntity(bestOffer, delivery, offerId, itemId, itemParentId, price, amount, state, seller, prixBarre, quantity, stock, benefits?.map { it.toBenefitEntity() })
}

fun ProductMarketPlace.asEntity(): ProductMarketPlaceEntity {
    return ProductMarketPlaceEntity(delivery, offerId, offers = offers?.map { it.asEntity() }, seller = seller, state = state, benefits = benefits?.map { it.toBenefitEntity() })
}

fun SimilarOfferEntity.asDomaine(): SimilarOffer {
    return SimilarOffer(bestOffer, itemId, itemParentId, delivery, offerId, price, amount, state, seller, prixBarre, quantity, stock, benefits?.map { it.fromBenefitEntity() })

}

fun ProductMarketPlaceEntity.asDomaine(): ProductMarketPlace {
    return ProductMarketPlace(delivery, offerId, offers = offers?.map { it.asDomaine() }, seller = seller, state = state, benefits = benefits?.map { it.fromBenefitEntity() })

}

private fun Pictogram.toPictogramEntity() = PictogramEntity(
        id = id,
        imageUrl = imageUrl,
        idCategory = idCategory,
        idZone = idZone,
        labelCategory = labelCategory,
        tooltip = tooltip
)

private fun PictogramEntity.fromPictogramEntity() = Pictogram(
        id = id,
        imageUrl = imageUrl,
        idCategory = idCategory,
        idZone = idZone,
        labelCategory = labelCategory,
        tooltip = tooltip
)


private fun Collector.toCollectorEntity() = CollectorEntity(
        collectorLabel = collectorLabel,
        collectorIcon = collectorIcon,
        collectorPoint = collectorPoint
)

private fun CollectorEntity.fromCollectorEntity() = Collector(
        collectorLabel = collectorLabel,
        collectorIcon = collectorIcon,
        collectorPoint = collectorPoint
)

private fun Benefit.toBenefitEntity(): BenefitEntity = when (this) {

    is ProspectusBenefit, is CurrentlyBenefit -> BenefitEntity(
            category = PROSPECTUS_BENEFIT,
            maxAllowedProductCount = this.maxAllowedProductCount,
            expirationDate = expirationDate,
            notOutOfDate = notOutOfDate,
            startDate = startDate
    )

    is GoodDealBenefit -> BenefitEntity(
            category = GOOD_DEAL,
            maxAllowedProductCount = this.maxAllowedProductCount,
            expirationDate = expirationDate,
            notOutOfDate = notOutOfDate,
            startDate = startDate
    )

    is LoyaltyCardBenefit -> BenefitEntity(
            category = LOYALTY_CARD_BENEFIT,
            type = type.toEntity(),
            value = value,
            maxAllowedProductCount = maxAllowedProductCount,
            expirationDate = expirationDate,
            amount = amount,
            notOutOfDate = notOutOfDate,
            startDate = startDate
    )

    is ImmediateReduction -> BenefitEntity(
            category = IMMEDIATE_REDUCTION,
            type = type.toEntity(),
            value = value,
            amount = amount,
            maxAllowedProductCount = maxAllowedProductCount,
            expirationDate = expirationDate,
            notOutOfDate = notOutOfDate,
            startDate = startDate
    )

    is BundleDiscount -> BenefitEntity(
            category = BUNDLE_DISCOUNT,
            type = type.toEntity(),
            expirationDate = expirationDate,
            bundleSize = bundleSize,
            maxAllowedProductCount = maxAllowedCount,
            amount = amount,
            value = value,
            notOutOfDate = notOutOfDate,
            startDate = startDate
    )


    else -> throw IllegalStateException("Unmapped benefit class")
}

private fun BenefitEntity.fromBenefitEntity(isCurrentBenefitEnabled: Boolean = false): Benefit = when (this.category) {
    PROSPECTUS_BENEFIT -> if (isCurrentBenefitEnabled) CurrentlyBenefit(maxAllowedProductCount, expirationDate, notOutOfDate = notOutOfDate, startDate = startDate) else ProspectusBenefit(maxAllowedProductCount, expirationDate, notOutOfDate = notOutOfDate, startDate = startDate)
    LOYALTY_CARD_BENEFIT -> LoyaltyCardBenefit(type.toDomain(), value, amount, maxAllowedProductCount, expirationDate, notOutOfDate = notOutOfDate, startDate = startDate)
    IMMEDIATE_REDUCTION -> ImmediateReduction(type.toDomain(), value, amount, maxAllowedProductCount, expirationDate, notOutOfDate = notOutOfDate, startDate = startDate)
    BUNDLE_DISCOUNT -> BundleDiscount(type.toBundleDomain(), value, amount, bundleSize, maxAllowedProductCount, expirationDate, notOutOfDate = notOutOfDate, startDate = startDate)
    GOOD_DEAL -> GoodDealBenefit(maxAllowedProductCount, expirationDate, notOutOfDate = notOutOfDate, startDate = startDate)

}

private fun BenefitType.toEntity(): BenefitTypeEntity = when (this) {
    BenefitType.AMOUNT -> BenefitTypeEntity.AMOUNT
    BenefitType.PERCENTAGE -> BenefitTypeEntity.PERCENTAGE
}

private fun BenefitTypeEntity.toDomain(): BenefitType = when (this) {
    BenefitTypeEntity.AMOUNT -> BenefitType.AMOUNT
    BenefitTypeEntity.PERCENTAGE -> BenefitType.PERCENTAGE
    BenefitTypeEntity.UNIT -> throw IllegalStateException("Mapping error : this type is not possible for the given Benefit kind")
}


private fun BenefitTypeEntity.toBundleDomain(): Type = when (this) {
    BenefitTypeEntity.AMOUNT -> Type.AMOUNT
    BenefitTypeEntity.PERCENTAGE -> Type.PERCENTAGE
    BenefitTypeEntity.UNIT -> Type.UNIT
}

private fun Type.toEntity(): BenefitTypeEntity = when (this) {
    Type.AMOUNT -> BenefitTypeEntity.AMOUNT
    Type.PERCENTAGE -> BenefitTypeEntity.PERCENTAGE
    Type.UNIT -> BenefitTypeEntity.UNIT
}


data class ProductEntity(
        @SerializedName("idProduit") val ean13: String,
        @SerializedName("identifier") val idProductNtf: String?,
        @SerializedName("brand") val brand: String?,
        @SerializedName("label") val label: String,
        @SerializedName("conditioning") val conditioning: String?,
        @SerializedName("volume") val volume: Int,
        @SerializedName("initialPrice") val initialPrice: Double,
        @SerializedName("pricePerUnit") val pricePerUnit: Double?,
        @SerializedName("priceUnitLabel") val priceUnitLabel: String?,
        @SerializedName("firstQuantityIncrement") val firstQuantityIncrement: Int,
        @SerializedName("quantityIncrement") val quantityIncrement: Int,
        @SerializedName("maxQuantityIncrementCount") val maxQuantityIncrementCount: Int,
        @SerializedName("stock") val stock: Int,
        @SerializedName("isSubstitutable") val isSubstitutable: Boolean = true,
        @SerializedName("type") val type: ProductType?,
        @SerializedName("imageUrl") val imageUrl: String?,
        @SerializedName("imageUrls") val imageUrls: List<String>?,
        @SerializedName("privateData") val privateData: String?,
        @SerializedName("benefits") val benefits: List<BenefitEntity>,
        @SerializedName("benefitsJson") val benefitsJson: String? = null,
        @SerializedName("isCumbersome") val isCumbersome: Boolean = false,
        @SerializedName("shelveId") val shelveId: Int?,
        @SerializedName("familyId") val familyId: Int?,
        @SerializedName("pictograms") val pictograms: List<PictogramEntity>,
        @SerializedName("universeId") val universeId: Int?,
        @SerializedName("isAvailableInStore") val isAvailableInStore: Boolean?,
        @SerializedName("collector") val collector: CollectorEntity?,
        @SerializedName("productOrigin") val productOrigin: String?,
        @SerializedName("offers") val offers: List<SimilarOffer>? = emptyList(),
        @SerializedName("catalog") val catalog: String,
        @SerializedName("marketplace") val marketPlace: ProductMarketPlaceEntity?,
        @SerializedName("libelleEquivalentGrammage") val libelleGrammage: String? = null,
        @SerializedName("isPresentAlcoholProduct") val isPresentAlcoholProduct: Boolean,
        @SerializedName("poidsUnite") val weightUnit: Int? = null,
        @SerializedName("itemId") val itemId: String? = null,
        @SerializedName("itemParentId") val itemParentId: String? = null)

data class CollectorEntity(
        @SerializedName("collectorLabel") val collectorLabel: String,
        @SerializedName("collectorIcon") val collectorIcon: String,
        @SerializedName("collectorPoint") val collectorPoint: Int
)

data class PictogramEntity(
        @SerializedName("id") val id: Int,
        @SerializedName("idCategory") val idCategory: Int,
        @SerializedName("labelCategory") val labelCategory: String = "",
        @SerializedName("imageUrl") val imageUrl: String = "",
        @SerializedName("idZone") val idZone: Int,
        @SerializedName("tooltip") val tooltip: String = ""
)

data class BenefitEntity(
        @SerializedName("category") val category: BenefitCategoryEntity,
        @SerializedName("type") val type: BenefitTypeEntity = AMOUNT,
        @SerializedName("value") val value: Double? = null,
        @SerializedName("discount") val amount: Double = 0.0,
        @SerializedName("endDate") val expirationDate: ZonedDateTime?,
        @SerializedName("bundleSize") val bundleSize: Int = 0,
        @SerializedName("maxAllowedCount") val maxAllowedProductCount: Int? = null,
        @SerializedName("dateDebut") val startDate: ZonedDateTime? = null,
        @SerializedName("notOutOfDate") val notOutOfDate: Boolean? = null
)

enum class BenefitCategoryEntity {
    PROSPECTUS_BENEFIT,
    LOYALTY_CARD_BENEFIT,
    IMMEDIATE_REDUCTION,
    BUNDLE_DISCOUNT,
    GOOD_DEAL
}

enum class BenefitTypeEntity {
    AMOUNT,
    PERCENTAGE,
    UNIT
}
