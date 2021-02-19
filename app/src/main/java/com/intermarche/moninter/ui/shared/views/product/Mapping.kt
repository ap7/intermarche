package com.intermarche.moninter.ui.shared.views.product

import android.annotation.SuppressLint
import com.google.zxing.common.StringUtils
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.core.pictosToQuickView
import com.intermarche.moninter.core.quantityLabel
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.domain.cart.CartType.ALL
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.SynchronizedItems.LotProductItem
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.CurrentlyBenefit
import com.intermarche.moninter.domain.product.Delivery
import com.intermarche.moninter.domain.product.GoodDealBenefit
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.Pictogram.CategoryType.FIFTY_YEARS
import com.intermarche.moninter.domain.product.ProspectusBenefit
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.hasUnitDiscount
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.BENEFIT_BUNDLE_DISCOUNT_AMOUNT_DESCRIPTION
import com.intermarche.moninter.ui.BENEFIT_BUNDLE_DISCOUNT_PERCENTAGE_DESCRIPTION
import com.intermarche.moninter.ui.BENEFIT_BUNDLE_DISCOUNT_UNIT_DESCRIPTION
import com.intermarche.moninter.ui.BENEFIT_IMMEDIATE_REDUCTION_AMOUNT_DESCRIPTION
import com.intermarche.moninter.ui.BENEFIT_IMMEDIATE_REDUCTION_PERCENTAGE_DESCRIPTION
import com.intermarche.moninter.ui.BENEFIT_IMMEDIATE_REDUCTION_PERCENTAGE_DESCRIPTION_WITHOUT_END_DATE
import com.intermarche.moninter.ui.BENEFIT_LOYALTY_CARD_DESCRIPTION
import com.intermarche.moninter.ui.BENEFIT_PROSPECTUS_DESCRIPTION
import com.intermarche.moninter.ui.CURRENTLY_BENEFIT_DESCRIPTION
import com.intermarche.moninter.ui.GOOD_DEAL_BENEFIT_DESCRIPTION
import com.intermarche.moninter.ui.shared.viewmodel.CollectorViewModel
import com.intermarche.moninter.ui.shared.viewmodel.FiftyYearsViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import io.reactivex.rxkotlin.Observables
import timber.log.Timber
import java.util.Locale

const val STORE_MKP_CODE_PDV_DELIVERY_MODE = "RETPDV"
fun List<Product>.combineWithShoppingCart(shoppingCart: ShoppingCart, locale: Locale, resources: AndroidResources): Observable<List<CellProductModel>> {
    val shoppingCartObservable = shoppingCart.observeItems(ALL)
            .doOnNext { Timber.i("New ShoppingCart ") }
            .map {
                it.toList()
            }
    return Observables.combineLatest(shoppingCartObservable, Observable.just(this))
            .flatMap { (cart, products) ->
                val models = products.map { product ->
                    val item = cart.firstOrNull {
                        if (product.isMarketPlace) {
                            product.idProduit == it.product.idProduit && product.marketPlace?.offerId == it.offerId
                        } else {
                            product.idProduit == it.product.idProduit
                        }
                    }
                    product.toCellModel(item, locale = locale, resources = resources, lotListProducts = shoppingCart.lotListProducts)
                }
                Observable.just(models)
            }
}

fun Benefit.toDescription(locale: Locale): String = when (this) {
    is ImmediateReduction ->
        when (type) {
            BenefitType.PERCENTAGE -> expirationDate?.let {
                WordingServiceImp.getStringByName(BENEFIT_IMMEDIATE_REDUCTION_PERCENTAGE_DESCRIPTION).format(PriceFormatter.format(locale, currency, unitAmount),
                                                                                                             DateFormatter.format(it))
            } ?: WordingServiceImp.getStringByName(BENEFIT_IMMEDIATE_REDUCTION_PERCENTAGE_DESCRIPTION_WITHOUT_END_DATE)
                    .format(PriceFormatter.format(locale, currency, unitAmount))
            BenefitType.AMOUNT -> expirationDate?.let {
                WordingServiceImp.getStringByName(BENEFIT_IMMEDIATE_REDUCTION_AMOUNT_DESCRIPTION)
                        .format(DateFormatter.format(it))
            } ?: ""
        }

    is LoyaltyCardBenefit -> expirationDate?.let {
        WordingServiceImp.getStringByName(BENEFIT_LOYALTY_CARD_DESCRIPTION)
                .format(PriceFormatter.format(locale, currency, amount),
                        DateFormatter.format(it))
    } ?: ""
    is BundleDiscount -> expirationDate?.let {
        when (type) {
            BundleDiscount.Type.PERCENTAGE -> WordingServiceImp.getStringByName(BENEFIT_BUNDLE_DISCOUNT_PERCENTAGE_DESCRIPTION)
                    .format(PriceFormatter.format(locale, currency, amount),
                            bundleSize,
                            DateFormatter.format(it))
            BundleDiscount.Type.AMOUNT -> WordingServiceImp.getStringByName(BENEFIT_BUNDLE_DISCOUNT_AMOUNT_DESCRIPTION)
                    .format(bundleSize,
                            DateFormatter.format(it))
            BundleDiscount.Type.UNIT -> WordingServiceImp.getStringByName(BENEFIT_BUNDLE_DISCOUNT_UNIT_DESCRIPTION)
                    .format(PriceFormatter.format(locale, currency, amount),
                            bundleSize,
                            DateFormatter.format(it))
        }
    } ?: ""

    is ProspectusBenefit -> expirationDate?.let {
        WordingServiceImp.getStringByName(BENEFIT_PROSPECTUS_DESCRIPTION)
                .format(DateFormatter.format(it))
    } ?: ""
    is CurrentlyBenefit -> {
        expirationDate?.let {
            WordingServiceImp.getStringByName(CURRENTLY_BENEFIT_DESCRIPTION)
                    .format(DateFormatter.format(it))
        } ?: ""
    }
    is GoodDealBenefit -> {
        expirationDate?.let {
            WordingServiceImp.getStringByName(GOOD_DEAL_BENEFIT_DESCRIPTION)
                    .format(DateFormatter.format(it))
        } ?: ""
    }
    else -> throw IllegalArgumentException("Unknown Benefit type $this")
}

fun Product.toCellModel(item: ShoppingCart.Item? = null, locale: Locale, resources: AndroidResources, lotListProducts: List<LotProductItem>? = null): CellProductModel {
    return CellProductModel(this,
                            quantity = item?.quantityIncrementCount ?: lotListProducts?.firstOrNull{it.productId == this.idProduit}?.quantity ?: 0,
                            quantityLabel = item?.getQuantityLabel(locale) ?: lotListProducts?.firstOrNull{it.productId == this.idProduit}?.quantity?.toString() ?: "",
                            description = decorateLabel,
                            price = decoratePrice(resources, locale),
                            priceOrigin = if (hasUnitDiscount) decoratePriceBeforeDiscount(locale, currency, 1) else null,
                            pricePerUnit = toPricePerUnitLabel(locale),
                            benefit = benefit?.toUiBenefit(resources, locale, currency),
                            benefitDescription = benefit?.toDescription(locale),
                            pictogramsToQuickView = pictosToQuickView(),
                            importantPictoViewModel = chooseImportantPictoAsViewModel(),
                            productOrigin = productOrigin.formatOrigin(),
                            marketPlaceSeller = marketPlace?.seller?.name,
                            offerId = marketPlace?.offerId,
                            marketPlaceDelivery = getDeliveryLabel(resources))
}
@SuppressLint("DefaultLocale")
fun String?.formatOrigin():String{
    return this?.let {
        if (this=="-"){
            ""
        }else {
            it.split(" ").map {
                it.toLowerCase().capitalize()
            }.joinToString(" ")
        }
    }?:""
}

fun lotProductToCellModel(product: Product, locale: Locale, resources: AndroidResources): CellProductModel {
    return CellProductModel(product,
                            quantity = product.lotItemQuantity ?: 1,
                            quantityLabel = quantityLabel(product, locale = locale, quantityIncrementCount = product.lotItemQuantity
                                    ?: 1),
                            price = product.decoratePrice(resources, locale),
                            priceOrigin = if (product.hasUnitDiscount) product.decoratePriceBeforeDiscount(locale, currency, 1) else null,
                            pricePerUnit = product.toPricePerUnitLabel(locale),
                            benefit = product.benefit?.toUiBenefit(resources, locale, currency),
                            benefitDescription = product.benefit?.toDescription(locale),
                            pictogramsToQuickView = product.pictosToQuickView(),
                            importantPictoViewModel = product.chooseImportantPictoAsViewModel(),
                            productOrigin = product.productOrigin.formatOrigin(),
                            marketPlaceSeller = null,
                            offerId = null,
                            marketPlaceDelivery = null,
                            description = product.decorateLabel)
}

fun Delivery.getLabel(resources: AndroidResources): String? {
    return shippingPrice?.let {
        return if (it == 0.0) {
            resources.getString(if (this.shippingMode == STORE_MKP_CODE_PDV_DELIVERY_MODE) R.string.market_place_free_delivery_store else R.string.market_place_free_delivery_house)
        } else {
            resources.getString(R.string.market_place_delivery, PriceFormatter.format(Locale.FRANCE, currency, it))
        }
    }
}

fun Product.getDeliveryLabel(resources: AndroidResources, offerId: String? = marketPlace?.offerId): String? {
    return marketPlace?.offers?.firstOrNull { it.offerId == offerId }?.delivery?.getLabel(resources)
            ?: marketPlace?.delivery?.getLabel(resources)
}

fun Product.chooseImportantPictoAsViewModel(): ImportantPictoViewModel? {
    val collector = this.collector
    val fiftyYears = this.pictograms.firstOrNull { it.idCategory == FIFTY_YEARS.id }

    return when {
        fiftyYears != null -> FiftyYearsViewModel(fiftyYears)
        collector != null -> CollectorViewModel(collector)
        else -> null
    }
}
