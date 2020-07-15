package com.intermarche.moninter.ui.notification

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.ItemTouchHelper
import com.batch.android.Batch
import com.batch.android.Batch.Messaging
import com.batch.android.BatchMessage.Format.BANNER
import com.batch.android.BatchMessage.Format.FULLSCREEN
import com.batch.android.BatchMessagingException
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivityNotificationCenterBinding
import com.intermarche.moninter.system.UriToIntentMapperFactory
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.management.AccountActivity
import com.intermarche.moninter.ui.account.management.preferences.NotificationsActivity
import com.intermarche.moninter.ui.openCustomTab
import com.intermarche.moninter.ui.utils.SwipeLeftRightCallbacks
import com.intermarche.moninter.utils.checkIsUrl
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import kotlinx.android.synthetic.main.activity_notification_center.*
import timber.log.Timber
import javax.inject.Inject

class NotificationCenterActivity : BaseActivity(R.layout.activity_notification_center) {
    @Inject lateinit var uriToIntentMapperFactory: UriToIntentMapperFactory
    @Inject lateinit var viewModelFactory: NotificationCenterViewModelFactory

    companion object {
        fun createIntent(source: Context) = source.intentFor<NotificationCenterActivity>()
    }

    lateinit var viewModel: NotificationCenterViewModel
    val disposable = CompositeDisposable()
    private val bindings by bind<ActivityNotificationCenterBinding>(R.id.notificationCenterActivity)

    private val itemTouchHelper by lazy {
        ItemTouchHelper(SwipeLeftRightCallbacks(context = this, leftImageRes = R.drawable.ic_trash_white, rightImageRes = R.drawable.ic_check_green, onLeftSwipe = {
            viewModel.markNotificationAsDeleted(it)
        }, onRightSwipe = {
            viewModel.markNotificationAsRead(it)
            notification_center_list.adapter?.notifyItemChanged(it)
        }, swipeRefreshLayout = notification_swipe_refresh))
    }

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
        disposable += viewModel.landingMessageObservable.subscribe {
            Batch.Messaging.setAutomaticMode(false)

            try {
                Messaging.show(this, it)
                it.format?.let { format ->
                    when (format) {
                        FULLSCREEN -> Messaging.loadFragment(this, it).show(supportFragmentManager, "batch-landing")
                        BANNER -> Messaging.loadBanner(this, it).show(this)
                        else -> Timber.i("Mobile Landing format ${format.name} not treated")
                    }


                } ?: kotlin.run {
                    Timber.i("Mobile Landing format null")
                }

            } catch (e: BatchMessagingException) {
                CrashlyticsExceptionReporter.reportNotFatalException(e, "Mobile Landing error Notification center")
            } finally {
                Messaging.setAutomaticMode(true)

            }

        }


        viewModel.showAppNotificationDialogListener.observe(this, Observer<Boolean> {
            if (it) {
                buildAppSettingsNotification()
            }
        })
        viewModel.onUserEnableNotificationListener.observe(this, Observer {
            if (it) {
                displaySnackbar(messageResId = R.string.notification_enabled_success_message)
            }
        })

        itemTouchHelper.attachToRecyclerView(bindings.notificationCenterList)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.notification_center_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.run {

            findItem(R.id.mark_all_read)?.apply {
                this.isVisible = viewModel.hasNotification
            }

            findItem(R.id.redirect_to_preferences)?.apply {
                this.isVisible = onlinePreferences.getAuthProfile()?.let { true } ?: false
            }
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
        if (uri.checkIsUrl()) {
            openCustomTab(uri)
        } else {
            val uriMapper = uriToIntentMapperFactory.supply(this, true)
            try {
                uriMapper.dispatchData(uri)
            } catch (e: IllegalArgumentException) {
                Timber.e(e, "Invalid deep links")
            }
        }
    }

    override fun onSupportNavigateUp() = handleBack(AccountActivity.createIntent(this)).let { true }

    override fun onDestroy() {
        disposable.clear()
        super.onDestroy()
    }
}

