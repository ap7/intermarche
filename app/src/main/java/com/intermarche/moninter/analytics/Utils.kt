package com.intermarche.moninter.analytics

import android.content.Context
import android.os.Bundle
import androidx.core.os.bundleOf
import com.google.firebase.analytics.FirebaseAnalytics
import com.intermarche.moninter.data.util.toSlugify
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.details.INNIT_ADDITIVE_RATING
import com.intermarche.moninter.domain.product.details.INNIT_NUTRITION_RATING
import com.intermarche.moninter.domain.product.details.ProductNutrition
import com.intermarche.moninter.domain.product.details.SCORE_INNIT_TYPE
import com.intermarche.moninter.domain.product.getProductLabelTracking
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.product.round
import com.intermarche.moninter.domain.retailmedia.RetailMediaAd
import com.intermarche.moninter.domain.store.shop.HomeShop
import com.intermarche.moninter.ui.product.shelves.view.ContributionTileUi
import kotlin.math.roundToInt

@Suppress("CyclomaticComplexMethod", "UnusedPrivateMember", "LongMethod")
fun Product.toBundle(
    quantity: Int,
    index: Int? = null,
    context: Context? = null,
    acceptSubstitution: Boolean? = null,
    productNutrition: ProductNutrition?,
    isInDetails: Boolean,
    keyword: String? = null
): Bundle {
    val bundle = Bundle()
    bundle.putString(FirebaseAnalytics.Param.ITEM_ID, idProduit)
    // bundle.putString(FirebaseAnalytics.Param.ITEM_NAME, label.toSlugify())
    // bundle.putString(FirebaseAnalytics.Param.ITEM_CATEGORY,
    // "${universeId.toString()}/${shelveId.toString()}/${familyId.toString()}")
    // bundle.putString(FirebaseAnalytics.Param.ITEM_VARIANT, if (isMarketPlace) "marketplace" else "classique")
    // bundle.putString(FirebaseAnalytics.Param.ITEM_BRAND, brand?.toSlugify()
    //        ?: TagManager.UNDEFINED)
    bundle.putDouble(FirebaseAnalytics.Param.PRICE, price.round())
    bundle.putInt(FirebaseAnalytics.Param.QUANTITY, quantity)
    this.getProductLabelTracking()?.joinToString(GA_SEPARTOR) { it.trackName }?.let {
        bundle.putString(PRODUCT_LABELS_KEY, it)
    }
    this.familyId?.toString()?.let {
        bundle.putString(PRODUCT_CATEGORY_ID, it)
    }
    this.getScoreInnit()?.let { scoreInnit ->
        bundle.putString(PRODUCT_SCORE_INNIT_TYPE_DIMENSION, getScoreInnitType().typeTag)
        bundle.putInt(PRODUCT_SOCRE_INNIT_VALUE_DIMENSION, scoreInnit.score.roundToInt())
        if (getScoreInnitType() == SCORE_INNIT_TYPE.STANDARD) {
            if (scoreInnit.isBio) {
                bundle.putString(PRODUCT_QUALIFICATION_INNIT, "1${GA_SEPARTOR}0")
            }
        } else {
            val qualificationsCount =
                (scoreInnit.productInnitQualifications ?: emptyList()).distinct().map { it.key }
                    .count()
            val avoidablesCount = (scoreInnit.avoidables ?: emptyList()).distinct().count()
            if (qualificationsCount > 0) {
                bundle.putString(
                    PRODUCT_QUALIFICATION_INNIT,
                    "$qualificationsCount$GA_SEPARTOR$avoidablesCount"
                )
            }
        }
        val countAvoidAdditives =
            scoreInnit.additives.count { it.rating == INNIT_ADDITIVE_RATING.HIGH }
        val badLevelNutritionSectionCount =
            productNutrition?.sections?.flatMap { productNutritionSection ->
                productNutritionSection.groups?.map { it } ?: emptyList()
            }?.flatten()?.filter { it.InnitRating == INNIT_NUTRITION_RATING.BAD }?.count()
        if (isInDetails) {
            bundle.putString(
                PRODUCT_SCORE_INNIT_ADDITIVES_DIMENSION,
                "${scoreInnit.additives.size}$GA_SEPARTOR$countAvoidAdditives"
            )
            if (badLevelNutritionSectionCount != null) {
                bundle.putString(
                    PRODUCT_SCORE_INNIT_BAD_LEVEL_NUTRITION_DIMENSION,
                    "mauvais=$badLevelNutritionSectionCount"
                )
            }
        }
    }

    bundle.putInt(PRODUCT_IS_RECOMMENDED, if (this.isRecommended) 1 else 0)
    this.provider?.let {
        bundle.putString(PRODUCT_RECOMMENDATION_PROVIDER, it.toSlugify())
    }

    if (keyword != null) {
        bundle.putString(PRODUCT_SEARCH_KEYWORD, keyword)
    }
    if (index != null) {
        bundle.putInt(PRODUCT_SEARCH_POSITION, index)
        bundle.putInt(FirebaseAnalytics.Param.INDEX, index)
    }

//    bundle.putString(PRODUCT_DIMENSION_57, getBenefitTag(this))
//    bundle.putString(PRODUCT_DIMENSION_58, getBenefitTag(this))
//    bundle.putString(PRODUCT_DIMENSION_59, if (context?.isTablet() == true) "Tablet" else "Mobile")
//    bundle.putLong(PRODUCT_DIMENSION_104, if (isAvailable) 1 else 0)
//    context?.javaClass?.simpleName?.let {
//        bundle.putString(PRODUCT_DIMENSION_60, it)
//    }
//    if (isMarketPlace) {
//        bundle.putString(PRODUCT_DIMENSION_62, marketPlace?.seller?.name ?: "")
//        bundle.putString(PRODUCT_DIMENSION_63, marketPlace?.seller?.ratings?.rate?.toString() ?: "")
//        bundle.putString(PRODUCT_DIMENSION_64, marketPlace?.seller?.ratings?.reviewsCount?.toString()
//                ?: "")
//        bundle.putString(PRODUCT_DIMENSION_65, marketPlace?.offers?.size.toString())
//    }
//    acceptSubstitution?.let {
//        bundle.putString(PRODUCT_DIMENSION_66, it.toString())
//    }
    return bundle
}

fun getBenefitTag(product: Product): String {
    return when {
        product.isMarketPlace -> "marketplace"
        product.benefit is BundleDiscount -> "lot virtuel"
        product.benefit is LoyaltyCardBenefit -> "avantage carte"
        product.benefit is CurrentlyBenefit -> "prospectus"
        product.benefit is ImmediateReduction -> "remise immediate"
        else -> "no benefit"
    }
}

fun HomeShop.toBundle(from: GalleriesFromCalled): Bundle {
    val bundle = Bundle()
    bundle.putString(FirebaseAnalytics.Param.ITEM_ID, this.title.toSlugify())
    bundle.putString(
        FirebaseAnalytics.Param.ITEM_NAME,
        from.tagValue
    )
    bundle.putString(FirebaseAnalytics.Param.CREATIVE_NAME, this.description?.toSlugify())
    return bundle
}

fun RetailMediaAd.toItemName(fromCalled: RetailMediaFromCalled): String =
    "${fromCalled.value}$GA_SEPARTOR${this.template.trackingValue}"

fun RetailMediaAd.toBundle(fromCalled: RetailMediaFromCalled): Bundle? {
    val autoPromoName = this.toItemName(fromCalled)
    val shopId = this.callToAction?.shopId ?: return null
    return bundleOf(
        FirebaseAnalytics.Param.ITEM_ID to "boutique$GA_SEPARTOR$shopId",
        FirebaseAnalytics.Param.ITEM_NAME to autoPromoName,
        FirebaseAnalytics.Param.CREATIVE_NAME to autoPromoName
    )
}

fun Boolean.toFormattedIntGa(): Int {
    return if (this) 1 else 0
}

internal fun ContributionTileUi.computeTrackingEventLabel(): String {
    return "$trackingLabel::${type.name.toSlugify()}"
}
