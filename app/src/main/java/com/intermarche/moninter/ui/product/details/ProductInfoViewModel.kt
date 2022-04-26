package com.intermarche.moninter.ui.product.details

import android.content.Context
import android.text.Spanned
import androidx.databinding.ObservableArrayList
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.ORIGIN_INFO_KEY
import com.intermarche.moninter.domain.product.details.OriginInfo
import com.intermarche.moninter.domain.product.details.OriginInfosProductType
import com.intermarche.moninter.domain.product.details.ProductInfoSection.Companion.ALLERGENE_ID
import com.intermarche.moninter.domain.product.details.ProductInformations
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.widget.AlcoholBannerViewModel
import com.intermarche.moninter.ui.widget.ItemSeparatorViewModel
import com.intermarche.moninter.utils.android.capitalized
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.countryLocale

class ProductInfoViewModel(
    private val productInfo: ProductInformations?,
    val origin: OriginInfosProductType?,
    private val isPresentAlcoholProduct: Boolean? = false
) {
    val hasOrigin = origin != null
    val sectionLabel = productInfo?.label

    fun getOrigin(context: Context): String {
        return origin?.infos?.joinToString("\n") { it.format(context) } ?: ""
    }

    fun getItems(context: Context): List<AutobindedViewModel> {
        val sections = ObservableArrayList<AutobindedViewModel>()
        sections.clear()

        isPresentAlcoholProduct?.let {
            if (it) {
                sections.add(AlcoholBannerViewModel(R.layout.alcohol_item_layout))
                sections.add(ItemSeparatorViewModel())
            }
        }

        if (hasOrigin) {
            sections.add(
                ProductInfoItemView(
                    label = context.getString(R.string.product_details_origin),
                    value = getOrigin(context).toHtmlSpanned()
                )
            )
        }

        productInfo?.sections?.forEach {
            var value = it.value
            if (it.id == ALLERGENE_ID) {
                value = it.value.replace(";", ", ").uppercase(countryLocale)
            }
            sections.add(ProductInfoItemView(label = it.label, value = value.toHtmlSpanned()))
        }

        return sections
    }
}

fun OriginInfo.format(context: Context): String {
    return when (this.originInfoKeys) {
        ORIGIN_INFO_KEY.FISHING_ZONE -> context.getString(
            R.string.product_details_fishing_zone,
            this.formatValue(context)
        )
        ORIGIN_INFO_KEY.FISHING_SUB_ZONE -> context.getString(
            R.string.product_details_sub_fishing_zone,
            this.formatValue(context)
        )
        ORIGIN_INFO_KEY.ORIGIN -> context.getString(
            R.string.product_details_origin_country,
            this.formatValue(context)
        )
        ORIGIN_INFO_KEY.CATEGORY -> context.getString(
            R.string.product_details_category,
            this.formatValue(context)
        )
        ORIGIN_INFO_KEY.CALIBRE -> context.getString(
            R.string.product_details_calibre,
            this.formatValue(context)
        )
        ORIGIN_INFO_KEY.TREATMENT -> context.getString(
            R.string.product_details_treatement,
            this.formatValue(context)
        )
        ORIGIN_INFO_KEY.VARIETY -> context.getString(
            R.string.product_details_origin_variety,
            this.formatValue(context)
        )
        ORIGIN_INFO_KEY.KILLED_AT -> context.getString(
            R.string.product_details_origin_killed_at,
            this.formatValue(context)
        )
        ORIGIN_INFO_KEY.BORN_AT -> context.getString(
            R.string.product_details_origin_borned_at,
            this.formatValue(context)
        )
        ORIGIN_INFO_KEY.SPECIE -> context.getString(
            R.string.product_details_specie,
            this.formatValue(context)
        )
        ORIGIN_INFO_KEY.RAISED_AT -> context.getString(
            R.string.product_details_origin_raised_at,
            this.formatValue(context)
        )
    }
}

fun OriginInfo.formatValue(context: Context): String {
    val valueFormatted =
        if (this.value == "-" && this.originInfoKeys.isMandatory) context.getString(R.string.not_disclosed)
        else this.value.capitalized()
    return if (this.originInfoKeys.isHighlighted) "<big>$valueFormatted</big>" else valueFormatted
}

class ProductInfoItemView(val label: String?, val value: Spanned?) : AutobindedViewModel {
    override val layout: Int = R.layout.product_details_info_item
    override val variable: Int = BR.model
}
