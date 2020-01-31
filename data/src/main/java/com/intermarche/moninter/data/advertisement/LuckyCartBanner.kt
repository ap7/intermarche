package com.intermarche.moninter.data.advertisement

import android.content.Context
import android.view.View
import android.view.ViewGroup.LayoutParams
import android.widget.ImageView
import android.widget.ImageView.ScaleType.CENTER_INSIDE
import com.bumptech.glide.Glide
import com.intermarche.moninter.domain.advertisement.LuckyCartAd
import com.intermarche.moninter.domain.advertisement.LuckyCartRepository
import timber.log.Timber

class LuckyCartBanner(val luckyCartRepository: LuckyCartRepository, val pdvId: String, val ad: LuckyCartAd) : Banner {

    private var onAdClickListener: OnAdClickListener? = null

    override fun setOnAdClickListener(onAdClickListener: OnAdClickListener?) {
        this.onAdClickListener = onAdClickListener
    }

    override fun getView(context: Context): View {
        val banner = ImageView(context)
        banner.layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        Glide.with(context).load(ad.image_url).into(banner)
        banner.scaleType = CENTER_INSIDE
        banner.setOnClickListener {
            trackClick()
            notifyClick()
        }
        return banner
    }

    private fun notifyClick() {
        onAdClickListener?.let { callback ->
            ad.action?.let { banner ->
                banner.type?.let { type ->
                    banner.ref?.let { ref ->
                        callback.onAdClicked(AdClickAction(type, ref, ad.image_url))
                    }
                }
            }
        }

    }

    private fun trackClick() {
        ad.campaign?.let { campaign ->
            ad.space?.let { space ->
                luckyCartRepository.trackClick(campaign, space, pdvId).subscribe({
                                                                                     Timber.d("**", it)
                                                                                 }, {
                                                                                     Timber.e(it)
                                                                                 })
            }
        }
    }
}