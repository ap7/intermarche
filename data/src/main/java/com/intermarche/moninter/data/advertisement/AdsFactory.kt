package com.intermarche.moninter.data.advertisement

import com.intermarche.moninter.data.advertisement.AdPartner.LUCKY_CART
import com.intermarche.moninter.domain.advertisement.AdsRepository
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository

/**
 * A Factory that returns the specific adapter functions (if the adapter is available) for the selected partner
 * An adapter is initialized by it's repository, so first thing to do is to call addPartner with its repository instance as argument.
 * If a user opt in or opt out, you should pass that information to the factory by calling the optInPartner
 *
 * Steps to take after validation:
 * - load a banner with the desired params and callback
 * - once a banner is loaded you will receive a callback either with a banner object or with an error message indicating what went wrong
 * - to display the ad view, simply call banner.getView, this will create a new instance of the banner view each time it's called
 */
class AdsFactory private constructor() {


    companion object {
        @Volatile private var instance: AdsFactory? = null

        fun getInstance(): AdsFactory {
            instance?.let {
                return it
            } ?: return synchronized(this) {
                instance?.run {
                    this
                } ?: AdsFactory().also {
                    instance = it
                }
            }
        }
    }

    private val partnersMap = mutableMapOf<AdPartner, AdsRepository>()

    private val optInPartners = mutableSetOf<AdPartner>()

    private var adapters = mutableListOf<AdsAdapter>()

    private var lastStoreId : String? = null


    /**
     * add a partner by creating it's repository instance
     * this is by default blocked if the user did not opt in for this partner.
     */
    fun addPartner(adPartner: AdPartner, adsRepository: AdsRepository) {

        when (adPartner) {
            LUCKY_CART -> if (adsRepository is LuckyCartRepository && optInPartners.contains(adPartner)) {

                partnersMap[adPartner] = adsRepository

            }
        }
    }

    /**
     * calling this function would either mean that the user opted in or opted out to the selected partner
     * if the user opts out or does not opt in to this partner, it wouldn't be initialized and so would be ignored
     */
    fun optInPartner(adPartner: AdPartner, optIn: Boolean) {
        if (optIn) {
            optInPartners.add(adPartner)
        } else {
            optInPartners.remove(adPartner)
        }
    }

    /**
     * load a banner for the selected partner and parameters
     */
    fun loadBanner(adPartner: AdPartner, pdvId: String, pageType: String, onAdResultListener: OnAdResultListener) {
        lastStoreId = pdvId
        val repo = partnersMap[adPartner]

        repo?.let { adRepository ->
            if (optInPartners.contains(adPartner))
                when (adPartner) {
                    LUCKY_CART -> {
                        val adapter = LuckyCartAdapter(adRepository as LuckyCartRepository)
                        adapter.loadBanner(pdvId, pageType, onAdResultListener)
                        adapters.add(adapter)
                    }
                }
        }

    }

    fun loadBannerWithLastStoreId(adPartner: AdPartner, pageType: String, onAdResultListener: OnAdResultListener) {
        lastStoreId?.let {
            loadBanner(adPartner, it, pageType, onAdResultListener)
        } ?: onAdResultListener.onError("There is no saved store id")
    }

    fun dismissResults() {
        for (adapter in adapters) {
            adapter.clear()
        }
        adapters.clear()
    }

    fun clear() {
        dismissResults()
        for ((partner, repo) in partnersMap) {
            repo.clear()
        }
    }


}