package com.intermarche.moninter.ui.shared.views.product

import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.decorateLabel
import com.intermarche.moninter.core.decoratePrice
import com.intermarche.moninter.core.getQuantityLabel
import com.intermarche.moninter.core.toPricePerUnitLabel
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.asObservable
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BenefitType
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.ImmediateReduction
import com.intermarche.moninter.domain.product.LoyaltyCardBenefit
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ProspectusBenefit
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.hasUnitDiscount
import com.intermarche.moninter.system.AndroidResources
import com.intermarche.moninter.ui.shared.views.benefit.toUiBenefit
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.PriceFormatter
import io.reactivex.Observable
import io.reactivex.rxkotlin.Observables
import timber.log.Timber
import java.util.Locale

fun List<Product>.combineWithShoppingCart(shoppingCart: ShoppingCart, locale: Locale, resources: AndroidResources): Observable<List<ProductCellLayout.Model>> {
    val shoppingCartObservable = shoppingCart.asObservable().map { it.products.associateBy { it.product.ean13 } }
            .doOnNext { Timber.i("New ShoppingCart ") }
    return Observables.combineLatest(shoppingCartObservable, Observable.just(this))
            .flatMap { (shoppingCart, products) ->
                val models = products.map { product ->
                    val item = shoppingCart[product.ean13]
                    val quantity = item?.quantityIncrementCount ?: 0
                    val quantityLabel = item?.getQuantityLabel(locale) ?: ""
                    val description = product.decorateLabel
                    val initialPrice = if (product.hasUnitDiscount) PriceFormatter.format(locale, currency, product.initialPrice) else null
                    val price = product.decoratePrice(resources, locale)
                    val unitMeasurePrice = product.toPricePerUnitLabel(locale)
                    val benefit = product.benefit?.toUiBenefit(resources, locale, currency)
                    val benefitDescription = product.benefit?.toDescription(locale, resources)
                    ProductCellLayout.Model(product, quantity, quantityLabel, description, price, initialPrice, unitMeasurePrice, benefit, benefitDescription)
                }
                Observable.just(models)
            }
}

fun Benefit.toDescription(locale: Locale, resources: AndroidResources): String = when (this) {
    is ImmediateReduction -> when (type) {
        BenefitType.PERCENTAGE -> resources.getString(R.string.benefit_immediate_reduction_percentage_description,
                                                      PriceFormatter.format(locale, currency, unitAmount),
                                                      DateFormatter.format(expirationDate))
        BenefitType.AMOUNT -> resources.getString(R.string.benefit_immediate_reduction_amount_description,
                                                  DateFormatter.format(expirationDate))
    }
    is LoyaltyCardBenefit -> resources.getString(R.string.benefit_loyalty_card_description,
                                                 PriceFormatter.format(locale, currency, amount),
                                                 DateFormatter.format(expirationDate))
    is BundleDiscount -> when (type) {
        BundleDiscount.Type.PERCENTAGE -> resources.getString(R.string.benefit_bundle_discount_percentage_description,
                                                              PriceFormatter.format(locale, currency, amount),
                                                              bundleSize,
                                                              DateFormatter.format(expirationDate))
        BundleDiscount.Type.AMOUNT -> resources.getString(R.string.benefit_bundle_discount_amount_description,
                                                          bundleSize,
                                                          DateFormatter.format(expirationDate))
        BundleDiscount.Type.UNIT -> resources.getString(R.string.benefit_bundle_discount_unit_description,
                                                        PriceFormatter.format(locale, currency, amount),
                                                        bundleSize,
                                                        DateFormatter.format(expirationDate))
    }
    is ProspectusBenefit -> resources.getString(R.string.benefit_prospectus_description,
                                                DateFormatter.format(expirationDate))
    else -> throw IllegalArgumentException("Unknown Benefit type $this")
}
