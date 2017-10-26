package com.intermarche.moninter.data.remote.product

import com.google.gson.annotations.SerializedName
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

data class ProductJson(
        @SerializedName("productId") val productId: String?,
        @SerializedName("productEan13") val ean13: String,
        @SerializedName("productItm8") val itm8: String?,
        @SerializedName("brand") val brand: String?,
        @SerializedName("shortLabel") val label: String,
        @SerializedName("packaging") val packaging: String,
        @SerializedName("price") val price: Double,
        @SerializedName("priceNoVat") val priceNoVat: Double? = 0.0,
        @SerializedName("vatRate") val vatRate: Double = 0.0,
        @SerializedName("minAmount") val minAmount: Int,
        @SerializedName("maxAmount") val maxAmount: Int,
        @SerializedName("productCapacity") val weightVolume: Int?,
        @SerializedName("pviIncrement") val pviIncrement: Int,
        @SerializedName("unitMeasure") val measureUnit: String?,
        @SerializedName("productType") val type: ProductTypeJson,
        @SerializedName("unitSalesPriceType") val unitSalesPriceType: UnitSalesPriceTypeJson,
        @SerializedName("promotionEndDate") val promotionEndDate: String? = null,
        @SerializedName("image") val imageUrl: String,
        @SerializedName("stock") val stock: Int?,
        @SerializedName("baseUnit") val unitRatio: Int,
        @SerializedName("PRIXTTC_ORIGINE") val priceOrigin: Double? = null,
        @SerializedName("labels") val labels: List<Label>? = null,
        @SerializedName("infos") val infos: List<Info>? = null,
        @SerializedName("privateData") val privateData: String? = null,
        @SerializedName("flagStock") val stockFlag: Boolean? = null) {

    data class ProductTypeJson(val code: String, val value: String)
    data class UnitSalesPriceTypeJson(val code: String? = null, val value: String)
    data class MeasureUnitJson(val code: String, @SerializedName("libelle") val label: String)
    data class CountdownDiscount(@SerializedName("time_remaining") val countdown: Int, @SerializedName("type_ct_discount") val type: String)
    data class Label(@SerializedName("id") val id: String, @SerializedName("label") val label: String)
    data class Info(@SerializedName("id") val id: String, @SerializedName("picture") val picture: String)
}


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
