package com.intermarche.moninter.data.network.product

import com.intermarche.moninter.data.network.checkout.CheckoutRequestJson.CartJson.ItemJson.ItemInfoJson
import com.intermarche.moninter.data.network.product.CustomBannerJson.Type
import com.intermarche.moninter.data.network.product.details.toDomain
import com.intermarche.moninter.domain.product.AdditiveDetail
import com.intermarche.moninter.domain.product.AdditiveDetailLevel
import com.intermarche.moninter.domain.product.AdditiveDetailName
import com.intermarche.moninter.domain.product.AdditiveDetailSource
import com.intermarche.moninter.domain.product.AdditiveDetailType
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.GoodDealBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.Collector
import com.intermarche.moninter.domain.product.Product.ProductType.PPV
import com.intermarche.moninter.domain.product.Product.ProductType.PU
import com.intermarche.moninter.domain.product.Product.ProductType.PUP
import com.intermarche.moninter.domain.product.Product.ProductType.PUV
import com.intermarche.moninter.domain.product.Product.ProductType.PVI
import com.intermarche.moninter.domain.product.ProductMarketPlace
import com.intermarche.moninter.domain.product.ScoreLevel
import com.intermarche.moninter.domain.product.SimilarOffer
import com.intermarche.moninter.domain.product.Tracking
import com.intermarche.moninter.domain.product.filterOut
import com.intermarche.moninter.domain.product.hasBenefit
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.utils.buildGson
import com.intermarche.moninter.utils.capitalize
import com.intermarche.moninter.utils.nullIfEmpty
import com.intermarche.moninter.utils.nullIfZero
import com.intermarche.moninter.utils.toZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber

@Suppress("LongMethod", "CyclomaticComplexMethod")
internal fun ProductJson.toProduct(
    scoreLevel: List<ScoreLevel> = emptyList(),
    provider: String? = null,
    endCapTitle: String? = null,
    isRecommended: Boolean = false,
): Product {
    // Clean Data : in json, product price is strikethroughPrice when discount is applied
    val benefits = try {
        benefits?.map { it.toBenefit() }
    } catch (e: Exception) {
        Timber.w(e)
        null
    } ?: emptyList()

    val benefitsJson = buildGson().toJson(ItemInfoJson(this.benefits ?: emptyList()))
    val hasDiscount = benefits.firstOrNull { it.isDiscount } != null
    val initialPrice = marketPlace?.offers?.firstOrNull {
        marketPlace.offerId == it.offerId
    }?.prixBarre ?: kotlin.run {
        if (hasDiscount) {
            this.strikethroughPrice.nullIfZero() ?: price
        } else {
            price
        }
    }

    val pictogram = pictograms?.map { it.toPictogram() }.orEmpty()

    val productType = type?.toType()
    val quantityIncrement = if (productType != PVI) 1 else (pviIncrement ?: 0)
    return Product(
        idProduit = productId ?: ean13 ?: "",
        itemId = itemId,
        itemParentId = itemParentId,
        ean13 = ean13,
        brand = brand.nullIfEmpty(),
        label = label ?: "",
        idProduitNtf = productIdNtf,
        conditioning = packaging?.capitalize(),
        volume = weightVolume ?: 0,
        initialPrice = initialPrice,
        pricePerUnit = pricePerUnit,
        firstQuantityIncrement = (
            minWeight
                ?: 0
            ).let { if (it == 0 || productType != PVI) quantityIncrement else it },
        quantityIncrement = quantityIncrement,
        maxQuantityIncrementCount = maxAmount ?: 100,
        stock = stock ?: 0,
        isSubstitutable = isSubstitutable ?: false,
        type = productType,
        priceUnitLabel = unitSalesPriceType?.value,
        imageUrl = imageUrls?.firstOrNull() ?: image,
        imageUrls = imageUrls,
        benefits = benefits,
        discountAmount = discountAmount,
        benefitsJson = benefitsJson,
        productOrigin = productOrigin,
        privateData = privateData,
        universeId = universeId,
        shelveId = shelveId,
        familyId = familyId,
        isCumbersome = isDrive24Compatible?.let { !isDrive24Compatible } ?: false,
        pictograms = pictogram,
        customBanner = customBanner?.toDomain(),
        isAvailableInStore = isAvailableInStore,
        collector = toCollector(
            isCollectorPartners
                ?: false,
            collectorLabel,
            collectorPoint
                ?: 0,
            collectorIcon,
        ),
        offers = offers?.map { it.toDomaine() } ?: emptyList(),
        isMarketPlace = marketPlace != null,
        marketPlace = marketPlace?.toDomaine(),
        typeLot = typeLot,
        lotItemQuantity = lotItemQuantity,
        lotId = idLot,
        productsLotList = lotListProductsJson?.toProducts(scoreLevels = emptyList())
            ?: emptyList(),
        standardProductScoreInnit = standardProductScoreInnitJson?.toDomain(scoreLevel),
        customProductScoreInnit = customProductScoreInnitJson?.toDomain(scoreLevel),
        hasAlternatives = hasAlternatives,
        weightUnit = weightUnit,
        libelleGrammage = libelleGrammage,
        isRecommended = isRecommended,
        provider = provider,
        strikethroughPrice = mapStrikethroughPrice(hasDiscount),
        category = category,
        tracking = tracking?.toDomain() ?: trackingCode?.let {
            Tracking(type = Tracking.TrackingTypes.PREDIGGO.name, code = it)
        },
        isSponsored = sponsored ?: false,
        sponsoredTrackingMetadata = metadataTracking,
        endCapProductLabel = endCapTitle,
        partnerSponsorShipTag = sponsorShipTag,
        isPresentAlcoholProduct = isPresentAlcoholProduct ?: false,
    )
}

private fun ProductJson.mapStrikethroughPrice(hasDiscount: Boolean): Double? {
    return if (hasDiscount) {
        null
    } else {
        strikethroughPrice.nullIfZero()
    }
}

fun List<ProductJson>.toProducts(
    withFilter: Boolean = false,
    scoreLevels: List<ScoreLevel>,
): List<Product> {
    return if (withFilter) {
        asSequence()
            .map { it.toProduct(scoreLevels) }
            .filterNot { !it.isAvailable && it.hasBenefit }.toList()
    } else {
        asSequence()
            .map { it.toProduct(scoreLevels) }
            .filterNot { it.filterOut }
            .toList()
    }
}

fun toCollector(
    isCollectorPartner: Boolean,
    collectorLabel: String?,
    collectorPoint: Int,
    collectorIcon: String?,
): Collector? {
    var collector: Collector? = null
    if (isCollectorPartner && collectorLabel != null && collectorIcon != null) {
        collector = Collector(collectorLabel, collectorIcon, collectorPoint)
    }
    return collector
}

internal fun ProductJson.ProductTypeJson.toType() = when (code) {
    "PU" -> PU
    "PUP" -> PUP
    "PUV" -> PUV
    "PVI" -> PVI
    "PPV" -> PPV
    else -> throw IllegalArgumentException("Product type code not known $code")
}

fun SimilarOfferJson.toDomaine(): SimilarOffer {
    return SimilarOffer(
        bestOffer = bestOffer,
        benefits = benefits?.map { it.toBenefit() },
        price = price ?: 0.0,
        unitPrice = unitPrice,
        offerId = offerId,
        itemId = itemId,
        itemParentId = itemParentId,
        delivery = delivery,
        prixBarre = prixBarre,
        quantity = quantity,
        seller = seller,
        state = state,
        stock = stock,
        ecoparticipationDeee = ecoparticipationDeee,
        privateCopyTax = privateCopyTax,
    )
}

fun ProductMarketPlaceJson.toDomaine(): ProductMarketPlace {
    return ProductMarketPlace(
        delivery = delivery?.copy(modes = delivery.modes?.filter { it.isValid() }),
        state = state,
        seller = seller,
        offerId = offerId,
        benefits = benefits?.map { it.toBenefit() },
        offers = offers?.map { it.toDomaine() },

    )
}

internal fun ProductJson.PictogramJson.toPictogram() = Product.Pictogram(
    id = idPicto,
    idCategory = idCategory,
    labelCategory = labelCategory
        ?: "",
    imageUrl = imageUrl ?: "",
    idZone = idZone,
    tooltip = tooltip ?: "",
)

internal fun ProductJson.BenefitJson.toBenefit(
    dataFormatter: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME,
) =
    when (category) {
        in BENEFIT_CATEGORY_IMMEDIATE_REDUCTION -> toImmediateReduction(dataFormatter)
        in BENEFIT_CATEGORY_LOYALTY -> toLoyaltyCardBenefit(dataFormatter)
        in BENEFIT_CATEGORY_BUNDLE -> toBundleDiscount(dataFormatter)
        BENEFIT_CATEGORY_PROSPECTUS -> toCurrentlyBenefit(dataFormatter)
        in BENEFIT_CATEGORY_GOOD_DEAL -> toGOODDEALBenefit()
        else -> throw IllegalArgumentException("Benefit type not known $this")
    }

private fun ProductJson.BenefitJson.toImmediateReduction(
    dataFormatter: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME,
) =
    ImmediateReduction(
        type = type.toBenefitType(),
        value = value,
        amount = discount,
        maxAllowedCount = maxAllowedCount,
        expirationDate = endDate?.toZonedDateTime(dataFormatter),
        flashSale = flashSaleJson?.toDomain(),
        startDate = startDate?.toZonedDateTime(dataFormatter),
        notOutOfDate = notOutOfDate,
    )

private fun ProductJson.BenefitJson.toLoyaltyCardBenefit(
    dataFormatter: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME,
) =
    LoyaltyCardBenefit(
        type = type.toBenefitType(),
        value = value,
        amount = discount,
        maxAllowedCount = maxAllowedCount,
        expirationDate = endDate?.toZonedDateTime(dataFormatter),
        flashSale = flashSaleJson?.toDomain(),
        startDate = startDate?.toZonedDateTime(dataFormatter),
        notOutOfDate = notOutOfDate,
    )

private fun ProductJson.BenefitJson.toBundleDiscount(
    dataFormatter: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME,
) =
    BundleDiscount(
        type = type.toBundleDiscountType(),
        value = value,
        amount = discount,
        bundleSize = bundleSize!!,
        maxAllowedCount = maxAllowedCount?.div(bundleSize),
        expirationDate = endDate?.toZonedDateTime(dataFormatter),
        flashSale = flashSaleJson?.toDomain(),
        startDate = startDate?.toZonedDateTime(dataFormatter),
        notOutOfDate = notOutOfDate,
    )

private fun ProductJson.BenefitJson.toCurrentlyBenefit(
    dataFormatter: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME,
) =
    CurrentlyBenefit(
        maxAllowedCount,
        expirationDate = endDate?.toZonedDateTime(dataFormatter),
        startDate = startDate?.toZonedDateTime(dataFormatter),
        notOutOfDate = notOutOfDate,
    )

private fun ProductJson.BenefitJson.toGOODDEALBenefit(
    dataFormatter: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME,
) =
    GoodDealBenefit(
        maxAllowedCount,
        expirationDate = endDate?.toZonedDateTime(dataFormatter),
        startDate = startDate?.toZonedDateTime(dataFormatter),
        notOutOfDate = notOutOfDate,
    )

fun AdditiveDetailResponseJson.toAdditiveDetailResponse() = additives?.map { it.toAdditiveDetail() }
private fun AdditiveDetailJson.toAdditiveDetail() = AdditiveDetail(
    name?.toAdditiveDetailName(),
    type?.toAdditiveDetailType(),
    level?.toAdditiveDetailLevel(),
    sources?.map { it.toAdditiveDetailSource() },
)

private fun AdditiveDetailNameJson.toAdditiveDetailName() = AdditiveDetailName(
    key,
    display,
    code,
    description
        ?: "",
)

private fun AdditiveDetailTypeJson.toAdditiveDetailType() = AdditiveDetailType(
    key,
    displayGroup
        ?: "",
    display,
    description,
    image ?: "",
)

private fun AdditiveDetailLevelJson.toAdditiveDetailLevel() = AdditiveDetailLevel(key, display)
private fun AdditiveDetailSourceJson.toAdditiveDetailSource() = AdditiveDetailSource(
    title,
    author
        ?: "",
    publisher,
    year,
)

internal fun String.toBenefitType() = when (this) {
    in BENEFIT_TYPE_AMOUNT -> BenefitType.AMOUNT
    BENEFIT_TYPE_PERCENTAGE -> BenefitType.PERCENTAGE
    else -> throw IllegalArgumentException("Benefit type not known $this")
}

internal fun String.toBundleDiscountType() = when (this) {
    in BENEFIT_TYPE_AMOUNT -> BundleDiscount.Type.AMOUNT
    BENEFIT_TYPE_PERCENTAGE -> BundleDiscount.Type.PERCENTAGE
    in BENEFIT_TYPE_UNIT -> BundleDiscount.Type.UNIT
    else -> throw IllegalArgumentException("Bundle discount type not known $this")
}

val BENEFIT_CATEGORY_IMMEDIATE_REDUCTION = listOf("RI", "IMMEDIATE_DISCOUNT")
val BENEFIT_CATEGORY_LOYALTY = listOf("AC", "LOYALTY_CARD")
val BENEFIT_CATEGORY_BUNDLE = listOf("LV", "VIRTUAL_BUNDLE")
const val BENEFIT_CATEGORY_PROSPECTUS = "PROSPECTUS"
val BENEFIT_CATEGORY_GOOD_DEAL = listOf("GOOD_DEAL", "BON_PLAN")

const val BENEFIT_TYPE_PERCENTAGE = "PCT"
val BENEFIT_TYPE_AMOUNT = listOf("DEVISE", "CURRENCY")
val BENEFIT_TYPE_UNIT = listOf("UNITE", "UNIT")

private fun TrackingJson.toDomain(): Tracking? {
    return if (code != null && type != null) Tracking(type = type, code = code) else null
}

fun CustomBannerJson.toDomain(): Product.CustomBanner? {
    return if (this.backgroundColor.isNullOrBlank() ||
        this.textColor.isNullOrBlank() ||
        this.title.isNullOrBlank()
    ) {
        null
    } else {
        val customBannerType = Type.values().find { it.key == type }
        val redirectionId = this.redirectionId?.takeIf {
            CustomBannerJson.Type.SHOP == customBannerType
        }
        Product.CustomBanner(
            backgroundColor = this.backgroundColor,
            textColor = this.textColor,
            title = this.title,
            redirectionId = redirectionId,
        )
    }
}
