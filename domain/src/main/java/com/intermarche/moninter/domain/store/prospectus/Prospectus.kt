package com.intermarche.moninter.domain.store.prospectus

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.AddToCartRules
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Prospectus(val pages: List<ProspectusPage>, @SerializedName("products_filters") var prospectusProducts: ProspectusProducts? = null) : Parcelable {
    @Parcelize
    data class ProspectusPage(
            val pageImageUrl: String,
            val position: Int,
            val zooms: List<Zoom> = emptyList()) : Parcelable {
        @Parcelize
        data class Zoom(val x: Int, val y: Int, val height: Int, val width: Int, val mainImageUrl: String, val srcMiddleUrl: String, val id: Int, val info: String, val mecaResult: String?, val productEAN: String?, val weightIncrement: Int?, val minimumWeight: Int?, val maxCartQuantity: Int?, val stock: Int?, val order: Int?, val addToCartRules: AddToCartRules?, val price: Double?, val unitPrice: Double?, val itemId: String?) : Parcelable
    }
}
