package com.intermarche.moninter.ui.home.v2

import android.content.Context
import android.os.Bundle
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.home.view.HomeActivity
import com.intermarche.moninter.ui.home.view.HomeActivity.Companion
import com.intermarche.moninter.ui.home.view.HomeStoreLayout
import com.intermarche.moninter.ui.search.view.SearchActivity
import com.intermarche.moninter.ui.shared.views.ToolbarShoppingCartSummary
import com.intermarche.moninter.ui.store.StoreDetailActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import com.intermarche.moninter.ui.store.StoreLocatorViewModel.StoreType.DRIVE
import com.intermarche.moninter.ui.store.delivery.TimeSlotsActivity
import com.intermarche.moninter.ui.store.handleStoreStatus
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject


class AcceuilActivity : NavigableActivity(R.layout.acceuil_activity, Type.STORE, true) {


    companion object {
        private const val REQUEST_CODE_LOCATOR = 3
        fun createIntent(source: Context) = source.intentFor<AcceuilActivity>()
    }

    @Inject lateinit var viewModel: AcceuilViewModel
    @Inject
    override lateinit var tagManager: TagManager

    private val shoppingCartView by bindView<ToolbarShoppingCartSummary>(R.id.toolbar_shopping_cart_summary)
    private val homeStoreLayout by bindView<HomeStoreLayout>(R.id.home_store_layout)

    private val disposables = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        setSupportActionBar(findViewById(R.id.home_toolbar))
        supportActionBar?.setDisplayShowTitleEnabled(false)
       // goTo(HomeActivity.createIntent(this))

    }

    override fun onResume() {
        super.onResume()

        disposables += viewModel.requestAccountSync()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({},
                           { Timber.e(it, "Account sync failed") })


        disposables += viewModel.observeShoppingCart()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               shoppingCartInfos -> shoppingCartView.update(shoppingCartInfos) },
                           { error -> Timber.w(error) })

        disposables += viewModel.observeStore()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe { storeStatus ->
                    when (storeStatus) {
                        is StorePresent -> {
                            homeStoreLayout.bindStore(storeStatus.store,
                                                      onChangeStoreClickListener = { goTo(StoreLocatorActivity.createIntent(this), REQUEST_CODE_LOCATOR) },
                                                      onStoreDetailsClickListener = { goTo(StoreDetailActivity.createIntent(this, storeStatus.store, DRIVE)) },
                                                      onTimeSlotsClickListener = { goTo(TimeSlotsActivity.createIntent(this)) })
                            if (storeStatus.store.eCommerceIsAvailable()) {
                                manageNextTimeSlot()
                            } else {
                                homeStoreLayout.hideNextTimeSlot()
                            }
                        }
                        else -> handleStoreStatus(storeStatus)
                    }
                }
    }

    private fun manageNextTimeSlot() {
        disposables += viewModel.observeStoreNextTimeSlot()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                        { (nextTimeSlot) ->
                            if (nextTimeSlot != null) {
                                homeStoreLayout.updateNextTimeSlot(nextTimeSlot)
                            } else {
                                homeStoreLayout.displayTimeSlotErrorValues()
                            }
                        },
                        {
                            Timber.e(it)
                            homeStoreLayout.displayTimeSlotErrorValues()
                        }
                )
    }

    override fun onPause() {
        super.onPause()
        disposables.clear()
    }


}