package com.intermarche.moninter.ui.timeslots

import android.content.Context
import android.os.Bundle
import android.support.v7.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.rootView
import timber.log.Timber
import javax.inject.Inject


class TimeSlotsActivity : BaseActivity(R.layout.store_time_slots_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<TimeSlotsActivity>()
    }

    @Inject lateinit var viewModel: TimeSlotsViewModel

    private lateinit var layoutManager: TimeSlotsViewManager
    private var dialog: AlertDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        injector.appComponent().inject(this)
        super.onCreate(savedInstanceState)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        viewModel.observeTimeSlots()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               layoutManager = TimeSlotsViewManager(rootView,
                                                                    supportFragmentManager,
                                                                    viewModel.sortedAccessModeList,
                                                                    viewModel.isSingleMode)
                           },
                           { t ->
                               Timber.e(t)
                           })

    }

    override fun onSupportNavigateUp(): Boolean {
        return finish().let { true }
    }

    override fun onPause() {
        dialog?.dismiss()
        super.onPause()
    }
}
