package com.intermarche.moninter.domain.remoteconfig

import android.os.Parcelable
import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize
import org.threeten.bp.LocalDate

@Parcelize
@Keep
data class Banner(
    val id: Type,
    val screen: String,
    val url: String,
    val target: String?,
    val startDate: LocalDate?,
    val endDate: LocalDate?,
) : Parcelable {
    @Keep
    enum class Type {
        @SerializedName("fid_stickers")
        FID_STICKERS,
    }
}
