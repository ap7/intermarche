package com.intermarche.moninter.ui.home.v2

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class AcceuilActivity  : NavigableActivity(R.layout.acceuil_activity, Type.STORE, true)
{


    companion object {
        fun createIntent(source: Context) = source.intentFor<AcceuilActivity>()
    }

    @Inject lateinit var viewModel: AcceuilViewModel
    @Inject
    override lateinit var tagManager: TagManager


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        setSupportActionBar(findViewById(R.id.home_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
        //goTo(HomeActivity.createIntent(this))
    }

}