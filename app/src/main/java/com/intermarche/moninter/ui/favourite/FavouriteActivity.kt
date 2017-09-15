package com.intermarche.moninter.ui.favourite

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.intentFor

class FavouriteActivity : NavigableActivity(R.layout.favourite_activity, 2) {

    companion object {
        fun start(source: Activity) {
            source.startActivity(source.intentFor<FavouriteActivity>())
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.favourite_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(true)
    }
}