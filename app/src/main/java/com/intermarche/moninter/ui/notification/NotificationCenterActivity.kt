package com.intermarche.moninter.ui.notification

import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.lifecycle.Observer
import com.batch.android.Batch
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.databinding.ActivityNotificationCenterBinding
import com.intermarche.moninter.system.UriToIntentMapperFactory
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.rootView
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import javax.inject.Inject

class NotificationCenterActivity : BaseActivity(R.layout.activity_notification_center) {
    @Inject lateinit var uriToIntentMapperFactory: UriToIntentMapperFactory
    @Inject lateinit var viewModelFactory: NotificationCenterViewModelFactory
    lateinit var viewModel: NotificationCenterViewModel
    val disposable = CompositeDisposable()

    private val bindings by bind<ActivityNotificationCenterBinding>(R.id.notificationCenterActivity)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
         viewModel = getViewModel {
            viewModelFactory.supply()
        }
        bindings.model = viewModel
        disposable += viewModel.redirectObservable.subscribe {
            redirect(it)
        }
        viewModel.showAppNotificationDialogListener.observe(this, Observer<Boolean> {
            if (it) {
                buildAppSettingsNotification()
            }
        })
        viewModel.onUserEnableNotificationListener.observe(this, Observer {
            if (it){
                displaySnackbar(messageResId = R.string.notification_enabled_success_message)
             }
        })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        onlinePreferences.getAuthProfile()?.let {
            menuInflater.inflate(R.menu.notification_center_menu, menu)
        }
        return super.onCreateOptionsMenu(menu)
    }

    override fun onPrepareOptionsMenu(menu: Menu?): Boolean {
        menu?.findItem(R.id.mark_all_read)?.apply {
            this.isVisible = viewModel.hasNotification
        }
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem?): Boolean {
        return item?.let {
            when (it.itemId) {
                R.id.redirect_to_preferences -> {
                    goTo(NotificationsActivity.createIntent(this))
                    true
                }
                R.id.mark_all_read -> {
                    viewModel.markAsAllRead()
                    true
                }
                else -> {
                    super.onOptionsItemSelected(item)
                }
            }
        } ?: kotlin.run {
            super.onOptionsItemSelected(item)
        }

    }

    private fun redirect(uri: Uri) {
        val uriMapper = uriToIntentMapperFactory.supply(this, true)
        try {
            uriMapper.dispatchData(uri)
        } catch (e: IllegalArgumentException) {
            Timber.e(e, "Invalid deep links")
        }
    }

    override fun onSupportNavigateUp() = onBackPressed().let { true }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }
}
