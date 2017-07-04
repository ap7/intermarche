package com.intermarche.moninter.ui.home

import android.content.Context
import android.os.Bundle
import android.support.v7.widget.Toolbar
import android.widget.TextView
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.ConcurrentShoppingCart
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
    private val viewModel by lazy(NONE) { HomeViewModel(ConcurrentShoppingCart, Locale.getDefault(), AndroidSharedPreferencesStorage(this)) }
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
        disposables += viewModel.observeShoppingCart().subscribe { (price, count) ->
            shoppingCartView.text = "$price ($count)"
        }

        storeSelectedView.setOnClickListener { StoreLocatorActivity.start(this@HomeActivity) }

        disposables += viewModel.observeStoreSaved().subscribe {
            text ->
            storeSelectedView.text = text
        }
        //TODO : To delete after tests
        initTestButton()

    }

    private fun initTestButton() {
        val fileNameKey = getString(R.string.store_preference_file_key)
        val storeSelectedKey = getString(R.string.store_preference_selected_store)
        val sharedPref = getSharedPreferences(fileNameKey, Context.MODE_PRIVATE)
        findViewById(R.id.home_store_temp_selector).setOnClickListener {
            val selected = !sharedPref.contains(storeSelectedKey)
            if (selected) {
                sharedPref.edit().putString(storeSelectedKey, "Intermarché 15eme").apply()
                (findViewById(R.id.home_store_temp_selector) as TextView).setText("Dé-sélectionner le magasin")
            } else {
                sharedPref.edit().clear().apply()
                (findViewById(R.id.home_store_temp_selector) as TextView).setText("Sélectionner le magasin")
            }
            viewModel.selectorClick(selected)
        }
    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
    }
}