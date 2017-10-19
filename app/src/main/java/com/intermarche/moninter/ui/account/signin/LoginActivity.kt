package com.intermarche.moninter.ui.account.signin

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.intentFor


class LoginActivity : NavigableActivity(R.layout.login_activity, 0) {

    companion object {
        const val EXTRA_TOOLBAR_TITLE_RESOURCE = "EXTRA_TOOLBAR_TITLE_RESOURCE"
        const val EXTRA_BOTTOM_BAR_TAB_INDEX = "EXTRA_BOTTOM_BAR_TAB_INDEX"

        fun start(source: Activity, titleId: Int, bottomBarIndex: Int?, requestCode: Int) {
            val intent = source.intentFor<LoginActivity>().apply {
                putExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, titleId)
                putExtra(EXTRA_BOTTOM_BAR_TAB_INDEX, bottomBarIndex)
            }
            source.startActivityForResult(intent, requestCode)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setSupportActionBar(findViewById(R.id.toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(true)
        supportActionBar?.apply {
            setTitle(intent.getIntExtra(EXTRA_TOOLBAR_TITLE_RESOURCE, R.string.signin_default_title))
        }
        intent.extras.get(EXTRA_BOTTOM_BAR_TAB_INDEX)?.let {
            navItemPosition = it as Int
        }
    }
}