package com.intermarche.moninter.ui.shared.dialog

import android.content.Context
import android.content.res.Resources
import android.os.Parcelable
import android.util.SparseArray
import androidx.annotation.Keep
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.core.formatQuantityWithUnitWeight
import com.intermarche.moninter.domain.product.Benefit
import com.intermarche.moninter.domain.product.BundleDiscount
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.benefit
import com.intermarche.moninter.domain.product.getQuantity
import com.intermarche.moninter.ui.product.productcell.CellProductRenderChooser
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.isLessThan
import kotlinx.android.parcel.Parcelize
import kotlinx.android.parcel.RawValue
import java.util.Currency
import java.util.Locale

class QuantityContent(context: Context) {
    private val resources = context.resources

    @Keep
    @Parcelize
    data class Item(val units: Int, val label: String, val benefit: Benefit? = null) : Parcelable {

        override fun toString(): String {
            return label
        }

        companion object {
            val DeleteItem = Item(0, "")
        }

        @Keep
        @Parcelize
        data class Benefit(val text: @RawValue CharSequence) : Parcelable
    }

    fun getItems(
        product: Product,
        locale: Locale = countryLocale,
        isProductReplace: Boolean = false,
        offerId: String?,
    ): List<Item> {
        val (max, footer) = computeMaxItemsAndFooterIfNecessary(
            getUpperLimitType(product, offerId),
            product,
            offerId,
        )
        return populateItems(
            product,
            max,
            locale,
            isProductReplace,
        ).apply { footer?.let { add(it) } }.toList()
    }

    private fun populateItems(
        product: Product,
        max: Int,
        locale: Locale,
        isProductReplace: Boolean,
    ): MutableList<Item> {
        val items: MutableList<Item> = mutableListOf()
        if (!isProductReplace) {
            items.add(Item.DeleteItem)
        }
        val benefitLabels = createBenefitLabelList(product.benefit, resources, currency, locale)
        return (product.firstQuantityIncrement..product.getQuantity(max) step product.quantityIncrement).mapIndexedTo(
            items,
        ) { i, quantity ->
            val index = i + 1
            Item(
                index,
                product.formatQuantityWithUnitWeight(quantity, locale),
                benefitLabels[index],
            )
        }
    }

    private fun computeMaxItemsAndFooterIfNecessary(
        upperLimitType: UpperLimitType,
        product: Product,
        offerId: String?,
    ): Pair<Int, Item?> = when (upperLimitType) {
        UpperLimitType.STOCK -> {
            with(getProductStock(product, offerId)) {
                Pair(
                    this,
                    footerItem(
                        resources.getQuantityString(
                            R.plurals.quantity_picker_insufficient_stock,
                            this,
                            this,
                        ),
                    ),
                )
            }
        }

        UpperLimitType.BENEFIT -> {
            val max = product.benefit?.maxAllowedProductCount!!
            Pair(
                max,
                footerItem(resources.getString(R.string.quantity_picker_benefit_max, max)),
            )
        }

        UpperLimitType.MAX_ALLOWED -> {
            Pair(
                product.maxQuantityIncrementCount,
                null,
            )
        }
    }

    private fun footerItem(text: String) = Item(-1, text)
    private fun getProductStock(product: Product, offerId: String?): Int {
        if (offerId == null) {
            return product.stock
        } else {
            product.offers?.let { list ->
                return if (list.isEmpty()) {
                    product.marketPlace?.offers?.firstOrNull {
                        it.offerId == offerId
                    }?.stock ?: product.stock
                } else {
                    list.firstOrNull {
                        it.offerId == offerId
                    }?.stock ?: product.stock
                }
            } ?: kotlin.run {
                return product.marketPlace?.offers?.firstOrNull {
                    it.offerId == offerId
                }?.stock ?: product.stock
            }
        }
    }

    internal fun getUpperLimitType(product: Product, offerId: String?): UpperLimitType = when {
        product.benefit?.maxAllowedProductCount.isLessThan(
            getProductStock(
                product,
                offerId,
            ),
        ) -> UpperLimitType.BENEFIT
        getProductStock(
            product,
            offerId,
        ) < product.maxQuantityIncrementCount -> UpperLimitType.STOCK
        else -> UpperLimitType.MAX_ALLOWED
    }

    internal enum class UpperLimitType { STOCK, MAX_ALLOWED, BENEFIT }
}

internal fun createBenefitLabelList(
    benefit: Benefit?,
    resources: Resources,
    currency: Currency,
    locale: Locale,
): SparseArray<QuantityContent.Item.Benefit> = when (benefit) {
    is BundleDiscount -> benefit.createLabelList(resources, locale, currency)
    else -> SparseArray()
}

private fun BundleDiscount.createLabelList(
    resources: Resources,
    locale: Locale,
    currency: Currency,
) = SparseArray<QuantityContent.Item.Benefit>().apply {
    maxAllowedCount?.let { maxAllowedCount ->
        (1..maxAllowedCount).map { index ->
            this.append(
                bundleSize * index,
                QuantityContent.Item.Benefit(
                    createBundleDiscountLabel(
                        amount * index,
                        resources,
                        locale,
                        currency,
                    ),
                ),
            )
        }
    }
}

private fun createBundleDiscountLabel(
    value: Double,
    resources: Resources,
    locale: Locale,
    currency: Currency,
) =
    resources.getString(
        getResourceStringQuantityPicker(),
        PriceFormatter.format(locale, currency, value, round = true),
    ).toHtmlSpanned()

private fun getResourceStringQuantityPicker(): Int {
    return if (CellProductRenderChooser.isProductCellRedesignEnabled) {
        R.string.quantity_picker_benefit_bundle_discount_new
    } else {
        R.string.quantity_picker_benefit_bundle_discount
    }
}
