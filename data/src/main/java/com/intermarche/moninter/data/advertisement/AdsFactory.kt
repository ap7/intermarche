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

class AdsFactory(val applicationContext: Application) {


    companion object {
        val KEY_PDV_ID = "key-pdv-id"
        val KEY_OPT_IN = "key-opt-in"
        val KEY_PAGE = "key-page"
        val KEY_RELOAD_CAMPAIGN = "key-reload-campaign"
    }

    val adapters = mutableMapOf<AdPartner, AdsAdapter>()

    fun addPartner(adPartner: AdPartner, adsRepository: AdsRepository) {

        when (adPartner) {
            LUCKY_CART -> if (adsRepository is LuckyCartRepository) {

                adapters[adPartner] = LuckyCartAdapter(applicationContext, adsRepository)

            }
        }
    }

    fun getBannerObservable(adPartner: AdPartner): Observable<Notification<View>>? {
        return adapters[adPartner]?.run {
            this.getBannerObservable()
        }
    }

    fun getClickObservable(adPartner: AdPartner) : Observable<AdClickAction>?{
        return adapters[adPartner]?.run {
            this.getClickObservable()
        }
    }

    fun loadBanner(adPartner: AdPartner, params: Bundle?): Boolean {
        val adapter = adapters[adPartner]

        return adapter?.run {
            this.loadBanner(params)
            true
        } ?: false

    }

    fun clear() {
        for ((partner, adapter) in adapters) {
            adapter.clear()
        }
        adapters.clear()
    }


}