package com.intermarche.moninter.data.advertisement

import android.os.Bundle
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
class AdsFactory {

    companion object {
        val KEY_PDV_ID = "key-pdv-id"
        val KEY_PAGE = "key-page"
    }

    private val partnersMap = mutableMapOf<AdPartner, AdsRepository>()

    private val optInPartners = mutableSetOf<AdPartner>()

    private var adapters = mutableMapOf<AdPartner, ArrayList<AdsAdapter>>()

    /**
     * add a partner by creating it's repository instance
     * this is by default blocked if the user did not opt in for this partner.
     */
    fun addPartner(adPartner: AdPartner, adsRepository: AdsRepository) {

        when (adPartner) {
            LUCKY_CART -> if (adsRepository is LuckyCartRepository) {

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
    fun loadBanner(adPartner: AdPartner, params: Bundle, onAdResultListener: OnAdResultListener) {
        val repo = partnersMap[adPartner]

        repo?.let { adRepository ->
            if (optInPartners.contains(adPartner))
                when (adPartner) {
                    LUCKY_CART -> {
                        val adapter = LuckyCartAdapter(adRepository as LuckyCartRepository)
                        adapter.loadBanner(params, onAdResultListener)
                        adapters[adPartner]?.add(adapter)
                                ?: adapters.put(adPartner, ArrayList<AdsAdapter>().apply { add(adapter) })
                    }
                }
        }

    }

    fun dismissPartnerResults(adPartner: AdPartner) {
        adapters[adPartner]?.let {
            for (adapter in it) {
                adapter.clear()
            }
            it.clear()
        }
        adapters.remove(adPartner)
    }

    fun clearPartnerResults(adPartner: AdPartner) {
        dismissPartnerResults(adPartner)
        for ((partner, repo) in partnersMap) {
            if (partner == adPartner)
                repo.clear()
        }
    }

    fun dismissAll() {
        for ((partner, adapters) in adapters) {
            for (adapter in adapters) {
                adapter.clear()
            }
            adapters.clear()
        }
        adapters.clear()
    }

    fun clearAll() {

    }


}