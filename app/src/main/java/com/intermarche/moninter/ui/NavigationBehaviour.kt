package com.intermarche.moninter.ui

import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.utils.goTo

object NavigationBehaviour {
    fun onBackPressed(source: NavigableActivity) {
        if (source.isRootActivity) {
            source.finishAffinity()
        } else {
            source.goTo(HomeActivity.createIntent(source))
            source.finish()
        }
    }
}
