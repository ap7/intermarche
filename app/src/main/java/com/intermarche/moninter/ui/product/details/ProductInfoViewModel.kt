package com.intermarche.moninter.ui.product.details

import android.text.Spanned
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.ProductInformations
import com.intermarche.moninter.domain.product.details.ProductOrigin
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.android.toHtmlSpanned

class ProductInfoViewModel(productInfo: ProductInformations, private val origin: List<ProductOrigin>?) {
    val leftDrawableUrl = productInfo.pictoUrl
    val sectionLabel = productInfo.label

    val data = ArrayList<AutobindedViewModel>()
    val informationsList: List<AutobindedViewModel> = productInfo.run {

        //set origin section if not null
        origin?.let {
            data.add(InformationLine("Origine", getOrigin().toHtmlSpanned()))
        }

        this.sections?.map {
            data.add(InformationLine(it.label, it.value.toHtmlSpanned()))
        }

        data
    }

    private fun getOrigin() = StringBuilder().run {

        val origins = StringBuilder().run {
            origin?.map {
                it.origin
            }?.map {
                it?.let { append(it, " ") }
            }
            toString()
        }

        if (origins.isNotEmpty()) {
            append("Pays d'origine : $origins <br/>")
        }

        val raisedAt =StringBuilder().run {
            origin?.map {
                it.raisedAt
            }?.map {
                it?.let { append(it, " ") }
            }
            toString()
        }
        if (raisedAt.isNotEmpty()) {
            append("Élevé en : $raisedAt <br/>")
        }

        val killedAt =StringBuilder().run {
            origin?.map {
                it.killedAt
            }?.map {
                it?.let { append(it, " ") }
            }
            toString()
        }
        if (killedAt.isNotEmpty()) {
            append("Abattu en : $killedAt")
        }
        toString()
    }

}

class InformationLine(val title: String,
                      val value: Spanned,
                      override val layout: Int = R.layout.product_detail_informations_info_line,
                      override val variable: Int = BR.model
) : AutobindedViewModel
