package com.intermarche.moninter.data.network.account.newsletter

import com.intermarche.moninter.domain.account.NewsletterOptions

private const val PROMO_INFO = "1"
private const val DRIVE_INFO = "3"
private const val SHOPPING_INFO = "10"

fun NewsletterOptionsJson.toDomain(): NewsletterOptions {
    val optionsPerCode = this.subscriptions.associateBy { it.optionCode }
    return NewsletterOptions(
            voucher = optionsPerCode[SHOPPING_INFO]?.isActive,
            driveInfo = optionsPerCode[DRIVE_INFO]?.isActive,
            promo = optionsPerCode[PROMO_INFO]?.isActive
    )
}

fun NewsletterOptions.toJson(): NewsletterOptionsJson {
    val subscriptions = mutableListOf<NewsletterSubscriptionJson>()
    promo?.let {
        subscriptions += NewsletterSubscriptionJson(it, PROMO_INFO)
    }
    driveInfo?.let {
        subscriptions += NewsletterSubscriptionJson(it, DRIVE_INFO)
    }
    voucher?.let {
        subscriptions += NewsletterSubscriptionJson(it, SHOPPING_INFO)
    }
    return NewsletterOptionsJson(subscriptions)
}