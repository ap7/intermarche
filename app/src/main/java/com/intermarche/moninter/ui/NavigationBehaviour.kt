package com.intermarche.moninter.ui

import android.app.Activity

object NavigationBehaviour {
    fun onBackPressed(source: Activity) {
        source.finishAffinity()
    }
}
