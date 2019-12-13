package com.intermarche.moninter.data.advertisement

import android.app.Application
import android.os.Bundle
import android.view.View
import com.intermarche.moninter.data.advertisement.AdPartner.LUCKY_CART
import com.intermarche.moninter.domain.advertisement.Action
import com.intermarche.moninter.domain.advertisement.AdsRepository
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import io.reactivex.Notification
import io.reactivex.Observable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.subjects.PublishSubject

class AdsFactory private constructor(val applicationContext: Application) {


    companion object {
        val KEY_PDV_ID = "key-pdv-id"
        val KEY_OPT_IN = "key-opt-in"
        val KEY_PAGE = "key-page"
        val KEY_RELOAD_CAMPAIGN = "key-reload-campaign"

        @Volatile private var instance: AdsFactory? = null

        fun getInstance(applicationContext: Application): AdsFactory {
            instance?.let {
                return it
            } ?: return synchronized(this) {
                instance?.run {
                    this
                } ?: AdsFactory(applicationContext).also {
                    instance = it
                }
            }
        }
    }

    private val adapters = mutableMapOf<AdPartner, AdsAdapter>()

    private val optInPartners = mutableSetOf<AdPartner>()

    fun addPartner(adPartner: AdPartner, adsRepository: AdsRepository) {

        when (adPartner) {
            LUCKY_CART -> if (adsRepository is LuckyCartRepository && optInPartners.contains(adPartner)) {

                adapters[adPartner] = LuckyCartAdapter(applicationContext, adsRepository)

            }
        }
    }

    fun optInPartner(adPartner: AdPartner, optIn: Boolean){
        if (optIn) {
            optInPartners.add(adPartner)
        } else {
            optInPartners.remove(adPartner)
        }
    }

    fun getBannerObservable(adPartner: AdPartner): Observable<Notification<View>>? {
        return adapters[adPartner]?.run {
            if (optInPartners.contains(adPartner)) {
                this.getBannerObservable()
            } else null
        }
    }

    fun getClickObservable(adPartner: AdPartner) : Observable<AdClickAction>?{
        return adapters[adPartner]?.run {
            if (optInPartners.contains(adPartner)) {
                this.getClickObservable()
            } else null
        }


    }

    fun loadBanner(adPartner: AdPartner, params: Bundle?): Boolean {
        val adapter = adapters[adPartner]

        return adapter?.run {
            if (optInPartners.contains(adPartner)) {
                this.loadBanner(params)
                false
            } else false
        } ?: false

    }

    fun clear() {
        for ((partner, adapter) in adapters) {
            adapter.clear()
        }
        adapters.clear()
    }


}