package com.intermarche.moninter.ui.wine.matcha.data

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.ui.wine.matcha.data.BeverageWorldJson.BEER
import com.intermarche.moninter.ui.wine.matcha.data.BeverageWorldJson.SPIRIT
import com.intermarche.moninter.ui.wine.matcha.data.BeverageWorldJson.WINE
import com.matcha.advisor.BeverageWorld

@Keep
data class MatchaShelfConfiguration(val selfList: List<MatchaShelfItem> = emptyList())

@Keep
data class MatchaShelfItem(val shelfId: String, val type: BeverageWorld)

@Keep
data class MatchaShelfItemJson(
    @SerializedName("shelfId")
    val shelfId: String?,
    @SerializedName("type")
    val type: BeverageWorldJson?,
)

@Keep
enum class BeverageWorldJson {
    @SerializedName("beer")
    BEER,

    @SerializedName("spirit")
    SPIRIT,

    @SerializedName("wine")
    WINE,
}

fun BeverageWorldJson.toBeverageWorld() = when (this) {
    BEER -> BeverageWorld.BEER
    SPIRIT -> BeverageWorld.SPIRIT
    WINE -> BeverageWorld.WINE
}

fun MatchaShelfItemJson.mapItem(): MatchaShelfItem? {
    return if (this.shelfId.isNullOrBlank() || this.type == null) {
        null
    } else {
        MatchaShelfItem(shelfId = this.shelfId, type = this.type.toBeverageWorld())
    }
}
