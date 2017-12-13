package com.intermarche.moninter.ui.home

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.support.constraint.ConstraintLayout
import android.util.AttributeSet
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.computeOpenTillMessage
import com.intermarche.moninter.core.decorateStoreName
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.safeSubscribe
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.now
import com.intermarche.moninter.utils.toEpochMilli
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject

class HomeActivity : NavigableActivity(R.layout.home_activity, Type.STORE, true) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<HomeActivity>()
    }

    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val homeStoreLoayout by bindView<HomeStoreLayout>(R.id.home_store_layout)

    private val disposables = CompositeDisposable()
    @Inject lateinit var viewModel: HomeViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        setSupportActionBar(findViewById(R.id.home_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
    }

    override fun onResume() {
        super.onResume()
        findViewById<ImageView>(R.id.home_toolbar_searchview).setOnClickListener {
            goTo(SearchActivity.createIntent(this))
        }

        disposables += viewModel.observeShoppingCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .safeSubscribe { (price, count) -> shoppingCartView.update(price, count) }

        disposables += viewModel.observeStoreSaved()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(homeStoreLoayout::bindStore)
    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
    }
}

class HomeStoreLayout(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs) {

    private val storeNameView by bindView<TextView>(R.id.home_store_name)
    private val storeSchedulesView by bindView<TextView>(R.id.home_store_schedules)

    fun bindStore(store: Store) {
        storeNameView.text = store.decorateStoreName(context)
        storeSchedulesView.text = store.computeOpenTillMessage(context, now().toEpochMilli())
    }
}