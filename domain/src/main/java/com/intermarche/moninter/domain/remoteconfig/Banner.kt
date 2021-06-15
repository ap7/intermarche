package com.intermarche.moninter.domain.remoteconfig

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.LocalDate
import java.util.Date

@Parcelize
data class Banner(
    val id: Type,
    val screen: String,
    val url: String,
    val target: String?,
    val startDate: LocalDate?,
    val endDate: LocalDate?
): Parcelable {
    enum class Type {
        @SerializedName("fid_stickers") FID_STICKERS
    }
}