package com.intermarche.moninter.data.network.account.newsletter

import com.google.gson.annotations.SerializedName

data class NewsletterOptionsJson(@SerializedName("abonnements") val subscriptions: List<NewsletterSubscriptionJson>)

data class NewsletterSubscriptionJson(
        @SerializedName("abo") val isActive: Boolean,
        @SerializedName("libelle") val title: String,
        @SerializedName("code") val optionCode: String
)