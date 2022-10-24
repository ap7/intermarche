package com.intermarche.moninter.ui

import android.app.Activity
import android.app.ActivityManager
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Menu
import android.view.View
import android.view.ViewGroup.LayoutParams
import android.view.inputmethod.InputMethodManager
import android.widget.FrameLayout
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.app.BaseContextWrappingDelegate
import androidx.appcompat.widget.AppCompatImageButton
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle.State.RESUMED
import androidx.lifecycle.Lifecycle.State.STARTED
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.localbroadcastmanager.content.LocalBroadcastManager
import com.google.android.gms.safetynet.SafetyNet
import com.google.android.material.snackbar.Snackbar
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.analytics.TagContext
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.app.MonInterApplication
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.ResetAppDataUseCase
import com.intermarche.moninter.domain.onboarding.ActionOnAddToCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.remoteconfig.remoteOrderStatus.GetRemoteOrderStatusConfigUseCase
import com.intermarche.moninter.domain.versioning.AppVersionInfos
import com.intermarche.moninter.domain.versionstatus.Configuration
import com.intermarche.moninter.domain.versionstatus.VersionStatusButtonType.CANCEL
import com.intermarche.moninter.domain.versionstatus.VersionStatusButtonType.LINK
import com.intermarche.moninter.domain.versionstatus.VersionStatusButtonType.QUIT
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.featureflipping.FeatureFlippingLocal
import com.intermarche.moninter.featureflipping.FeatureFlippingRepository
import com.intermarche.moninter.system.AppVersionManager
import com.intermarche.moninter.system.AppVersionStatusManager
import com.intermarche.moninter.system.USABILLA_FORM_FEEDBACK_ISSUE_SES_SURVEY
import com.intermarche.moninter.system.UriToIntentMapper
import com.intermarche.moninter.system.UriToIntentMapperFactory
import com.intermarche.moninter.system.UsabillaKeysUtils
import com.intermarche.moninter.system.createIntent
import com.intermarche.moninter.tools.NetworkStateMonitor
import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import com.intermarche.moninter.tools.log.ExceptionReporter
import com.intermarche.moninter.tools.wording.WordingServiceImp
import com.intermarche.moninter.ui.account.loyalty.LoyaltyActivity
import com.intermarche.moninter.ui.account.management.AccountCompletionActivity
import com.intermarche.moninter.ui.account.management.CustomTabsLogoutHelper
import com.intermarche.moninter.ui.account.management.SignOutViewModel
import com.intermarche.moninter.ui.account.management.SignOutViewModelFactory
import com.intermarche.moninter.ui.account.sav.AccountSavThemesActivity
import com.intermarche.moninter.ui.account.sav.AccountSavThemesActivity.Companion.REQUEST_SHOW_SAV
import com.intermarche.moninter.ui.checkout.auth.AuthenticationActivity
import com.intermarche.moninter.ui.favourite.ChooseBetweenShoppingListsDialogFragment
import com.intermarche.moninter.ui.home.v2.HomeActivity
import com.intermarche.moninter.ui.search.SearchBarCodeScannerActivity
import com.intermarche.moninter.ui.splash.view.SplashScreenActivity
import com.intermarche.moninter.ui.usabilla.UsabillaCta
import com.intermarche.moninter.ui.utils.requiredArguments
import com.intermarche.moninter.ui.welcome.WelcomeActivity
import com.intermarche.moninter.utils.HighlightUtils
import com.intermarche.moninter.utils.RxErrorHandlerManager
import com.intermarche.moninter.utils.checkIsUrl
import com.intermarche.moninter.utils.children
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getStringResourceId
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.goToAppSettings
import com.usabilla.sdk.ubform.UbConstants
import com.usabilla.sdk.ubform.Usabilla
import com.usabilla.sdk.ubform.UsabillaFormCallback
import com.usabilla.sdk.ubform.sdk.entity.FeedbackResult
import com.usabilla.sdk.ubform.sdk.form.FormClient
import io.didomi.sdk.Didomi
import io.reactivex.Single
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.disposables.Disposable
import io.reactivex.rxkotlin.plusAssign
import io.reactivex.rxkotlin.subscribeBy
import java.util.concurrent.TimeUnit.SECONDS
import javax.inject.Inject
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import net.openid.appauth.browser.BrowserSelector
import timber.log.Timber

@Suppress("LargeClass", "TooManyFunctions")
abstract class BaseActivity(
    private val layoutId: Int = 0,
    val needReWording: Boolean = true,
    val remoteConfigFetchEnabled: Boolean = false
) : BuildTypeActivity() {
    @Inject
    lateinit var appVersionManager: AppVersionManager

    @Inject
    lateinit var tagManager: TagManager

    @Inject
    lateinit var tagContext: TagContext

    @Inject
    lateinit var signOutViewModelFactory: SignOutViewModelFactory

    @Inject
    lateinit var onlinePreferences: OnlinePreferences

    @Inject
    lateinit var remoteConfigContract: RemoteConfigContract

    @Inject
    lateinit var featureFlippingRepository: FeatureFlippingRepository

    @Inject
    lateinit var appVersionStatusManager: AppVersionStatusManager

    @Inject
    lateinit var uriToIntentMapperFactory: UriToIntentMapperFactory

    @Inject
    lateinit var highlightUtils: HighlightUtils

    @Inject
    lateinit var restAppDataUseCase: ResetAppDataUseCase

    @Inject
    lateinit var remoteOrderStatusConfigUseCase: GetRemoteOrderStatusConfigUseCase

    @Inject
    lateinit var exceptionReporter: ExceptionReporter

    lateinit var signOutViewModel: SignOutViewModel

    var screenName: String = javaClass.simpleName
    var contentSquareScreenName: String? = null
    var dialogLoyaltyCanceled: AlertDialog? = null

    val baseCompositeDisposable = CompositeDisposable()
    val checkVersionCompositeDisposable = CompositeDisposable()
    val uriToIntentMapper by lazy<UriToIntentMapper> {
        uriToIntentMapperFactory.supply(this, true)
    }

    companion object {
        private const val SPLASH_DELAY: Long = 2
        const val USABILLA_FRAME_TAG = "usabilla_frame_tag"
        private val INTER_MARCHE_MESSENGER = Uri.parse("https://m.me/366230539391")
        private var wasBlockedStatusDialogDisplayed: Boolean = false
    }

    var toolbar: Toolbar? = null

    var isCheckVersionServiceEmitting: Boolean = false

    var dialog: Dialog? = null

    var shouldShowDidomi: Boolean = true

    open fun shouldLockOrientation(): Boolean = true

    private val closerFilter: IntentFilter = IntentFilter(UbConstants.INTENT_CLOSE_FORM)
    private val closerCampaignFilter: IntentFilter = IntentFilter(UbConstants.INTENT_CLOSE_CAMPAIGN)

    // When a mandatory update is requested but not displayed
    // because the activity was not visible, this object will be set to the value of the dialog.
    // otherwise it will be null
    var requestedMandatoryUpdate: MandatoryUpdateDialog? = null

    var lastShakeTimeStamp: Long? = null
    lateinit var sensorManager: SensorManager
    var accel = 10F
    var currentAccel = SensorManager.GRAVITY_EARTH
    var lastAccel = SensorManager.GRAVITY_EARTH
    val sensorListener = object : SensorEventListener {
        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

        override fun onSensorChanged(event: SensorEvent) {
            val y = event.values[1]
            lastAccel = currentAccel
            currentAccel = abs(y)
            val delta = currentAccel - lastAccel
            accel = accel * 0.9F + delta
            if (accel > 10) {
                Timber.d("shake! $accel $delta")
                val eventTimeStamp = System.currentTimeMillis()
                val lastEventTimeStamp = lastShakeTimeStamp
                lastEventTimeStamp?.let {
                    if (eventTimeStamp - it > 500) {
                        onUserShakePhone()
                        lastShakeTimeStamp = lastEventTimeStamp
                    }
                } ?: kotlin.run {
                    onUserShakePhone()
                    lastShakeTimeStamp = lastEventTimeStamp
                }
            }
        }
    }

    open fun onUserShakePhone() {
        if (dialog?.isShowing == true || usabillaFragment != null || !::rootView.isInitialized) {
            return
        }
        rootView.post {
            val screenShot = getScreenshotBitmapFromView(rootView)
            dialog = showAlertDialog {
                setIcon(R.drawable.ic_shake)
                setTitle(R.string.smart_conso_review_dialog_title)
                setMessage(R.string.smart_conso_review_dialog_message)
                setPositiveButton(R.string.smart_conso_review_positive_button) { dialog, _ ->
                    dialog.dismiss()
                    forceLoadUsabilla(
                        USABILLA_FORM_FEEDBACK_ISSUE_SES_SURVEY,
                        screenShot = screenShot
                    )
                }
                setNegativeButton(R.string.cancel) { dialog, _ ->
                    dialog.dismiss()
                }
            }
        }
    }

    private val usabillaReceiverClosePassive: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            // The passive feedback form has been closed and the feedback result is returned
            // The extra is INTENT_FEEDBACK_RESULT
            val res: FeedbackResult? =
                intent.getParcelableExtra(FeedbackResult.INTENT_FEEDBACK_RESULT)
            onUsabillaFormClosed(res)
        }
    }

    private val usabillaReceiverCloseCampaign: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            // The campaign feedback form has been closed and the feedback result is returned
            // The extra is INTENT_FEEDBACK_RESULT_CAMPAIGN
            val res: FeedbackResult? =
                intent.getParcelableExtra(FeedbackResult.INTENT_FEEDBACK_RESULT_CAMPAIGN)
            onUsabillaFormClosed(res)
        }
    }

    private var usabillaFrame: FrameLayout? = null
    private var usabillaFragment: Fragment? = null

    private val baseContextWrappingDelegate by lazy<AppCompatDelegate> {
        BaseContextWrappingDelegate(super.getDelegate())
    }

    override fun getDelegate() = if (needReWording) {
        baseContextWrappingDelegate
    } else {
        super.getDelegate()
    }

    private val accountCompletionActivityLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) {
            when (it.resultCode) {
                RESULT_OK -> displaySnackbar(
                    messageRes = string.full_form_submit_success_message,
                    duration = Snackbar.LENGTH_LONG
                )
            }
        }

    @Suppress("ComplexCondition")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            repeatOnLifecycle(RESUMED) {
                NetworkStateMonitor.onNetworkResumedFlow.collect {
                    Timber.e("checkVersionApp")
                    checkVersionApp()
                }
            }
        }
        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        if (shouldLockOrientation()) requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        if (layoutId > 0) setContentView(layoutId)
        val didomiInstance = Didomi.getInstance()
        val isDidomiReady = didomiInstance.isInitialized && didomiInstance.isReady
        if (shouldShowDidomi && FeatureFlippingConfig.isDidomiEnabled() && isDidomiReady &&
            didomiInstance.shouldConsentBeCollected()
        ) {
            didomiInstance.setupUI(this)
        }
        manageOnAddToCartAdditionalEvents()
    }

    private fun manageOnAddToCartAdditionalEvents() {
        lifecycleScope.launch {
            repeatOnLifecycle(STARTED) {
                highlightUtils.displayOnAddToCart.flowOn(Dispatchers.IO).collect { event ->
                    when (event) {
                        is ActionOnAddToCart.PushUserToConnect -> displaySnackbar(
                            string.alert_to_connect_add_to_cart
                        )
                        is ActionOnAddToCart.PushUserToCompleteAccount -> {
                            tagManager.tagScreenAccountCompletionFlowLauncherPopup()
                            dialog = showAlertDialog {
                                setTitle(string.add_to_cart_account_completion_title)
                                setMessage(string.add_to_cart_account_completion_message)
                                setPositiveButton(
                                    string.add_to_cart_account_completion_positive_CTA
                                ) { dialog, _ ->
                                    tagManager.tagInteractionAccountCompletionFlowLauncherPopup(
                                        false
                                    )
                                    accountCompletionActivityLauncher.launch(
                                        AccountCompletionActivity.createIntent(this@BaseActivity)
                                    )
                                    dialog.dismiss()
                                }
                                setNegativeButton(string.close_dialog) { dialog, _ ->
                                    tagManager.tagInteractionAccountCompletionFlowLauncherPopup(
                                        true
                                    )
                                    dialog.dismiss()
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun checkVersionApp() {
        if (
            !wasBlockedStatusDialogDisplayed &&
            FeatureFlippingConfig.isAppVersionStatusCheckEnabled()
        ) {
            checkVersionCompositeDisposable.clear()
            checkVersionCompositeDisposable += appVersionStatusManager.checkAppVersionStatus()
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                    displayBlockedDialog(it)
                }, {
                    Timber.e(it)
                })
        }
    }

    fun showLoyaltyCardCanceled() {
        tagManager.sendAlertTag(TagManager.ALERT_CARD_CANCELED)
        Handler(Looper.getMainLooper()).post {
            if (!isFinishing) {
                if (dialogLoyaltyCanceled == null) dialogLoyaltyCanceled =
                    createDialogLoyaltyCanceled()
                dialogLoyaltyCanceled?.show()
            }
        }
    }

    fun showBusinessExceptionDialog(
        title: String,
        message: String? = null,
        @DrawableRes iconId: Int? = null,
        cta: String = getString(R.string.ok)
    ) {
        dialog?.dismiss()
        dialog = showAlertDialog {
            setTitle(title)
            if (iconId != null) setIcon(iconId)
            if (message != null) setMessage(message)
            setPositiveButton(cta) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showRatingDialog() {
        dialog?.dismiss()
        dialog = showAlertDialog {
            setTitle(getString(R.string.rating_dialog_title))
            setMessage(getString(R.string.rating_dialog_message))
            setPositiveButton(getString(R.string.rating_dialog_to_store_button)) { dialog, _ ->
                dialog.dismiss()

                var appPackageName = packageName
                if (BuildConfig.DEBUG) {
                    appPackageName = appPackageName.replace(".debug", "")
                }

                val marketLink = "market://details?id=$appPackageName"
                val marketFallbackLink =
                    "https://play.google.com/store/apps/details?id=$appPackageName"
                try {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(marketLink)
                        )
                    )
                } catch (e: Exception) {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(marketFallbackLink)
                        )
                    )
                }
            }
            setNegativeButton(getString(R.string.rating_dialog_dissmis)) { DialogInterface, Int ->
                DialogInterface.dismiss()
                showReviewDialog()
            }
        }
    }

    fun goToCookies() {
        openCustomTab(Uri.parse(BuildConfig.PERSONAL_DATA_URL))
    }

    fun goToCGU() {
        openCustomTab(BuildConfig.LEGAL_MENTIONS_URL)
    }

    fun goToRecallProducts() {
        openCustomTab(BuildConfig.RECALL_PRODUCTS_URL)
    }

    private fun showReviewDialog() {
        dialog?.dismiss()
        dialog = showAlertDialog {
            setTitle(getString(R.string.rating_sav_dialog_title))
            setMessage(getString(R.string.rating_sav_dialog_message))
            setPositiveButton(getString(R.string.rating_sav_dialog_positive_button)) { dialog, _ ->
                dialog.dismiss()
                goTo(
                    AccountSavThemesActivity.createIntent(this@BaseActivity, true),
                    REQUEST_SHOW_SAV
                )
            }
            setNegativeButton(getString(R.string.rating_sav_dialog_negative_button)) { dialog, _ ->
                dialog.dismiss()
            }
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if ((requestCode == REQUEST_SHOW_SAV) && (resultCode == Activity.RESULT_OK)) {
            showPopUpSucceedMessageSent()
        }
    }

    fun showPopUpSucceedMessageSent() {
        dialog = showAlertDialog {
            setIcon(R.drawable.ic_message_sent_sav)
            setTitle(getString(R.string.pop_up_title_message_sent))
            setMessage(getString(R.string.pop_up_message_sent_message))
            setPositiveButton("OK") { _, _ ->
                dialog?.dismiss()
            }
        }
    }

    private fun createDialogLoyaltyCanceled(): AlertDialog {
        return createAlertDialog {
            setTitle(getString(R.string.card_loyalty_canceled_title_dialog))
            setMessage(getString(R.string.card_loyalty_canceled_message_dialog))
            setPositiveButton(
                getString(R.string.card_loyalty_canceled_button_positive_dialog)
            ) { _, _ ->
                startActivity(LoyaltyActivity.createIntent(this@BaseActivity))
            }
            setNegativeButton(getString(R.string.card_loyalty_canceled_button_cancel)) { d, _ ->
                d.dismiss()
            }
            setOnDismissListener(
                DialogInterface.OnDismissListener {
                    dialogLoyaltyCanceled = null
                }
            )
        }
    }

    override fun onStart() {
        super.onStart()
        if (!::signOutViewModel.isInitialized) {
            signOutViewModel = getViewModel { signOutViewModelFactory.supply() }
            signOutViewModel.actionShowLogoutTab.observe(this) {
                logoutSessionEnded(false)
            }
        }
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(usabillaReceiverClosePassive, closerFilter)
        LocalBroadcastManager.getInstance(this)
            .registerReceiver(usabillaReceiverCloseCampaign, closerCampaignFilter)

        // Now that toolbar is configured, add id on back button for automated UI tests,
        toolbar?.let {
            addIdToToolbarBackButton()
        }
    }

    open fun onUsabillaFormClosed(feedbackResult: FeedbackResult?) {
        usabillaCta?.hide()
        usabillaFragment?.let {
            usabillaFragmentManager.beginTransaction().remove(it).commit()
            usabillaFragment = null
            resetBaseUsabillaConfig()
            onUsabillaFragmentDismissed?.invoke()
            onUsabillaFragmentDismissed = null
        }
    }

    val ratingBroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            showRatingDialog()
        }
    }

    override fun onResume() {
        sensorManager.registerListener(
            sensorListener,
            sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
            SensorManager.SENSOR_DELAY_NORMAL
        )
        super.onResume()
        checkVersionApp()
        sendScreenTag()
        LocalBroadcastManager.getInstance(this).registerReceiver(
            ratingBroadcastReceiver,
            IntentFilter(MonInterApplication.SHOW_RATING_POPUP)
        )
        if (!RxErrorHandlerManager.isHandlerInitialized) {
            RxErrorHandlerManager.setHandler()
        }
        observeOnRemoteConfig()
        UsabillaKeysUtils.displayUsabillaEventIfNeeded(this)
        requestedMandatoryUpdate?.show(supportFragmentManager, "MandatoryUpdateDialog")
        requestedMandatoryUpdate = null
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        if (FeatureFlippingConfig.isDisplayWordingIdEnabled()) {
            for (i in 0 until menu.size()) {
                val menuItem = menu.getItem(i)
                menuItem.title = getStringResourceId(menuItem.title, menuItem.itemId)
            }
        }

        return super.onPrepareOptionsMenu(menu)
    }

    private fun observeOnRemoteConfig() {
        if (!remoteConfigFetchEnabled) return
        baseCompositeDisposable += remoteConfigContract.fetchRemoteConfigData()
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread()).subscribeBy(
                onComplete = ::syncWithRemoteConfig,
                onError = ::syncWithRemoteConfig
            )
    }

    open fun syncWithRemoteConfig(error: Throwable? = null) {
        if (error != null) {
            // Look in the cause, because throwable is always hiden type
            // com.google.firebase.remoteconfig.FirebaseRemoteConfigClientException
            when (error.cause) {
                // Means no network, nothing to report.
                is java.net.SocketTimeoutException,
                is java.net.UnknownHostException,
                is javax.net.ssl.SSLHandshakeException -> {
                }
                else -> exceptionReporter.reportException(error)
            }
        }

        remoteOrderStatusConfigUseCase.execute()
        WordingServiceImp.syncWording()
        baseCompositeDisposable += featureFlippingRepository.fetchAppFeatures()
            .map {
                FeatureFlippingLocal.initAppFeaturesList(it)
            }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({}, { Timber.e(it) })
    }

    override fun onStop() {
        super.onStop()
        baseCompositeDisposable.clear()
        checkVersionCompositeDisposable.clear()

        LocalBroadcastManager.getInstance(this).unregisterReceiver(usabillaReceiverClosePassive)
        LocalBroadcastManager.getInstance(this).unregisterReceiver(usabillaReceiverCloseCampaign)
    }

    open fun sendScreenTag() {
        tagManager.tagScreenView(screenName, contentSquareScreenName)
        Timber.e("called tagScreenView ${this.javaClass.simpleName}")
    }

    override fun onPause() {
        sensorManager.unregisterListener(sensorListener)
        super.onPause()
        LocalBroadcastManager.getInstance(this).unregisterReceiver(ratingBroadcastReceiver)
    }

    override fun onDestroy() {
        dialog?.dismiss()
        super.onDestroy()
    }

    lateinit var rootView: FrameLayout
    var usabillaCta: UsabillaCta? = null
    var containerUsabillaID: Int = R.id.usabilla_frame
    var usabillaFragmentManager = supportFragmentManager
    var onUsabillaFragmentDismissed: (() -> Unit)? = {}

    override fun setContentView(layoutResID: Int) {
        prepareView(layoutResID)

        super.setContentView(rootView)
        initToolbar()
    }

    private fun prepareView(layoutResID: Int) {
        rootView = FrameLayout(this).apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
        }

        layoutInflater.inflate(layoutResID, rootView)
        usabillaFrame = FrameLayout(this).apply {
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT)
            id = R.id.usabilla_frame
        }

        rootView.addView(usabillaFrame)

        if (FeatureFlippingConfig.isUsabillaIdEnabled() && (application as MonInterApplication).isUsabillaInitialized) {
            Usabilla.updateFragmentManager(supportFragmentManager)
        }
    }

    fun redirect(uri: Uri) {
        if (uri.checkIsUrl()) {
            openCustomTab(uri)
        } else {
            try {
                uriToIntentMapper.dispatchData(uri)
            } catch (e: IllegalArgumentException) {
                Timber.e(e, "Invalid deep links")
            }
        }
    }

    fun redirectToDeeplink(deeplinkValue: String) {
        redirect(Uri.parse("${BuildConfig.APP_SCHEME}://${BuildConfig.APP_HOST}$deeplinkValue"))
    }

    fun resetBaseUsabillaConfig() {
        Usabilla.updateFragmentManager(supportFragmentManager)
        containerUsabillaID = R.id.usabilla_frame
    }

    fun loadUsabilla(formId: String) {
        if (FeatureFlippingConfig.isUsabillaIdEnabled() && (application as MonInterApplication).isUsabillaInitialized) {
            tagManager.tagUsabillaAcccount()
            Usabilla.loadFeedbackForm(
                formId,
                null,
                null,
                object : UsabillaFormCallback {
                    override fun formLoadSuccess(formClient: FormClient) {
                        Timber.i("Usabilla formLoadSuccess")
                        if (!isFinishing) {
                            usabillaFragment = formClient.fragment
                            usabillaCta?.apply {
                                show()
                                setOnClickListener {
                                    if (!isFinishing) {
                                        usabillaFragmentManager.beginTransaction().replace(
                                            containerUsabillaID,
                                            formClient.fragment,
                                            USABILLA_FRAME_TAG
                                        ).commit()
                                    }
                                }
                            }
                        }
                    }

                    override fun mainButtonTextUpdated(p0: String?) {
                        Timber.i("Usabilla mainButtonTextUpdated")
                    }

                    override fun formLoadFail() {
                        Timber.i("Usabilla formLoadFail")
                    }
                }
            )
        }
    }

    fun forceLoadUsabilla(
        formId: String,
        onLoadFail: () -> Unit = {},
        screenShot: Bitmap? = null,
        onLoaded: () -> Unit = {},
        onFragmentDismissed: () -> Unit = {}
    ) {
        if (FeatureFlippingConfig.isUsabillaIdEnabled() && (application as MonInterApplication).isUsabillaInitialized) {
            tagManager.tagUsabillaAcccount()
            onUsabillaFragmentDismissed = onFragmentDismissed
            Usabilla.loadFeedbackForm(
                formId,
                screenShot,
                null,
                object : UsabillaFormCallback {
                    override fun formLoadSuccess(formClient: FormClient) {
                        if (!isFinishing) {
                            onLoaded()
                            usabillaFragment = formClient.fragment
                            usabillaFragmentManager.beginTransaction()
                                .replace(
                                    containerUsabillaID,
                                    formClient.fragment,
                                    USABILLA_FRAME_TAG
                                )
                                .commit()
                        }
                    }

                    override fun mainButtonTextUpdated(p0: String?) {}

                    override fun formLoadFail() {
                        Timber.e("Usabilla formLoadFail")
                        onLoadFail.invoke()
                    }
                }
            )
        }
    }

    fun resetUserData(): Disposable {
        return restAppDataUseCase.execute(this)
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe({
                tagManager.resetAppData()
                goTo(
                    WelcomeActivity.createIntent(this).apply {
                        this.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                )
                finish()
            }, {
                // force clear app data and  kill it
                (getSystemService(ACTIVITY_SERVICE) as? ActivityManager)?.clearApplicationUserData()
                    ?: finish()
            })
    }

    fun getScreenshotBitmapFromView(view: View?): Bitmap? {
        view?.let { currentView ->
            return try {
                val bitmap = Bitmap.createBitmap(
                    currentView.width,
                    currentView.height,
                    Bitmap.Config.RGB_565
                )
                bitmap.eraseColor(Color.WHITE)
                val canvas = Canvas(bitmap)
                currentView.draw(canvas)
                bitmap
            } catch (e: Exception) {
                Timber.e(e)
                CrashlyticsExceptionReporter.reportNotFatalException(
                    e,
                    "${this::class.java.simpleName}.getScreenshotBitmapFromView"
                )
                null
            }
        } ?: return null
    }

    /**
     * Override this method if the feedback button should be absent from this page
     */
    protected open val mustHideFeedbackButton: Boolean = false

    override fun setTitle(titleId: Int) {
        super.setTitle(titleId)
        supportActionBar?.apply {
            setTitle(titleId)
            setDisplayShowTitleEnabled(true)
        }
    }

    fun setTitleInToolbar(title: String) {
        super.setTitle(title)
        supportActionBar?.apply {
            setTitle(title)
            setDisplayShowTitleEnabled(true)
        }
    }

    fun initToolbar() {
        findViewById<Toolbar>(R.id.toolbar)?.let {
            toolbar = it
            setSupportActionBar(it)
        }
    }

    fun displayUpAsBack(isEnabled: Boolean) {
        supportActionBar?.setDisplayHomeAsUpEnabled(isEnabled)
    }

    fun showTitle(isEnabled: Boolean) {
        supportActionBar?.setDisplayShowTitleEnabled(isEnabled)
    }

    private fun addIdToToolbarBackButton() {
        toolbar?.children?.firstOrNull { it is AppCompatImageButton }?.id = R.id.toolbar_back_button
    }

    @SuppressWarnings("LongMethod")
    protected fun prepareApplicationData(
        appAvailableAction: () -> Unit,
        failureAction: () -> Unit = appAvailableAction
    ): Disposable {
        if (!FeatureFlippingConfig.isAppVersionStatusCheckEnabled()) {
            return Single.timer(SPLASH_DELAY, SECONDS)
                .flatMap {
                    appVersionManager.observeAppVersionInfo()
                        .subscribeOn(ItmSchedulers.io())
                }
                .doOnSubscribe { isCheckVersionServiceEmitting = true }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                    { appVersionInfo ->
                        isCheckVersionServiceEmitting = false
                        appVersionInfo.message ?: run {
                            failureAction.invoke()
                            return@subscribe
                        }
                        when (appVersionInfo.status) {
                            AppVersionInfos.Status.BLOCKED -> displayBlockedDialog(
                                appVersionInfo.message!!
                            )
                            AppVersionInfos.Status.OPTIONAL_UPDATE -> displayOptionalUpdateDialog(
                                appVersionInfo.message!!,
                                appVersionInfo.lastAppUrl,
                                appAvailableAction
                            )
                            AppVersionInfos.Status.MANDATORY_UPDATE -> displayMandatoryUpdateDialog(
                                appVersionInfo.message!!,
                                appVersionInfo.lastAppUrl
                            )
                            else -> appAvailableAction.invoke()
                        }
                    },
                    { error ->
                        isCheckVersionServiceEmitting = false
                        Timber.w(error)
                        failureAction.invoke()
                    }
                )
        } else {
            return Single.timer(SPLASH_DELAY, SECONDS)
                .flatMap {
                    appVersionStatusManager.checkAppVersionStatus()
                }
                .doOnSubscribe { isCheckVersionServiceEmitting = true }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(
                    { configuration ->
                        isCheckVersionServiceEmitting = false
                        displayBlockedDialog(configuration, appAvailableAction)
                    },
                    { error ->
                        isCheckVersionServiceEmitting = false
                        Timber.w(error)
                        failureAction.invoke()
                    }
                )
        }
    }

    private fun displayOptionalUpdateDialog(
        message: AppVersionInfos.Message,
        updateUrl: String,
        action: () -> Unit
    ) = showAlertDialog {
        setTitle(message.title)
        setMessage(message.text)
        setPositiveButton(R.string.splash_dialog_update_ok) { dialog, _ ->
            dialog.dismiss()
            startActivityForResult(
                createIntent(updateUrl),
                SplashScreenActivity.OPTIONAL_UPDATE_REQUEST_CODE
            )
        }
        setNegativeButton(R.string.splash_dialog_update_later) { dialog, _ ->
            dialog.dismiss()
            action.invoke()
        }
        setCancelable(false)
    }.also { dialog = it }

    private fun displayMandatoryUpdateDialog(message: AppVersionInfos.Message, updateUrl: String) {
        if (lifecycle.currentState.isAtLeast(RESUMED)) {
            MandatoryUpdateDialog.newInstance(message, updateUrl)
                .show(supportFragmentManager, "MandatoryUpdateDialog")
        } else {
            requestedMandatoryUpdate = MandatoryUpdateDialog.newInstance(message, updateUrl)
        }
    }

    private fun displayBlockedDialog(message: AppVersionInfos.Message) = showAlertDialog {
        setTitle(message.title)
        setMessage(message.text)
        setPositiveButton(R.string.ok) { dialog, _ ->
            dialog.dismiss()
            finish()
        }
        setCancelable(false)
    }.also { dialog = it }

    private fun displayBlockedDialog(
        configuration: Configuration,
        nextStepAction: (() -> Unit)? = null
    ) {
        wasBlockedStatusDialogDisplayed = true
        showAlertDialog {
            setTitle(configuration.title)
            setMessage(configuration.message)
            for (button in configuration.buttons) {
                when (button.type) {
                    QUIT -> setNegativeButton(button.label) { dialog, _ ->
                        dialog.dismiss()
                        finishAffinity()
                    }
                    CANCEL -> setNeutralButton(button.label) { dialog, _ ->
                        dialog.dismiss()
                        nextStepAction?.invoke()
                    }
                    LINK -> setPositiveButton(button.label) { dialog, _ ->
                        startActivity(
                            Intent(Intent.ACTION_VIEW).apply {
                                data = Uri.parse(button.value)
                            }
                        )
                        finishAffinity()
                    }
                }
            }
            setCancelable(false)
        }.also {
            dialog = it
        }
    }

    open fun handleBack(intent: Intent = HomeActivity.createIntent(this)) {
        if (isTaskRoot) {
            goTo(intent)
        }
        super.onBackPressed()
    }

    override fun onBackPressed() {
        if (!dismissUsabileFragmentsIfNeeded()) {
            super.onBackPressed()
        }
    }

    fun logoutSessionEnded(isRestData: Boolean = false) {
        goTo(SignOutActivity.createIntent(this, isRestData))
    }

    fun reloadDataLayer() {
        tagContext.getDataLayer()
    }

    fun buildAppSettingsNotification() = showAlertDialog {
        setTitle(R.string.preferences_notifications_enable_dialog_title)
        setMessage(R.string.preferences_notifications_enable_dialog_text)
        setPositiveButton(R.string.ok) { dialog, _ ->
            goToAppSettings()
            dialog.dismiss()
        }
        setNegativeButton(R.string.cancel) { dialog, _ ->
            dialog.dismiss()
        }
    }

    fun openMessenger() {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, INTER_MARCHE_MESSENGER))
        } catch (e: ActivityNotFoundException) {
            openCustomTab(INTER_MARCHE_MESSENGER)
        }
    }

    fun isTagContextInitialized(): Boolean {
        return ::tagContext.isInitialized
    }

    fun dismissUsabileFragmentsIfNeeded(): Boolean {
        return usabillaFragment?.let {
            if (!it.isAdded) {
                false
            } else {
                Usabilla.dismiss(this)
                true
            }
        } ?: false
    }

    fun requestAuthentication(intent: Intent? = null) {
        goTo(AuthenticationActivity.createIntent(this, intent))
    }

    fun displayUnsynchronizedCartDialog(onDismiss: (() -> Unit)) {
        dialog?.dismiss()
        dialog = showAlertDialog {
            setTitle(R.string.checkout_conflict_dialog_tunel2_title)
            setMessage(resources.getString(R.string.checkout_conflict_dialog_tunel2_msg))
            setCancelable(false)
            setPositiveButton(R.string.checkout_conflict_dialog_tunel2_cta) { dialog, _ ->
                dialog.dismiss()
                onDismiss.invoke()
            }
        }
    }

    fun showCustomTabSignOut() {
        CustomTabsLogoutHelper(
            this,
            signOutViewModel.endSessionUrl,
            {
                onSignOut()
            },
            {
                onSignOut()
            },
            BrowserSelector.select(this, signOutViewModel.authConfig.browserMatcher)?.packageName,
            true
        )
    }

    open fun onSignOut() {}

    fun openEmailsApps() {
        val intent = Intent(Intent.ACTION_MAIN)
        intent.addCategory(Intent.CATEGORY_APP_EMAIL)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        startActivity(Intent.createChooser(intent, getString(string.chose_email_client)))
    }

    fun hideKeyBoard() {
        val imm: InputMethodManager? =
            this.getSystemService(Activity.INPUT_METHOD_SERVICE) as? InputMethodManager
        var view: View? = currentFocus
        if (view == null) {
            view = View(this)
        }
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }

    fun checkRecpatcha(actionAfterRecpatcha: (token: String?) -> Unit) {
        if (FeatureFlippingConfig.isRecaptchaEnabled()) {
            SafetyNet.getClient(this).verifyWithRecaptcha(BuildConfig.SAFETYNET_KEY)
                .addOnSuccessListener(this) { response ->
                    // Indicates communication with reCAPTCHA service was
                    // successful.
                    val userResponseToken = response.tokenResult
                    actionAfterRecpatcha(userResponseToken)
                }
                .addOnFailureListener(this) { e ->
                    Timber.e(e.toString())
                    actionAfterRecpatcha(null)
                }
        } else actionAfterRecpatcha(null)
    }
}

class MandatoryUpdateDialog : DialogFragment() {

    private var delegate: Delegate? = null
    lateinit var message: AppVersionInfos.Message
    lateinit var updateUrl: String

    companion object {
        private const val ARG_MESSAGE = "arg-message"
        private const val ARG_UPDATE_URL = "arg-update-url"

        fun newInstance(message: AppVersionInfos.Message, updateUrl: String) =
            MandatoryUpdateDialog().apply {
                arguments = Bundle().apply {
                    putParcelable(ARG_MESSAGE, message)
                    putString(ARG_UPDATE_URL, updateUrl)
                }
                isCancelable = false
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requiredArguments {
            message = getParcelable(ARG_MESSAGE)!!
            updateUrl = getString(ARG_UPDATE_URL)!!
        }
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        delegate = activity as Delegate
    }

    override fun onDetach() {
        delegate = null
        super.onDetach()
    }

    override fun onCreateDialog(savedInstanceState: Bundle?) = requireActivity().createAlertDialog {
        setTitle(message.title)
        setMessage(message.text)
        setPositiveButton(R.string.splash_dialog_update_ok) { _, _ -> /* Nothing to do : see workaround in onResume() */ }
        setNegativeButton(R.string.splash_dialog_update_later) { _, _ -> delegate?.onCancel() }
    }

    override fun onResume() {
        super.onResume()
        // Workaround to prevent fragment to be closed when "OK" button is fired
        (dialog as? AlertDialog)?.let { dialog ->
            dialog.getButton(Dialog.BUTTON_POSITIVE)
                .setOnClickListener { delegate?.onUpdate(updateUrl) }
        }
    }

    interface Delegate {
        fun onUpdate(url: String)
        fun onCancel()
    }
}

fun Activity.goToScanActivity(ecommerce: Boolean = true) {
    goTo(SearchBarCodeScannerActivity.createIntent(this, ecommerce))
}

fun BaseActivity.addToShoppingCartList(product: Product) {
    tagManager.sendAddToSHoppingListInteractionEvent(
        product.idProduit
    )
    ChooseBetweenShoppingListsDialogFragment.newInstance(
        product = product,
        fragmentManager = supportFragmentManager
    )
}

fun BaseFragment.addToShoppingCartList(product: Product) {
    tagManager.sendAddToSHoppingListInteractionEvent(
        product.idProduit
    )
    ChooseBetweenShoppingListsDialogFragment.newInstance(
        product = product,
        fragmentManager = parentFragmentManager
    )
}
