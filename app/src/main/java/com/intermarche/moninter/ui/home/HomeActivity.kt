package com.intermarche.moninter.ui.home

import android.content.Context
import android.os.Bundle
import android.support.v7.widget.Toolbar
import android.text.TextUtils
import android.widget.TextView
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.ConcurrentShoppingCart
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.rx.plusAssign
import com.intermarche.moninter.ui.search.SearchActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import java.util.Locale
import kotlin.LazyThreadSafetyMode.NONE

class HomeActivity : BaseActivity(R.layout.home_activity) {

    companion object {
        fun start(source: Context, pos: Int) {
            val intent = source.intentFor<HomeActivity>().apply { putExtra(EXTRA_POS, pos) }
            source.startActivity(intent)
        }
    }

    private val shoppingCartView by bindView<TextView>(R.id.home_toolbar_shopping_cart)
    private val storeSelectedView by bindView<TextView>(R.id.home_store_selected)
    private val storeSelectorButton by bindView<TextView>(R.id.home_store_selector_button)
    private val viewModel by lazy(NONE) { HomeViewModel(ConcurrentShoppingCart, Locale.getDefault(), UserPreferences(AndroidSharedPreferencesStorage(this))) }
    private val disposables = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar((findViewById(R.id.home_toolbar) as Toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    override fun onResume() {
        super.onResume()
        findViewById(R.id.home_toolbar_searchview).setOnClickListener {
            SearchActivity.start(this, pos, disableAnimation = true)
        }
        storeSelectorButton.setOnClickListener {
            StoreLocatorActivity.start(this@HomeActivity)
        }
        disposables += viewModel.observeShoppingCart().subscribe { (price, count) ->
            shoppingCartView.text = "$price ($count)"
        }

        storeSelectedView.setOnClickListener { StoreLocatorActivity.start(this@HomeActivity) }

        disposables += viewModel.observeStoreSaved().subscribe {
            storeId ->
            storeSelectedView.text = storeId
            if (!TextUtils.isEmpty(storeId)) {
                storeSelectorButton.text = getString(R.string.home_change_store)
            } else {
                storeSelectorButton.text = getString(R.string.home_pick_store)
            }
        }
        viewModel.selectorClick(false)

    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
    }
}