package com.intermarche.moninter.ui.home

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import com.google.gson.Gson
import com.intermarche.moninter.R
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.ConcurrentShoppingCart
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.search.SearchActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import java.util.Locale
import kotlin.LazyThreadSafetyMode.NONE

class HomeActivity : NavigableActivity(R.layout.home_activity, 0) {

    companion object {
        fun start(source: Activity) {
            val intent = source.intentFor<HomeActivity>().apply {
                addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION)
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            }
            source.startActivity(intent)
        }
    }

    private val shoppingCartView by bindView<TextView>(R.id.home_toolbar_shopping_cart)
    private val storeSelectedView by bindView<TextView>(R.id.home_store_selected)
    private val storeSelectorButton by bindView<TextView>(R.id.home_store_selector_button)
    private val viewModel by lazy(NONE) { HomeViewModel(ConcurrentShoppingCart, Locale.getDefault(), UserPreferences(AndroidSharedPreferencesStorage(this), Gson())) }
    private val disposables = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar(findViewById(R.id.home_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    override fun onResume() {
        super.onResume()
        findViewById<ImageView>(R.id.home_toolbar_searchview).setOnClickListener {
            SearchActivity.start(this)
        }
        storeSelectorButton.setOnClickListener { StoreLocatorActivity.startForResult(this@HomeActivity, 1) }
        disposables += viewModel.observeShoppingCart().subscribe { (price, count) ->
            shoppingCartView.text = "$price ($count)"
        }

        storeSelectedView.setOnClickListener {
            StoreLocatorActivity.startForResult(this@HomeActivity, 1)
        }

        disposables += viewModel
                .observeStoreSaved()
                .map { it to getString(R.string.home_change_store) }
                .defaultIfEmpty(getString(R.string.home_store_selected_not_found) to getString(R.string.home_pick_store))
                .subscribe { (storeLabel, buttonLabel) ->
                    storeSelectedView.text = storeLabel
                    storeSelectorButton.text = buttonLabel
                }

    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
    }
}