package com.intermarche.moninter.ui.tos

import android.os.Bundle
import android.transition.Slide
import android.view.Gravity
import android.view.Window
import androidx.fragment.app.commit
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.injector


class TosActivity : BaseActivity(R.layout.tos_activity) {
    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)

        supportFragmentManager.commit {
            add(R.id.tos_container, TosFragment())
        }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

}