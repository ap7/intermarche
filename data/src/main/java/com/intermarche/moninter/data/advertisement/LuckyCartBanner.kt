package com.intermarche.moninter.data.advertisement

import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams
import android.widget.ImageView
import android.widget.ImageView.ScaleType.CENTER_INSIDE
import android.widget.ImageView.ScaleType.FIT_XY
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartGameResponse
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import timber.log.Timber

class LuckyCartBanner : Banner {
    private var luckyCartRepository: LuckyCartRepository? = null
    private var pdvId: String? = null
    private var luckyCartAd: LuckyCartAd? = null

    companion object {
        const val LUCK_BANNER_RATIO_LIST = 0.38
    }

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

    override fun getView(parent: ViewGroup, inList: Boolean): View {
        val banner = ImageView(parent.context)
        banner.layoutParams = if (inList) {
            val width = parent.width
            val height = (width * LUCK_BANNER_RATIO_LIST).toInt()
            LayoutParams(LayoutParams.MATCH_PARENT, height)

        } else {
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

        }
        banner.scaleType = FIT_XY
        banner.setOnClickListener {
            trackClick()
            notifyClick()
        }
        val imageUrl: String? = luckyCartAd?.image_url ?: luckyCartGame?.imageUrl
        imageUrl?.let {
            Glide.with(parent.context).load(it).into(banner)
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