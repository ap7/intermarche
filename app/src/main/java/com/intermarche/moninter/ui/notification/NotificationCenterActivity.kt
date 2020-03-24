package com.intermarche.moninter.ui.notification

import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class NotificationCenterActivity : BaseActivity(R.layout.activity_notification_center) {

    @Inject
    lateinit var viewModelFactory: NotificationCenterViewModelFactory
    lateinit var viewModel: NotificationCenterViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)


        viewModel = getViewModel {
            viewModelFactory.supply()
        }

    }

    override fun onSupportNavigateUp() = onBackPressed().let { true }
}
