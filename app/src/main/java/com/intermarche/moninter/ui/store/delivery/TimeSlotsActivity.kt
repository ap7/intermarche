package com.intermarche.moninter.ui.store.delivery

import android.content.Context
import android.os.Bundle
import android.os.Parcelable
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_DRIVE_STEP
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_LIVRAISON_DOMICILE_STEP
import com.intermarche.moninter.analytics.TagManager.PDMData.SCREEN_EVENT_LIVRAISON_STEP
import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.PagerViewBaseActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.parcel.Parcelize
import timber.log.Timber
import javax.inject.Inject


class TimeSlotsActivity : PagerViewBaseActivity(R.layout.time_slots_activity) {
    override var id: Int? = R.id.time_slots_viewpager
    override var screenNamesList: List<String>? = listOf(SCREEN_EVENT_DRIVE_STEP, SCREEN_EVENT_LIVRAISON_STEP,SCREEN_EVENT_LIVRAISON_DOMICILE_STEP)

    companion object {
        private const val EXTRA_ACCESS_MODE_PARAM = "EXTRA_ACCESS_MODE_PARAM"

        fun createIntent(source: Context,
                         params: Params? = null) = source.intentFor<TimeSlotsActivity>().apply {
            params?.let { putExtra(EXTRA_ACCESS_MODE_PARAM, it) }
        }
    }

    @Inject lateinit var viewModel: TimeSlotsViewModel

    private val disposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val defaultTimeSlotsParams: Params? = intent.getParcelableExtra(EXTRA_ACCESS_MODE_PARAM)

        disposable += viewModel.observeTimeSlots(defaultTimeSlotsParams?.storeId)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ checkoutMethods ->
                               TimeSlotsViewManager(rootView,
                                                    supportFragmentManager,
                                                    checkoutMethods,
                                                    defaultTimeSlotsParams?.accessMode)
                           },
                           { t ->
                               Timber.e(t)
                           })

    }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }

    override fun onSupportNavigateUp(): Boolean {
        return finish().let { true }
    }

    @Parcelize
    data class Params(val storeId: String, val accessMode: Store.AccessMode) : Parcelable
}
