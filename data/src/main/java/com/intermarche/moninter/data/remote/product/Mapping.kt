package com.intermarche.moninter.data.remote.product

import com.intermarche.moninter.domain.Product
import com.intermarche.moninter.domain.Product.Info
import com.intermarche.moninter.domain.Product.Label
import com.intermarche.moninter.domain.Product.MeasureUnitCalculated
import com.intermarche.moninter.domain.Product.ProductType
import com.intermarche.moninter.domain.Product.ProductType.PPV
import com.intermarche.moninter.domain.Product.ProductType.PU
import com.intermarche.moninter.domain.Product.ProductType.PUP
import com.intermarche.moninter.domain.Product.ProductType.PUV
import com.intermarche.moninter.domain.Product.ProductType.PVI
import java.text.SimpleDateFormat
import java.util.Locale


fun ProductJson.toProduct(): Product {
    val type = ProductType.valueOf(type.code)
    val roundedMeasureUnitPrice: Double
    roundedMeasureUnitPrice = when (type) {
        PU -> Math.round(100.0 * price) / 100.0
        PVI, PUP, PUV, PPV -> Math.round(100.0 * (price * if (unitRatio == 0) 1000 else unitRatio) / weightVolume!!) / 100.0
    }
    val dateFormat = SimpleDateFormat("YYYY-MM-dd", Locale.FRENCH)
    return com.intermarche.moninter.domain.Product(ean13 = ean13,
                                                   brand = brand,
                                                   label = label,
                                                   conditioning = packaging,
                                                   volume = weightVolume,
                                                   price = price,
                                                   priceOrigin = priceOrigin,
                                                   minQuantity = if (minAmount == 0) pviIncrement else minAmount,
                                                   maxQuantity = maxAmount,
                                                   quantityInterval = pviIncrement,
                                                   stock = stock,
                                                   type = type,
                                                   measureUnit = measureUnit ?: when (type) {
                                                       PU -> null
                                                       PVI, PUP, PPV -> "g"
                                                       PUV -> "ml"
                                                   },
                                                   measureUnitCalculated = MeasureUnitCalculated(unitSalesPriceType.value, if (unitRatio == 0) 1000 else unitRatio, roundedMeasureUnitPrice),
                                                   labels = labels?.map { it.toLabel() },
                                                   infos = infos?.map { it.toInfo() },
                                                   countdownDiscount = if (promotionEndDate != null) dateFormat.parse(promotionEndDate).time else null,
                                                   imageUrl = imageUrl,
                                                   privateData = privateData,
                                                   stockFlag = stockFlag ?: false
    )
}

fun ProductJson.Label.toLabel(): Label {
    return Label(id = id,
                 label = label)
}

fun ProductJson.Info.toInfo(): Info {
    return Info(id = id,
                picture = picture)

}