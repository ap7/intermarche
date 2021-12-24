package com.intermarche.moninter.domain.account

import io.reactivex.Completable
import io.reactivex.Single

interface NewsletterService {

    fun getNewsletterOptions(force: Boolean = false): Single<NewsletterOptions>

    fun updateNewsletterIfNecessary(options: NewsletterOptions): Completable
}
