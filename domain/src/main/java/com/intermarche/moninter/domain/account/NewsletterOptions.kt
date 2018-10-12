package com.intermarche.moninter.domain.account

/**
 * User options to decide the contents of the notifications sent via email (when email opt-in is active)
 */
data class NewsletterOptions(val driveInfo: Boolean?, val promo: Boolean?, val voucher: Boolean?)