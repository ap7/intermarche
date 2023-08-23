package com.intermarche.moninter.data.network.shopAnimations

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class ShopAnimationsJson(
    @SerializedName("animations") val animations: List<ShopAnimationJson>?,
)

@Keep
data class ShopAnimationJson(
    @SerializedName("identifiant") val id: Int,
    @SerializedName("titre") val title: String?,
    @SerializedName("texte") val text: String?,
    @SerializedName("footer") val footerText: String?,
    @SerializedName("ordre") val order: Int,
    @SerializedName("images") val images: List<ShopAnimationImageJson>,
    @SerializedName("actions") val actions: List<ShopAnimationActionsJson>?,
    @SerializedName("type") val type: AnimationTypeJson,
    @SerializedName("animations") val childAnimations: List<ShopAnimationJson>?,
)

@Keep
data class ShopAnimationActionsJson(
    @SerializedName("type") val type: ActionTypeJson,
    @SerializedName("typeAction") val typeActionUrl: ActionTypeUrlJson?,
    @SerializedName("valeur") val value: String,
    @SerializedName("texte") val text: String?,
)

@Keep
data class ShopAnimationImageJson(
    @SerializedName("url") val url: String,
    @SerializedName("type") val type: ImageTypeJson,
)

@Keep
enum class ImageTypeJson {
    @SerializedName("BACKGROUND")
    BACKGROUND,

    @SerializedName("FOREGROUND")
    FOREGROUND,
}

@Keep
enum class ActionTypeJson {
    @SerializedName("BOUTIQUE")
    SHOP,

    @SerializedName("HTTP")
    URL,
}

@Keep
enum class ActionTypeUrlJson {
    @SerializedName("LANDING_PAGE")
    LANDING_PAGE,

    @SerializedName("REGLEMENT")
    JACKPOT_URL,
}

@Keep
enum class AnimationTypeJson {
    @SerializedName("ENVELOPPE")
    CONTAINER,

    @SerializedName("CONTENU")
    CONTENT,

    @SerializedName("JEUX_CONCOURS")
    JACKPOT,
}
