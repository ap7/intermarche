package com.intermarche.moninter.domain.remoteconfig

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.remoteconfig.Banner.Type
import io.reactivex.Single
import kotlinx.android.parcel.Parcelize

interface RemoteBannersRepository {
    fun getBanners(): Single<List<Banner>>

    fun getBannerById(bannerId: Type): Single<Banner>
}

@Parcelize
data class Banner(
        val id: Type,
        val screen: String,
        val url: String,
        val target: String
): Parcelable {
    enum class Type {
        @SerializedName("fid_stickers") FID_STICKERS
    }
}

