package com.intermarche.moninter.ui.home.view

import androidx.databinding.ObservableField
import com.intermarche.moninter.BR
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.home.TGTGLink
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import java.util.Observable

class HomeTgTgViewModel(override val layout: Int = R.layout.tgtg_layout, override val variable: Int = BR.model, val redirection: (String) -> Unit) : AutobindedViewModel {
    val tgtgLink: ObservableField<TGTGLink?> = ObservableField()
    fun onMoreInfoClicked() {
        redirection(BuildConfig.INTERMARCHE_TGTG_LINK)

    }

    fun onMainClick() {
        tgtgLink.get()?.let {
            redirection(BuildConfig.TOO_GOOD_TO_GO_BASE_URL + it.tgtgLink)
        }
    }
}