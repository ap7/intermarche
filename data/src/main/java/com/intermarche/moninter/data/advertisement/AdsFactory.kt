package com.intermarche.moninter.data.advertisement

import android.os.Bundle
import com.intermarche.moninter.data.advertisement.AdPartner.LUCKY_CART
import com.intermarche.moninter.data.advertisement.AdPartner.LUCKY_CART_GAME
import com.intermarche.moninter.domain.advertisement.AdsRepository
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import io.reactivex.Single
import java.lang.Exception

/**
 * A Factory that returns the specific adapter functions (if the adapter is available) for the selected partner
 * An adapter is initialized by it's repository, so first thing to do is to call addPartner with its repository instance as argument.
 * If a user opt in or opt out, you should pass that information to the factory by calling the optInPartner
 *
 * Steps to take after validation:
 * - load a banner with the desired params
 * - once a banner is loaded you will receive a banner object
 * - to display the ad view, simply call banner.getView, this will create a new instance of the banner view each time it's called
 */
class AdsFactory {

    companion object {
        // keys used to get a classic lucky cart banner
        val KEY_PDV_ID = "key-pdv-id"
        val KEY_PAGE = "key-page"
        // keys used to get a lucky cart - game banner
        val LUCKY_GAME_ORDER_ID = "lucky-cart-game-order-id"
    }

    private val partnersMap = mutableMapOf<AdPartner, AdsAdapter>()

    private val optInPartners = mutableSetOf<AdPartner>()

    /**
     * add a partner by creating it's repository instance
     * this is by default blocked if the user did not opt in for this partner.
     */
    fun addPartner(adPartner: AdPartner, adsRepository: AdsRepository) {

        when (adPartner) {
            LUCKY_CART, LUCKY_CART_GAME -> if (adsRepository is LuckyCartRepository) {

                partnersMap[adPartner] = LuckyCartAdapter(adsRepository)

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
    fun loadBanner(adPartner: AdPartner, params: Bundle): Single<Banner> {

        if (optInPartners.contains(adPartner)){
            return partnersMap[adPartner]?.loadBanner(params)
                    ?: Single.error(Exception("$adPartner is not enabled."))
        } else {
            return Single.error(Exception("$adPartner is not enabled."))
        }

    }

    /**
     * clears temporarily-saved data on selected partner's adapter
     */
    fun clear(adPartner: AdPartner){
        partnersMap[adPartner]?.clear()
    }


}
