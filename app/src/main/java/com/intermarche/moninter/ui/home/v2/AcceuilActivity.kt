package com.intermarche.moninter.ui.home.v2

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class AcceuilActivity : NavigableActivity(R.layout.acceuil_activity, Type.STORE, true) {


    companion object {
        private const val REQUEST_CODE_LOCATOR = 3
        fun createIntent(source: Context) = source.intentFor<AcceuilActivity>()
    }

    @Inject
    override lateinit var tagManager: TagManager

    //private val swipeRefresh by bindView<SwipeRefreshLayout>(R.id.swipe_refresh_home)

    @Inject lateinit var viewModel: AcceuilViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        setSupportActionBar(findViewById(R.id.home_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
       // swipeRefresh.setOnRefreshListener(::onRefreshAll)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        when (requestCode) {
            REQUEST_CODE_LOCATOR -> if (resultCode == Activity.RESULT_OK) tagManager.sendUserChoseAStore()
        }
    }

    override fun onStart() {
        super.onStart()
        tagManager.sendShowHome()
    }

    override fun onResume() {
        super.onResume()

    }


//    private fun onRefreshAll() {
//        swipeRefresh.isRefreshing = false
//    }


}