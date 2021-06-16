package com.intermarche.moninter.data.network.store.prospectus

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.AddToCartRulesJson

data class ProspectusResponseJson(@SerializedName("message") val message: String,
                                  @SerializedName("catalog") val catalog: ProspectusJson) {

    data class ProspectusJson(@SerializedName("pages") val pages: List<ProspectusDoublePageJson>) {

        data class ProspectusDoublePageJson(@SerializedName("pageNumber") val pageNumber: String,
                                            @SerializedName("doublepage") val doublepage: List<ProspectusPageJson>) {

            data class ProspectusPageJson(@SerializedName("background") val prospectusPageUrl: String,
                                          @SerializedName("zooms") val zooms: List<ProspectusZoomJson> = emptyList()) {

                data class ProspectusZoomJson(@SerializedName("x") val x: Int,
                                              @SerializedName("y") val y: Int,
                                              @SerializedName("height") val height: Int,
                                              @SerializedName("width") val width: Int,
                                              @SerializedName("order") val order: Int?,
                                              @SerializedName("mecaTextPromo") val mecaTextPromo: String?,
                                              @SerializedName("weightIncrement") val weightIncrement: Int?,
                                              @SerializedName("minimumWeight") val minimumWeight: Int?,
                                              @SerializedName("maxCartQuantity") val maxCartQuantity: Int?,
                                              @SerializedName("stock") val stock: Int?,
                                              @SerializedName("price") val price: Double?,
                                              @SerializedName("unitPrice") val unitPrice: Double?,
                                              @SerializedName("main_image", alternate = ["mainImage"]) val mainImageUrl: String?,
                                              @SerializedName("src_middle", alternate = ["srcMiddle"]) val srcMiddleUrl: String?,
                                              @SerializedName("id", alternate = ["zoomId"]) val id: Int,
                                              @SerializedName("info") val info: String,
                                              @SerializedName("itemId") val itemId: Int?,
                                              @SerializedName("productEAN") val productEan: String?,
                                              @SerializedName("addToCartRules") val addToCartRulesJson: AddToCartRulesJson?,
                                              @SerializedName("meca_result", alternate = ["mecaResult"]) val mecaResult: String?)
            }

        }
    }
}

