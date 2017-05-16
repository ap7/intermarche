package com.intermarche.moninter.search

import android.app.Activity
import android.content.Intent
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.intentFor


class SearchActivity : BaseActivity() {
    companion object {
        private const val EXTRA_DISABLE_ANIMATION = "EXTRA_DISABLE_ANIMATION"

        fun start(source: Activity, disableAnimation: Boolean = false) {
            val intent = source.intentFor<SearchActivity>().apply {
                putExtra(EXTRA_DISABLE_ANIMATION, disableAnimation)
                if (disableAnimation) addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
            }
            source.startActivity(intent)
            if (disableAnimation) {
                source.overridePendingTransition(0, 0)
            }
        }
    }
    
    override fun onBackPressed() {
        super.onBackPressed()
        if (intent.getBooleanExtra(EXTRA_DISABLE_ANIMATION, false)) {
            overridePendingTransition(0, 0)
        }
    }
}