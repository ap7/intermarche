package com.intermarche.moninter.ui.product.details

import android.content.Context
import android.text.Spanned
import androidx.databinding.ObservableArrayList
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.ALLERGENES
import com.intermarche.moninter.domain.product.details.ProductInformations
import com.intermarche.moninter.domain.product.details.ProductOrigin
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.android.toHtmlSpanned
import java.util.Locale

class ProductInfoViewModel(val productInfo: ProductInformations, val origin: ProductOrigin?) {
    val hasOrigin = origin?.origin != null || origin?.killedAt != null || origin?.raisedAt != null
    val sectionLabel = productInfo.label

    fun getOrigin(context: Context) = StringBuilder().run {
        origin?.origin?.let {
            appendln(context.getString(R.string.product_details_origin_country, it))
        }
        origin?.specie?.let {
            appendln(context.getString(R.string.product_details_origin_specie, it))
        }
        origin?.raisedAt?.let {
            appendln(context.getString(R.string.product_details_origin_raised_at, it))
        }
        origin?.killedAt?.let {
            appendln(context.getString(R.string.product_details_origin_killed_at, it))
        }

        removeSuffix("\n").toString()

    }

    fun getItems(context: Context): List<ProductInfoItemView> {
        val sections = ObservableArrayList<ProductInfoItemView>()
        sections.clear()
        if (hasOrigin) {
            sections.add(ProductInfoItemView(label = context.getString(R.string.product_details_origin), value = getOrigin(context).toHtmlSpanned()))
        }

        productInfo.sections?.forEach {
            var value = it.value
            if (it.id==ALLERGENES){
                value = it.value.replace(";",", ").toUpperCase(Locale.FRANCE)
            }
            sections.add(ProductInfoItemView(label = it.label, value = value.toHtmlSpanned()))

        }
        return sections

    }
}

class ProductInfoItemView(val label: String?, val value: Spanned?) : AutobindedViewModel {
    override val layout: Int = R.layout.product_details_info_item
    override val variable: Int = BR.model
}
