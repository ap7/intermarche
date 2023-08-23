package com.intermarche.moninter.ui.shared.views.product

import com.intermarche.moninter.R
import com.intermarche.moninter.app.MonInterApplication.Companion.getStringI18N
import com.intermarche.moninter.app.MonInterApplication.Companion.resources
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.decoratePriceBeforeDiscount
import com.intermarche.moninter.core.formatQuantity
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
import com.intermarche.moninter.domain.product.Mode
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.Product.Pictogram.CategoryType.FIFTY_YEARS
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.details.FlashSaleType.PLUSIEURS_JOURS
import com.intermarche.moninter.domain.product.hasUnitDiscount
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.product.productcell.HighlightBenefit
import com.intermarche.moninter.ui.shared.viewmodel.CollectorViewModel
import com.intermarche.moninter.ui.shared.viewmodel.FiftyYearsViewModel
import com.intermarche.moninter.ui.shared.viewmodel.ImportantPictoViewModel
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.DateFormatter.formatStandardDeliveryDate
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.now
import io.reactivex.Observable
import io.reactivex.rxkotlin.Observables
import org.threeten.bp.Duration
import org.threeten.bp.LocalDateTime
import org.threeten.bp.ZonedDateTime
import timber.log.Timber
import java.util.Locale

const val STORE_MKP_CODE_PDV_DELIVERY_MODE = "RETPDV"
fun List<Product>.combineWithShoppingCart(
    shoppingCart: ShoppingCart,
    locale: Locale,
    resources: AndroidResources,
): Observable<List<CellProductModel>> {
    val shoppingCartObservable =
        shoppingCart.observeItems(ALL).doOnNext { Timber.i("New ShoppingCart ") }.map {
            it.toList()
        }
    return Observables.combineLatest(shoppingCartObservable, Observable.just(this))
        .map { (cart, products) ->
            val models = products.map { product ->
                val item = cart.firstOrNull {
                    if (product.isMarketPlace) {
                        product.idProduit == it.product.idProduit && product.marketPlace?.offerId == it.offerId
                    } else {
                        product.idProduit == it.product.idProduit
                    }
                }
                product.toCellModel(
                    item,
                    locale = locale,
                    resources = resources,
                    lotListProducts = shoppingCart.lotListProducts,
                )
            }
            models
        }
}

fun Benefit.toDescription(locale: Locale): String = when (this) {
    is ImmediateReduction -> when (type) {
        BenefitType.PERCENTAGE -> expirationDate?.let {
            getStringI18N(
                R.string.benefit_immediate_reduction_percentage_description,
                PriceFormatter.format(locale, currency, unitAmount),
                DateFormatter.format(it),
            )
        } ?: getStringI18N(
            R.string.benefit_immediate_reduction_percentage_description_without_end_date,
            PriceFormatter.format(locale, currency, unitAmount),
        )
        BenefitType.AMOUNT -> expirationDate?.let {
            getStringI18N(
                R.string.benefit_immediate_reduction_amount_description,
                DateFormatter.format(it),
            )
        } ?: ""
    }

    is LoyaltyCardBenefit -> expirationDate?.let {
        getStringI18N(
            R.string.benefit_loyalty_card_description,
            PriceFormatter.format(locale, currency, amount),
            DateFormatter.format(it),
        )
    } ?: ""
    is BundleDiscount -> expirationDate?.let {
        when (type) {
            BundleDiscount.Type.PERCENTAGE -> getStringI18N(
                R.string.benefit_bundle_discount_percentage_description,
                PriceFormatter.format(locale, currency, amount),
                bundleSize,
                DateFormatter.format(it),
            )
            BundleDiscount.Type.AMOUNT -> getStringI18N(
                R.string.benefit_bundle_discount_amount_description,
                bundleSize,
                DateFormatter.format(it),
            )
            BundleDiscount.Type.UNIT -> getStringI18N(
                R.string.benefit_bundle_discount_unit_description,
                PriceFormatter.format(locale, currency, amount),
                bundleSize,
                DateFormatter.format(it),
            )
        }
    } ?: ""

    is CurrentlyBenefit -> {
        expirationDate?.let {
            getStringI18N(R.string.currently_benefit_description, DateFormatter.format(it))
        } ?: ""
    }
    is GoodDealBenefit -> {
        expirationDate?.let {
            getStringI18N(R.string.good_deal_benefit_description, DateFormatter.format(it))
        } ?: ""
    }
    else -> throw IllegalArgumentException("Unknown Benefit type $this")
}

fun Product.toCellModel(
    item: ShoppingCart.Item? = null,
    locale: Locale = countryLocale,
    resources: AndroidResources,
    lotListProducts: List<LotProductItem>? = null,
): CellProductModel {
    return CellProductModel(
        this,
        quantity = item?.quantityIncrementCount
            ?: lotListProducts?.firstOrNull { it.productId == this.idProduit }?.quantity ?: 0,
        quantityLabel = item?.getQuantityLabel(locale)
            ?: lotListProducts?.firstOrNull { it.productId == this.idProduit }?.quantity?.toString()
            ?: "",
        description = label,
        price = decoratePrice(resources, locale),
        priceOrigin = if (hasUnitDiscount) {
            decoratePriceBeforeDiscount(
                locale,
                currency,
                1,
            )
        } else {
            null
        },
        pricePerUnit = toPricePerUnitLabel(locale),
        benefit = benefit?.toUiBenefit(resources, locale, currency),
        benefitDescription = benefit?.toDescription(locale),
        pictogramsToQuickView = pictosToQuickView(),
        importantPictoViewModel = chooseImportantPictoAsViewModel(),
        productOrigin = productOrigin.formatOrigin(),
        marketPlaceSeller = marketPlace?.seller?.name,
        offerId = marketPlace?.offerId,
        marketPlaceDelivery = getDeliveryLabel(),
        highlightBenefit = benefit?.mapHighlightBenefit(resources),
    )
}

fun Product.toHistoryCellModel(
    quantityOrdered: Int,
    locale: Locale,
    resources: AndroidResources,
): CellProductModel {
    return CellProductModel(
        this,
        quantity = quantityOrdered,
        quantityLabel = formatQuantity(quantityOrdered, locale),
        description = decorateLabel,
        price = decoratePrice(resources, locale),
        priceOrigin = if (hasUnitDiscount) {
            decoratePriceBeforeDiscount(
                locale,
                currency,
                1,
            )
        } else {
            null
        },
        pricePerUnit = toPricePerUnitLabel(locale),
        benefit = benefit?.toUiBenefit(resources, locale, currency),
        benefitDescription = benefit?.toDescription(locale),
        pictogramsToQuickView = pictosToQuickView(),
        importantPictoViewModel = chooseImportantPictoAsViewModel(),
        productOrigin = productOrigin.formatOrigin(),
        marketPlaceSeller = marketPlace?.seller?.name,
        offerId = marketPlace?.offerId,
        marketPlaceDelivery = getDeliveryLabel(),
    )
}

fun String?.formatOrigin(defaultLabel: String = ""): String {
    return this?.let {
        if (this == "-") {
            defaultLabel
        } else {
            it.uppercase()
        }
    } ?: ""
}

fun lotProductToCellModel(
    product: Product,
    locale: Locale,
    resources: AndroidResources,
): CellProductModel {
    return CellProductModel(
        product,
        quantity = product.lotItemQuantity ?: 1,
        quantityLabel = quantityLabel(
            product,
            locale = locale,
            quantityIncrementCount = product.lotItemQuantity ?: 1,
        ),
        price = product.decoratePrice(resources, locale),
        priceOrigin = if (product.hasUnitDiscount) {
            product.decoratePriceBeforeDiscount(
                locale,
                currency,
                1,
            )
        } else {
            null
        },
        pricePerUnit = product.toPricePerUnitLabel(locale),
        benefit = product.benefit?.toUiBenefit(resources, locale, currency),
        benefitDescription = product.benefit?.toDescription(locale),
        pictogramsToQuickView = product.pictosToQuickView(),
        importantPictoViewModel = product.chooseImportantPictoAsViewModel(),
        productOrigin = product.productOrigin.formatOrigin(),
        marketPlaceSeller = null,
        offerId = null,
        marketPlaceDelivery = null,
        description = product.decorateLabel,
    )
}

fun Delivery.getLabel(): String? {
    return shippingPrice?.let {
        return if (it == 0.0) {
            getStringI18N(
                if (this.shippingMode == STORE_MKP_CODE_PDV_DELIVERY_MODE) {
                    R.string.market_place_free_delivery_store
                } else {
                    R.string.market_place_free_delivery_house
                },
            )
        } else {
            getStringI18N(
                R.string.market_place_delivery,
                PriceFormatter.format(countryLocale, currency, it),
            )
        }
    }
}

/**
 * Get delivery min days
 * @return the delivery min days according the CODE_STANDARD_DELIVERY_MODE which is 5
 */
fun Product.getDeliveryMinDays(): String? {
    return marketPlace?.delivery?.modes?.find {
        it.isStandard
    }?.let {
        it.totalDeliveryMinDays?.let { deliveryDays ->
            it.formattedStandardDeliveryDate(deliveryDays)
        }
    }
}

/**
 * Formatted standard delivery date
 * @return the delivery date as "A partir du lundi 7 juillet"
 */
fun Mode.formattedStandardDeliveryDate(deliveryDays: Int): String? {
    return runCatching {
        val date = formatStandardDeliveryDate(LocalDateTime.now().plusDays(deliveryDays.toLong()))
        resources.getString(R.string.standard_delivery_date, date)
    }.getOrNull()
}

fun Product.getDeliveryLabel(
    offerId: String? = marketPlace?.offerId,
): String? {
    return marketPlace?.offers?.firstOrNull { it.offerId == offerId }?.delivery?.getLabel()
        ?: marketPlace?.delivery?.getLabel()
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

fun Benefit.mapHighlightBenefit(resources: AndroidResources): HighlightBenefit? =
    if (this is CurrentlyBenefit) {
        val text = resources.getString(R.string.benefit_currently_highlighted_text)
            .uppercase(countryLocale)
        HighlightBenefit(label = text, isFlashSale = false)
    } else if (this.flashSale?.isValid(expirationDate) == true) {
        val needDays = this.flashSale?.type == PLUSIEURS_JOURS
        val expirationTime = if (this.flashSale?.type == PLUSIEURS_JOURS) {
            expirationDate
        } else {
            this.flashSale?.endCalendar
        }
        expirationTime?.let {
            val remainingDuration = formatFlashSaleRemainingTime(it, needDays, resources)
            val label = "${resources.getString(R.string.flash_sale)} $remainingDuration"
            HighlightBenefit(label = label.uppercase(countryLocale), isFlashSale = true)
        }
    } else {
        null
    }

private const val HOURS_IN_DAY = 24
private const val MINUTES_IN_HOUR = 60
private const val SECONDS_IN_MINUTE = 60

fun formatFlashSaleRemainingTime(
    expirationTime: ZonedDateTime,
    needDays: Boolean,
    resources: AndroidResources,
): String {
    val duration = Duration.between(now(), expirationTime)

    val days = duration.toDays()
    val hours = duration.toHours() % HOURS_IN_DAY
    val min = duration.toMinutes() % MINUTES_IN_HOUR
    val second = duration.seconds % SECONDS_IN_MINUTE

    return if (needDays) {
        resources.getString(R.string.flash_chrono_withDay, days, hours, min, second)
    } else {
        resources.getString(R.string.flash_chrono_withoutDay, hours, min, second)
    }
}
