package com.intermarche.moninter.ui.mobileLanding

import com.intermarche.moninter.BR
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQViewModel
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class MobileLandingBannerViewHolder(val image: MobileLandingItem?,
                                    override val layout: Int = R.layout.mobile_landing_banner_tile,
                                    override val variable: Int = BR.model) : AutobindedViewModel {

    val imageBanner = BuildConfig.CDN_URL + image?.value

}
