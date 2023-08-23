package com.intermarche.moninter.domain.account

/**
 * User options to decide the contents of the notifications sent via email (when email opt-in is active)
 */
data class NewsletterOptions(
    val driveInfo: NewsletterOption?,
    val promo: NewsletterOption?,
    val fid: NewsletterOption?,
    val storeNews: NewsletterOption?,
)

data class NewsletterOption(val title: String, val isActive: Boolean)
