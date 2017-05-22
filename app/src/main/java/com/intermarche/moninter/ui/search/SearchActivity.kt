package com.intermarche.moninter.ui.search

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.support.design.widget.Snackbar
import android.support.v7.widget.Toolbar
import android.view.Menu
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.network.AndroidNetworkInfoService
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.plusAssign
import io.reactivex.disposables.CompositeDisposable
import kotlin.LazyThreadSafetyMode.NONE


class SearchActivity : BaseActivity(R.layout.search_activity) {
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

    private val viewModel by lazy(NONE) { SearchViewModel(AndroidNetworkInfoService(this)) }
    private val disposables = CompositeDisposable()


    fun displayNoNetworkSnackbar() {
        Snackbar.make(findViewById(R.id.search_rootview), R.string.search_snackbar_no_network, Snackbar.LENGTH_INDEFINITE).apply {
            setAction(R.string.searc_snackbar_cta) { dismiss() }
            setActionTextColor(getColorCompat(R.color.white))
        }.show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val searchToolbar by bindView<Toolbar>(R.id.search_toolbar)
        setSupportActionBar(searchToolbar)
        supportActionBar?.apply {
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.observeNetworkInfo()
                .filter { !it.isConnected }
                .subscribe { displayNoNetworkSnackbar() }
    }

    override fun onPause() {
        super.onPause()
        disposables.dispose()
        if (intent.getBooleanExtra(EXTRA_DISABLE_ANIMATION, false)) {
            overridePendingTransition(0, 0)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.search_menu, menu)
        return true
    }
}

