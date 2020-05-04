package com.intermarche.moninter.data.network.store.prospectus

import com.intermarche.moninter.data.network.product.BENEFIT_CATEGORY_BUNDLE
import com.intermarche.moninter.data.network.product.BENEFIT_CATEGORY_GOOD_DEAL
import com.intermarche.moninter.data.network.product.BENEFIT_CATEGORY_IMMEDIATE_REDUCTION
import com.intermarche.moninter.data.network.product.BENEFIT_CATEGORY_LOYALTY
import com.intermarche.moninter.data.network.product.BENEFIT_CATEGORY_PROSPECTUS
import com.intermarche.moninter.data.network.product.toBenefitType
import com.intermarche.moninter.data.network.product.toBundleDiscountType
import com.intermarche.moninter.data.network.store.prospectus.ProspectusResponseJson.ProspectusJson.ProspectusDoublePageJson.ProspectusPageJson
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.GoodDealBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.ProspectusBenefit
import com.intermarche.moninter.domain.store.prospectus.HomeProspectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus
import com.intermarche.moninter.domain.store.prospectus.Prospectus.ProspectusPage
import com.intermarche.moninter.domain.store.prospectus.ProspectusFilters
import com.intermarche.moninter.domain.store.prospectus.ProspectusProduct
import com.intermarche.moninter.domain.store.prospectus.ProspectusProducts
import com.intermarche.moninter.domain.store.prospectus.ProspectusUniverse
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.utils.nullIfEmpty
import com.intermarche.moninter.utils.toZonedDateTime
import org.threeten.bp.ZonedDateTime
import org.threeten.bp.format.DateTimeFormatter
import timber.log.Timber
import java.lang.Exception

internal fun HomeProspectusResponseJson.HomeProspectusJson.toHomeProspectus() = HomeProspectus(name = name,
                                                                                               thumbnailUrl = thumbnailUrl,
                                                                                               validityStartDate = validityStartDate.toDate(),
                                                                                               validityEndDate = validityEndDate.toDate(),
                                                                                               catalogUrl = catalogUrl,
                                                                                               catalogId = catalogId)

private fun String.toDate() = toZonedDateTime(DATE_FORMATTER)
private val DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssZ")


internal fun ProspectusResponseJson.toProspectus() = Prospectus(catalog.pages.flatMap { it.doublepage }
                                                                        .distinctBy { it.prospectusPageUrl }
                                                                        .mapIndexed { index: Int, prospectusPageJson: ProspectusPageJson -> ProspectusPage(prospectusPageJson.prospectusPageUrl, index) })

internal fun ProspectusProductListResponseJson.toProspectusProducts(): ProspectusProducts {
    val products = this.products.map { it.toProspectusProduct() }
    val filters = ProspectusFilters(this.marks, this.universes.map { ProspectusUniverse(it.id ?: 0, it.name ?:"") })
    return ProspectusProducts(products, filters)
}

private fun ProspectusProductJson.toProspectusProduct() = ProspectusProduct(
        id = productId ?: 0,
        ean13 = ean13,
        price = price?.toDoubleSafe(),
        mentions = mentions.nullIfEmpty(),
        advantage = advantage?.toBenefit(advantageDetails),
        conditioning = conditioning.nullIfEmpty(),
        origin = origin.nullIfEmpty(),
        universeId = universeId,
        universe = universeName,
        oldPrice = oldPrice?.toDoubleSafe(),
        brand = brand,
        label = label,
        description = makeDescription(desc1, desc2, desc3),
        thumbnailUrl = images?.firstOrNull { it.thumb?.isNotBlank() ?: false }?.thumb,
        zoomImageUrl = images?.firstOrNull { it.zoom?.isNotBlank() ?: false }?.zoom
)

private fun Double?.nullIfZero(): Double? = this?.let { if (it == 0.0) null else it }

private fun makeDescription(desc1: String?, desc2: String?, desc3: String?): String = listOf(desc1, desc2, desc3).filter { !it.isNullOrBlank() }.joinToString("\n")

private val benefitDateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmssZ")

private fun ProspectusBenefitJson.toBenefit(details: ProspectusBenefitDetailsJson?): Benefit? = when (this.category) {
    BENEFIT_CATEGORY_PROSPECTUS -> if (LocalFeatureFlipping.isCurrentlyBenefitEnabled()) CurrentlyBenefit(null, expirationDate?.toZonedDateTime(benefitDateFormatter) ?: ZonedDateTime.now()) else ProspectusBenefit(null, expirationDate?.toZonedDateTime(benefitDateFormatter) ?: ZonedDateTime.now())
    BENEFIT_CATEGORY_BUNDLE -> details?.type?.let {
        BundleDiscount(it.toBundleDiscountType(), details.value?.toDouble() ?: details.amount?.toDoubleSafe() ?: 0.0, details.amount?.toDoubleSafe()
                ?: 0.0, details.bundleQuantity
                               ?: 1, null, expirationDate?.toZonedDateTime(benefitDateFormatter) ?: ZonedDateTime.now())
    }
    BENEFIT_CATEGORY_IMMEDIATE_REDUCTION -> details?.type?.toBenefitType()?.let {
        ImmediateReduction(it, details.value?.toDouble() ?: details.amount?.toDoubleSafe() ?: 0.0, details.amount?.toDoubleSafe()
                ?: 0.0, null, expirationDate?.toZonedDateTime(benefitDateFormatter) ?: ZonedDateTime.now())
    }
    BENEFIT_CATEGORY_LOYALTY -> details?.type?.toBenefitType()?.let {
        LoyaltyCardBenefit(it, details.value?.toDouble() ?: details.amount?.toDoubleSafe() ?: 0.0, details.amount?.toDoubleSafe()
                ?: 0.0, null, expirationDate?.toZonedDateTime(benefitDateFormatter)?: ZonedDateTime.now())
    }
    BENEFIT_CATEGORY_GOOD_DEAL -> if(LocalFeatureFlipping.isGoodDealBenefitEnabled()) GoodDealBenefit(null, expirationDate?.toZonedDateTime(benefitDateFormatter) ?: ZonedDateTime.now()) else null
    else -> {
        Timber.w("Unknown benefit of type : <$category> was ignored for prospectus")
        null
    }
}
fun String?.toDoubleSafe():Double{
    return if (this.isNullOrEmpty()){
        0.0
    }else{
        return try {
            this?.toDouble()?:0.0
        }catch (e: Exception){
            0.0
        }

    }
}
