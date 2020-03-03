package com.intermarche.moninter.data.advertisement

import android.content.Context
import android.view.View
import android.view.ViewGroup.LayoutParams
import android.widget.ImageView
import android.widget.ImageView.ScaleType.CENTER_INSIDE
import com.bumptech.glide.Glide
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartGameResponse
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import timber.log.Timber

class LuckyCartBanner : Banner {
    private var luckyCartRepository: LuckyCartRepository? = null
    private var pdvId: String? = null
    private var luckyCartAd: LuckyCartAd? = null

    private var luckyCartGame: LuckyCartGameResponse? = null

    constructor(luckyCartRepository: LuckyCartRepository, pdvId: String, ad: LuckyCartAd) {
        this.luckyCartRepository = luckyCartRepository
        this.pdvId = pdvId
        this.luckyCartAd = ad
    }

    constructor(luckyCartGameResponse: LuckyCartGameResponse) {
        this.luckyCartGame = luckyCartGameResponse
    }

    private var onAdClickListener: OnAdClickListener? = null

    override fun setOnAdClickListener(onAdClickListener: OnAdClickListener?) {
        this.onAdClickListener = onAdClickListener
    }

    override fun getView(context: Context): View {
        val banner = ImageView(context)
        banner.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        banner.adjustViewBounds = true
        banner.setOnClickListener {
            trackClick()
            notifyClick()
        }

        luckyCartAd?.let {
            Glide.with(context).load(it.image_url).into(banner)
        } ?: luckyCartGame?.let {
            Glide.with(context).load(it.imageUrl).into(banner)
        }

        return banner
    }

    private fun notifyClick() {
        onAdClickListener?.let { callback ->

            luckyCartAd?.let { ad ->
                ad.action?.let { banner ->
                    banner.type?.let { type ->
                        banner.ref?.let { ref ->
                            callback.onAdClicked(AdClickAction(type, ref, ad.image_url))
                        }
                    }
                }
            }

            luckyCartGame?.let { game ->
                game.gameUrl?.let {
                    callback.onAdClicked(AdClickAction(AdClickAction.TYPE_GAME, game.ticket, game.gameUrl))
                }
            }
        }

    }

    private fun trackClick() {
        luckyCartAd?.let { ad ->
            ad.campaign?.let { campaign ->
                ad.space?.let { space ->
                    pdvId?.let { pdv ->
                        luckyCartRepository?.trackClick(campaign, space, pdv)?.subscribe({
                                                                                             Timber.d("**", it)
                                                                                         }, {
                                                                                             Timber.e(it)
                                                                                         })
                    }
                }
            }
        }
    }
}