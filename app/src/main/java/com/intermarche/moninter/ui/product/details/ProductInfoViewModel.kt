package com.intermarche.moninter.ui.product.details

import android.content.Context
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.ALLERGENES
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORAMTIONS_ALCOOL
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.DEGRES_ALCOOL
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORAMTIONS_AVANTAGES
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORMATIONS_INGREDIENTS
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORMATIONS_LEGALES
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORMATIONS_PRATIQUES
import com.intermarche.moninter.domain.product.details.ProductInfoSectionIdValues.INFORMATION_FABRICANT
import com.intermarche.moninter.domain.product.details.ProductInformations
import com.intermarche.moninter.domain.product.details.ProductOrigin
import com.intermarche.moninter.utils.android.toHtmlSpanned

class ProductInfoViewModel(productInfo: ProductInformations, val origin: ProductOrigin?) {
    val hasOrigin = origin?.origin != null || origin?.killedAt != null || origin?.raisedAt != null
    val sectionLabel = productInfo.label

    fun getOrigin(context: Context) = StringBuilder().run {
        origin?.origin?.let {
            append(context.getString(R.string.product_details_origin_country, it))
        }
        origin?.raisedAt?.let {
            append(context.getString(R.string.product_details_origin_raised_at, it))
        }
        origin?.killedAt?.let {
            append(context.getString(R.string.product_details_origin_killed_at, it))
        }
        toString()
    }

    val specie = origin?.specie

    val advantages = productInfo.sections?.firstOrNull {
        it.id == INFORAMTIONS_AVANTAGES
    }?.value?.toHtmlSpanned()

    val ingredients = productInfo.sections?.firstOrNull {
        it.id == INFORMATIONS_INGREDIENTS
    }?.value?.toHtmlSpanned()

    val allergens = productInfo.sections?.firstOrNull {
        it.id == ALLERGENES
    }?.value?.replace(";", ", ")?.toUpperCase()

    val producer = productInfo.sections?.firstOrNull {
        it.id == INFORMATION_FABRICANT
    }?.value?.toHtmlSpanned()

    private val notice = productInfo.sections?.firstOrNull {
        it.id == INFORMATIONS_PRATIQUES
    }?.value

    private val legal = productInfo.sections?.firstOrNull {
        it.id == INFORMATIONS_LEGALES
    }?.value
    val alcoholDegree = productInfo.sections?.firstOrNull {
        it.id== DEGRES_ALCOOL
    }?.value
    val useful = when {
        notice == null -> legal?.toHtmlSpanned()
        legal == null -> notice?.toHtmlSpanned()
        else -> ("$notice<br>$legal").toHtmlSpanned()
    }

    val alcoholDegree = productInfo.sections?.firstOrNull {
        it.id == INFORAMTIONS_ALCOOL
    }?.value
}