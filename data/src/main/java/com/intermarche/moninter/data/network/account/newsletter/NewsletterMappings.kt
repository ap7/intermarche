package com.intermarche.moninter.data.network.account.newsletter

import com.intermarche.moninter.domain.account.NewsletterOption
import com.intermarche.moninter.domain.account.NewsletterOptions

private const val PROMO_INFO = "1"
private const val DRIVE_INFO = "3"
private const val FID_INFO = "2"
private const val STORE_NEWS = "9"

fun NewsletterOptionsJson.toDomain(): NewsletterOptions {
    val optionsPerCode = this.subscriptions.associateBy { it.optionCode }
    return NewsletterOptions(
        fid = optionsPerCode.findNewsLetterOption(FID_INFO),
        driveInfo = optionsPerCode.findNewsLetterOption(DRIVE_INFO),
        promo = optionsPerCode.findNewsLetterOption(PROMO_INFO),
        storeNews = optionsPerCode.findNewsLetterOption(STORE_NEWS),
    )
}

fun Map<String, NewsletterSubscriptionJson>.findNewsLetterOption(code: String): NewsletterOption? {
    return this[code]?.let {
        NewsletterOption(it.title, it.isActive)
    }
}

fun NewsletterOptions.toJson(): NewsletterOptionsJson {
    val subscriptions = mutableListOf<NewsletterSubscriptionJson>()
    promo?.let {
        subscriptions += NewsletterSubscriptionJson(it.isActive, it.title, PROMO_INFO)
    }
    driveInfo?.let {
        subscriptions += NewsletterSubscriptionJson(it.isActive, it.title, DRIVE_INFO)
    }
    fid?.let {
        subscriptions += NewsletterSubscriptionJson(it.isActive, it.title, FID_INFO)
    }
    storeNews?.let {
        subscriptions += NewsletterSubscriptionJson(it.isActive, it.title, STORE_NEWS)
    }
    return NewsletterOptionsJson(subscriptions)
}
