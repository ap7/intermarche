package com.intermarche.moninter.data.network.account.newsletter

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class NewsletterOptionsJson(
    @SerializedName("abonnements") val subscriptions: List<NewsletterSubscriptionJson>
)

@Keep
data class NewsletterSubscriptionJson(
    @SerializedName("abo") val isActive: Boolean,
    @SerializedName("libelle") val title: String,
    @SerializedName("code") val optionCode: String
)
