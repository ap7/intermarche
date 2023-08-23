package com.intermarche.moninter.ui.product.details

import android.content.Context
import android.text.Spanned
import androidx.databinding.ObservableArrayList
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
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
    val origin: Map<String, String>?,
    private val isPresentAlcoholProduct: Boolean? = false,
) {
    val sectionLabel = productInfo?.label

    private fun formatOriginItemList(origin: Map<String, String>, context: Context): String {
        return origin.mapNotNull { it.formatOriginItem(context) }.joinToString("\n")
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

        if (origin != null) {
            sections.add(
                ProductInfoItemView(
                    label = context.getString(R.string.product_details_origin),
                    value = formatOriginItemList(origin = origin, context).toHtmlSpanned(),
                ),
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

@Suppress("CyclomaticComplexMethod", "LongMethod")
internal fun Map.Entry<String, String>.formatOriginItem(context: Context): String? {
    return when (this.key) {
        "paysNaissance" -> context.getString(
            R.string.product_details_origin_borned_at,
            this.value.formatOriginValue(context),
        )
        "paysAbattage" -> context.getString(
            R.string.product_details_origin_killed_at,
            this.value.formatOriginValue(context, true),
        )
        "paysElevage" -> context.getString(
            R.string.product_details_origin_raised_at,
            this.value.formatOriginValue(context),
        )
        "ageAbattage" -> context.getString(
            R.string.product_details_origin_killed_age,
            this.value.formatOriginValue(context),
        )
        "categorieVolaille" -> context.getString(
            R.string.product_details_origin_volaille_cat,
            this.value.formatOriginValue(context),
        )
        "destinationCulinaire" ->
            context.getString(
                R.string.product_details_origin_destination_culinaire,
                this.value.formatOriginValue(context),
            )
        "decongele" -> context.getString(
            R.string.product_details_origin_decongele,
            this.value.formatOriginValue(context),
        )
        "zonePeche" -> context.getString(
            R.string.product_details_fishing_zone,
            this.value.formatOriginValue(context, true),
        )
        "sousZonePeche" -> context.getString(
            R.string.product_details_sub_fishing_zone,
            this.value.formatOriginValue(context),
        )
        "methodeCapture" -> context.getString(
            R.string.product_details_fisihing_methode,
            this.value.formatOriginValue(context),
        )
        "enginPeche" -> context.getString(
            R.string.product_details_fisihing_methode,
            this.value.formatOriginValue(context = context),
        )
        "categorie" -> context.getString(
            R.string.product_details_category,
            this.value.formatOriginValue(context = context),
        )
        "calibre" ->
            context.getString(
                R.string.product_details_calibre,
                this.value.formatOriginValue(context = context),
            )
        "variete" -> context.getString(
            R.string.product_details_origin_variety,
            this.value.formatOriginValue(context = context),
        )
        "traitementChimique" -> context.getString(
            R.string.product_details_treatement,
            this.value.formatOriginValue(context = context),
        )
        "espece" -> context.getString(
            R.string.product_details_specie,
            this.value.formatOriginValue(context = context),
        )
        "allergene" -> context.getString(
            R.string.product_details_allergens_info,
            this.value.formatOriginValue(context = context),
        )
        "origine" -> context.getString(
            R.string.product_details_origin_origin_info,
            this.value.formatOriginValue(context = context, true),
        )
        else -> null
    }
}

internal fun String.formatOriginValue(context: Context, isHighlighted: Boolean = false): String {
    val valueFormatted =
        if (this == "-") {
            context.getString(R.string.not_disclosed)
        } else {
            this.capitalized()
        }
    return if (isHighlighted) "<big>$valueFormatted</big>" else valueFormatted
}

class ProductInfoItemView(val label: String?, val value: Spanned?) : AutobindedViewModel {
    override val layout: Int = R.layout.product_details_info_item
    override val variable: Int = BR.model
}
