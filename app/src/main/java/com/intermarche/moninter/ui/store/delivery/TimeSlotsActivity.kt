package com.intermarche.moninter.ui.store.delivery

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject


class TimeSlotsActivity : BaseActivity(R.layout.time_slots_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<TimeSlotsActivity>()
    }

    @Inject lateinit var viewModel: TimeSlotsViewModel

    private val disposable = CompositeDisposable()

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        disposable += viewModel.observeTimeSlots()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ checkoutMethods ->
                               TimeSlotsViewManager(rootView,
                                                    supportFragmentManager,
                                                    checkoutMethods)
                           },
                           { t ->
                               Timber.e(t)
                           })

    }

    override fun onDestroy() {
        disposable.dispose()
        super.onDestroy()
    }

    override fun onSupportNavigateUp(): Boolean {
        return finish().let { true }
    }
}
