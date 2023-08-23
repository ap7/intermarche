package com.intermarche.moninter.data.network.loyalty

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.stickers.StickersOperation
import com.intermarche.moninter.domain.stickers.StickersOperation.Status
import com.intermarche.moninter.domain.stickers.StickersOperation.Type

@Keep
data class PromoStickersResponseJson(
    @SerializedName("operations") val operations: List<PromoStickerResponse>,
) {
    @Keep
    data class PromoStickerResponse(
        @SerializedName("code") val code: String?,
        @SerializedName("shortName") val shortName: String?,
        @SerializedName("startDate") val startDate: String?,
        @SerializedName("earnEndDate") val earnEndDate: String?,
        @SerializedName("burnEndDate") val burnEndDate: String?,
        @SerializedName("status") val status: Status?,
        @SerializedName("type") val type: Type?,
        @SerializedName("earnCountDown") val earnCountdown: Int?,
        @SerializedName("burnCountDown") val burnCountdown: Int?,
        @SerializedName("title") val title: String?,
        @SerializedName("logo") val logo: String?,
        @SerializedName("color") val color: String?,
        @SerializedName("description") val description: String?,
        @SerializedName("links") val links: List<PromoStickerLink>,
        @SerializedName("associatedStoreId") val associatedStoreId: String?,
    )

    @Keep
    data class PromoStickerLink(
        @SerializedName("type") val type: String,
        @SerializedName("url") val url: String,
    )

    fun toDomain(): List<StickersOperation> {
        return operations.map { it.toDomain() }
    }

    private fun PromoStickerResponse.toDomain(): StickersOperation {
        return StickersOperation(
            code = code!!,
            shortName = shortName,
            startDate = startDate!!,
            earnEndDate = earnEndDate!!,
            burnEndDate = burnEndDate!!,
            status = status!!,
            type = type ?: Type.DIGITAL,
            earnCountDown = earnCountdown!!,
            burnCountDown = burnCountdown!!,
            title = title,
            logoUrl = logo,
            color = color,
            description = description,
            modalityUrl = links.find { it.type == "modality" }?.url,
            landingUrl = links.find { it.type == "landing" }!!.url,
            bookingUrl = links.find { it.type == "booking" }?.url,
            associatedStoreId = associatedStoreId,
        )
    }
}
