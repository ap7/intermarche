package com.intermarche.moninter.data.advertisement

import android.os.Bundle
import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import timber.log.Timber

class LuckyCartAdapter(val luckyCartRepository: LuckyCartRepository)
    : AdsAdapter() {

    private lateinit var pdvId: String

    private lateinit var pageType: String

    private var adsEmplacements: AdsEmplacements? = null

    private var onAdResultListener: OnAdResultListener? = null


    override fun loadBanner(params: Bundle, onAdResultListener: OnAdResultListener?) {

        params.getString(AdsFactory.KEY_PDV_ID, null)?.let { pdv ->
            params.getString(AdsFactory.KEY_PAGE, null)?.let { type ->
                pdvId = pdv
                pageType = type

                this.onAdResultListener = onAdResultListener

                loadCampaign()
                return
            }
        }

        onAdResultListener?.onError("insufficient params")

    }

    private fun loadCampaign() {
        addSubscription(
                luckyCartRepository.getEmplacements(pageType, true)
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe({
                                       adsEmplacements = it
                                       loadBanner()
                                   }, { error ->
                                       onAdResultListener?.let {
                                           it.onError("could not load campaign")
                                           Timber.e(error)
                                       }
                                   })

        )
    }

    private fun loadBanner() {

        onAdResultListener?.let { onAdResult ->

            luckyCartRepository.getSavedAd(pageType)?.let {
                onAdResult.onAdReady(LuckyCartBanner(luckyCartRepository, pdvId, it))
                return
            }

            when (pageType) {
                AdsEmplacements.PAGE_HOME -> fetchAd(adsEmplacements?.homepage, pageType)
                AdsEmplacements.PAGE_PROMOTIONS -> fetchAd(adsEmplacements?.promotions, pageType)
                else -> onAdResult.onError("$pageType was not found")
            }
        }

    }

    private fun fetchAd(adEmplacement: List<String>?, type: String) {
        adEmplacement?.run {
            if (isNotEmpty()) {
                luckyCartRepository
                        .getAd(type, get(0))
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe({ ad ->
                                       onAdResultListener?.let { result ->
                                           luckyCartRepository.saveAd(pageType, ad)
                                           result.onAdReady(LuckyCartBanner(luckyCartRepository, pdvId, ad))
                                       }


                                   }, {
                                       onAdResultListener?.onError("error retrieving banner: $it")
                                   })
            } else {
                onAdResultListener?.onError("$type is empty")
            }
        }
                ?: onAdResultListener?.onError("$type is not available.")
    }

    override fun clear() {
        onAdResultListener = null
        super.clear()
    }
}