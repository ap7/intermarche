package com.intermarche.moninter.ui.home

import android.content.Context
import android.os.Bundle
import android.support.v7.widget.Toolbar
import android.widget.TextView
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.data.ConcurrentShoppingCart
import com.intermarche.moninter.ui.search.SearchActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.plusAssign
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
    private val viewModel by lazy(NONE) { HomeViewModel(ConcurrentShoppingCart, Locale.getDefault()) }
    private val disposables = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar((findViewById(R.id.home_toolbar) as Toolbar))
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(false)
        }
    }

    override fun onResume() {
        super.onResume()
        findViewById(R.id.home_toolbar_searchview).setOnClickListener {
            SearchActivity.start(this, pos, disableAnimation = true)
        }
        disposables += viewModel.observeShoppingCart().subscribe { (price, _) ->
            shoppingCartView.text = price
            supportInvalidateOptionsMenu()
        }
    }

    override fun onPause() {
        super.onPause()
        disposables.dispose()
    }
}