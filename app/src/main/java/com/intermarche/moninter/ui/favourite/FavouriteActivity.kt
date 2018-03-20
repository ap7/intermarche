package com.intermarche.moninter.ui.favourite

import android.app.Activity
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class FavouriteActivity : NavigableActivity(R.layout.favourite_activity, Type.FAVOURITES, true) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<FavouriteActivity>()
    }

    @Inject override lateinit var tagManager: TagManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        setSupportActionBar(findViewById(R.id.favourite_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(true)
    }
}