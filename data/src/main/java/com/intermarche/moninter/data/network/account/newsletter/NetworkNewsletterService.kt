package com.intermarche.moninter.data.network.account.newsletter

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.account.NewsletterOptions
import com.intermarche.moninter.domain.account.NewsletterService
import io.reactivex.Completable
import io.reactivex.Single
import timber.log.Timber

class NetworkNewsletterService(private val onlinePreferences: OnlinePreferences,
                               private val newsletterApi: NewsletterApi,
                               private val newsletterPostApi: NewsletterPostApi,
                               private val localStorage: LocalNewsletterOptionsStorage) : NewsletterService {

    override fun getNewsletterOptions(force: Boolean): Single<NewsletterOptions> {
        if (!force) {
            localStorage.localOptions?.let { return Single.just(it) }
        }

        val authProfile = onlinePreferences.getAuthProfile()
                ?: return Single.error(IllegalStateException("An auth profile should be present at that point !"))

        return newsletterApi.getNewsletterOptions(authProfile.accountId)
                .map { it.toDomain() }
                .doAfterSuccess { localStorage.localOptions = it }

    }

    override fun updateNewsletterIfNecessary(options: NewsletterOptions): Completable {
        if (localStorage.localOptions == options) {
            Timber.i("Newsletter options did not change since last call. Skipping update.")
            return Completable.complete()
        }

        val authProfile = onlinePreferences.getAuthProfile()
                ?: return Completable.error(IllegalStateException("An auth profile should be present at that point !"))

        return newsletterPostApi.updateNewsletterOptions(authProfile.accountId, options.toJson())
                .doOnComplete { localStorage.localOptions = options }
    }
}