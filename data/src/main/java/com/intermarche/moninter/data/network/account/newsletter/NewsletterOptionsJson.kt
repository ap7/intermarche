package com.intermarche.moninter.data.network.account.newsletter

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class NewsletterOptionsJson(
    @SerializedName("subscriptions") val subscriptions: List<NewsletterSubscriptionJson>,
)

@Keep
data class NewsletterSubscriptionJson(
    @SerializedName("subscribed") val isActive: Boolean,
    @SerializedName("label") val title: String,
    @SerializedName("code") val optionCode: String,
)
