package com.intermarche.moninter.data.advertisement

import android.app.Application
import android.os.Bundle
import android.view.View
import android.view.ViewGroup.LayoutParams
import android.widget.ImageView
import android.widget.ImageView.ScaleType.CENTER_INSIDE
import com.bumptech.glide.Glide
import com.intermarche.moninter.domain.advertisement.AdsEmplacements
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import io.reactivex.Notification
import io.reactivex.Observable
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import io.reactivex.subjects.PublishSubject
import timber.log.Timber
import java.lang.Exception

class LuckyCartAdapter(val context: Application, val luckyCartRepository: LuckyCartRepository) : AdsAdapter(context) {

    var pdvId: String? = null
    var optIn: Boolean = false

    var page: String? = null
    var reloadCampaign: Boolean = false

    var isLoadingCampaign = false

    var bannerTypePending: String? = null

    var adsEmplacements: AdsEmplacements? = null

    val bannerObservable = PublishSubject.create<Notification<View>>()

    val bannerClickObservable = PublishSubject.create<AdClickAction>()


    private fun loadCampaign() {
        pdvId?.let {
            addSubscription(
                    luckyCartRepository.getEmplacements(it, optIn)
                            .subscribeOn(Schedulers.io())
                            .doOnSubscribe {
                                isLoadingCampaign = true
                            }
                            .doOnDispose {
                                bannerTypePending = null
                                isLoadingCampaign = false
                            }
                            .subscribe({
                                           adsEmplacements = it

                                           isLoadingCampaign = false
                                           bannerTypePending?.let {
                                               bannerTypePending = null
                                               loadBanner()
                                           }
                                       }, {
                                           isLoadingCampaign = false
                                           bannerTypePending = null
                                           Timber.e(it)
                                       })

            )
        }
    }

    override fun getBannerObservable(): Observable<Notification<View>> {
        return bannerObservable
    }

    override fun loadBanner(params: Bundle?) {

        retrieveParams(params)

        loadBanner()
    }

    private fun loadBanner() {
        bannerTypePending?.run {
            return
        }

        if (isLoadingCampaign) {
            bannerTypePending = page
            reloadCampaign = false
            return
        }

        if (reloadCampaign) {
            bannerTypePending = page
            reloadCampaign = false
            loadCampaign()
            return
        }

        when (page) {
            AdsEmplacements.PAGE_HOME -> page?.let {
                loadHomePageBanner(it)
            }
            else -> bannerObservable.onNext(Notification.createOnError(Exception("$page is not supported as a page")))
        }
    }

    private fun retrieveParams(params: Bundle?) {
        params?.let {

            val _pdvId = params.getString(AdsFactory.KEY_PDV_ID, pdvId)
            val _optIn = params.getBoolean(AdsFactory.KEY_OPT_IN, optIn)

            val _page = params.getString(AdsFactory.KEY_PAGE, page)
            reloadCampaign = params.getBoolean(AdsFactory.KEY_RELOAD_CAMPAIGN, reloadCampaign)

            if (_pdvId != pdvId || _optIn != optIn || _page != page) {
                clear()
                pdvId = _pdvId
                optIn = _optIn
                page = _page
            }
        }
    }

    private fun loadHomePageBanner(type: String) {
        adsEmplacements?.homepage?.run {
            if (isNotEmpty()) {
                luckyCartRepository
                        .getAd(type, get(0))
                        .subscribeOn(Schedulers.io())
                        .observeOn(AndroidSchedulers.mainThread())
                        .subscribe({ ad ->
                                       val banner = setupAdView(ad)

                                       bannerObservable.onNext(Notification.createOnNext(banner))

                                   }, {
                                       bannerObservable.onNext(Notification.createOnError(Exception("error retrieving banner: $it")))
                                   })
            } else {
                bannerObservable.onNext(Notification.createOnError(Exception("$type is empty")))
            }
        }
                ?: bannerObservable.onNext(Notification.createOnError(Exception("homepage is not available.")))
    }

    private fun setupAdView(ad: LuckyCartAd): ImageView {
        val banner = ImageView(context)
        banner.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        Glide.with(context).load(ad.image_url).into(banner)
        banner.scaleType = CENTER_INSIDE

        banner.setOnClickListener {
            trackClick(pdvId, ad)
            notifyClickAction(ad)

        }
        return banner
    }

    private fun notifyClickAction(ad: LuckyCartAd) {
        ad.action?.let { banner ->
            banner.type?.let { type ->
                banner.ref?.let { ref ->
                    bannerClickObservable.onNext(AdClickAction(type, ref, ad.image_url))
                }
            }
        }
    }

    private fun trackClick(pdv: String?, ad: LuckyCartAd) {
        pdv?.let { store ->
            ad.campaign?.let { campaign ->
                ad.space?.let { space ->
                    luckyCartRepository.trackClick(campaign, space, store).subscribe({
                                                                                         Timber.d("**", it)
                                                                                     }, {
                                                                                         Timber.e(it)
                                                                                     })
                }
            }
        }
    }


    override fun getClickObservable(): Observable<AdClickAction> {
        return bannerClickObservable
    }

    override fun clear() {
        super.clear()
    }
}