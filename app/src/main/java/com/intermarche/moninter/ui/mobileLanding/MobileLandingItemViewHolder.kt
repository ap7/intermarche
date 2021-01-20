package com.intermarche.moninter.ui.mobileLanding

import android.graphics.Color
import androidx.databinding.ObservableInt
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.ui.mobileLanding.MobileLandingViewModel.Companion.FAQCDNUrl
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.toColor

class MobileLandingItemViewHolder(val item: MobileLandingItem,
                                  private val onTileClicked: ((MobileLandingItem) -> Unit)? = null,
                                  override val layout: Int = R.layout.mobile_landing_header_tile,
                                  override val variable: Int = BR.model) : AutobindedViewModel {

    val imageUrl = FAQCDNUrl + item.value

    val textColor: ObservableInt = ObservableInt(item.colorText?.toColor(Color.BLACK) ?: Color.BLACK)

    fun onCTAClicked() {
        onTileClicked?.invoke(item)
    }

}
