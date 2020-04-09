package com.intermarche.moninter.ui.account.management.preferences

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.OnLifecycleEvent
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Optins
import com.intermarche.moninter.domain.account.GetOptInsUseCase
import com.intermarche.moninter.domain.account.NewsletterOption
import com.intermarche.moninter.domain.account.NewsletterOptions
import com.intermarche.moninter.domain.account.NoMobilePhoneNumberException
import com.intermarche.moninter.domain.account.OptinStatus
import com.intermarche.moninter.domain.account.UpdateOptInsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindable
import io.reactivex.disposables.CompositeDisposable
import java.util.concurrent.atomic.AtomicBoolean

class NotificationsViewModel(private val getOptInsUseCase: GetOptInsUseCase,
                             private val updateOptInsUseCase: UpdateOptInsUseCase,
                             val notificationManager: MobileNotificationsManager) : ViewModel(), LifecycleObserver {

    private val compositeDisposable = CompositeDisposable()

    /* *********************************************
     * Listener
     * *********************************************/
    interface Listener {
        fun onUpdateSuccess()
        fun onMobilePhoneNumberRequested()
        fun onGotoSystemPreferences()
    }

    var listener: Listener? = null

    /* *********************************************
     * Exposed
     * *********************************************/

    val form = NotificationsFormModel(notificationManager)

    val isLoading = ObservableBoolean(false)

    val error = ObservableField<EmptyStateViewModel>()

    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    fun initialize() {
        refresh()
        form.onUpdateListener = ::onDataChangedFromUI
    }

    fun refresh(force: Boolean = false) {
        compositeDisposable.clear()

        compositeDisposable += getOptInsUseCase.get(force)
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .subscribeOn(ItmSchedulers.io())
                .subscribe(::fillForm, ::onError)
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    fun tearDown() {
        compositeDisposable.clear()
    }

    fun goToSystemPreferences() {
        listener?.onGotoSystemPreferences()
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_RESUME)
    fun onResume() {
        if (notificationManager.isSystemNotificationEnabled() && !notificationManager.isNotificationOptin()) {
            notificationManager.setNotificationOptin(true)
        }
        if(!notificationManager.isSystemNotificationEnabled()){
            listener?.onGotoSystemPreferences()
        }
        form.notifyChange()
    }

    /* *********************************************
     * Internal
     * *********************************************/

    private fun fillForm(optinStatus: OptinStatus) {
        error.set(null)
        form.write {
            optinMail = optinStatus.accountOptins.mail
            optinSms = optinStatus.accountOptins.sms
            optinEmail = optinStatus.accountOptins.email
            optinShareDetails = optinStatus.accountOptins.shareDetails
            optinGroupement = optinStatus.accountOptins.groupement

            optinPromo = optinStatus.newsletterOptions.promo?.isActive
            optinDriveInfo = optinStatus.newsletterOptions.driveInfo?.isActive
            optinFid = optinStatus.newsletterOptions.fid?.isActive

            optinDriveInfoTitle = optinStatus.newsletterOptions.driveInfo?.title ?: ""
            optinPromoTitle = optinStatus.newsletterOptions.promo?.title ?: ""
            optinFidTitle = optinStatus.newsletterOptions.fid?.title ?: ""
        }
    }

    private fun onDataChangedFromUI() {
        compositeDisposable += updateOptInsUseCase
                .set(OptinStatus(
                        accountOptins = Optins(
                                email = form.optinEmail,
                                mail = form.optinMail,
                                sms = form.optinSms,
                                shareDetails = form.optinShareDetails,
                                groupement = form.optinGroupement
                        ),
                        newsletterOptions = NewsletterOptions(
                                driveInfo = form.optinDriveInfo?.let {
                                    NewsletterOption(form.optinDriveInfoTitle
                                                             ?: "", form.optinDriveInfo ?: false)
                                },
                                promo = NewsletterOption(form.optinPromoTitle ?: "", form.optinPromo
                                        ?: false),
                                fid = NewsletterOption(form.optinFidTitle ?: "", form.optinFid
                                        ?: false)
                        )
                ))
                .doOnSubscribe { isLoading.set(true) }
                .doFinally { isLoading.set(false) }
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe(::onWriteSuccess, ::onError)
    }

    private fun onWriteSuccess() {
        listener?.onUpdateSuccess()
    }

    private fun onError(throwable: Throwable) {
        when (throwable) {
            is NoMobilePhoneNumberException -> manageNoMobilePhone()
            else -> error.set(EmptyStateViewModel(
                    titleRes = throwable.toCommonErrorStringRes(),
                    actions = listOf(
                            ActionViewModel(R.string.retry, { refresh(true) })
                    )
            ))
        }
    }

    private fun manageNoMobilePhone() {
        form.write {
            optinSms = false
        }
        listener?.onMobilePhoneNumberRequested()
    }
}

/* *********************************************
 * Optin form
 * *********************************************/
class NotificationsFormModel(private val notificationManager: MobileNotificationsManager) : BaseObservable() {

    var onUpdateListener: (() -> Unit)? = null

    var mobileNotifications: Boolean
        @Bindable
        get() {
            return notificationManager.isNotificationOptin()
        }
        set(value) {
            notificationManager.setNotificationOptin(value)
            notifyPropertyChanged(BR.mobileNotifications)
        }

    /**
     * Warning when notifications are enabled but system notifications are disabled
     */
    val notificationWarning: Boolean
        @Bindable("mobileNotifications")// When mobileNotifications field changes, will refresh this value
        get() {
            return mobileNotifications && !notificationManager.isSystemNotificationEnabled()
        }

    @get:Bindable
    var optinMail: Boolean? by bindable(null, BR.optinMail, ::onChange)

    @get:Bindable
    var optinSms: Boolean? by bindable(null, BR.optinSms, ::onChange)

    @get:Bindable
    var optinEmail: Boolean? by bindable(null, BR.optinEmail, ::onChange)

    @get:Bindable
    var optinDriveInfo: Boolean? by bindable(null, BR.optinDriveInfo, ::onChange)

    @get:Bindable
    var optinFid: Boolean? by bindable(null, BR.optinFid, ::onChange)

    @get:Bindable
    var optinPromo: Boolean? by bindable(null, BR.optinPromo, ::onChange)

    @get:Bindable
    var optinShareDetails: Boolean? by bindable(null, BR.optinShareDetails, ::onChange)

    @get:Bindable
    var optinGroupement: Boolean? by bindable(null, BR.optinGroupement, ::onChange)

    @get:Bindable
    var optinFidTitle: String by bindable("", BR.optinFidTitle)

    @get:Bindable
    var optinPromoTitle: String by bindable("", BR.optinPromoTitle)

    @get:Bindable
    var optinDriveInfoTitle: String by bindable("", BR.optinDriveInfoTitle)

    private val isWriting = AtomicBoolean(false)

    /**
     * Do operations on this form programmatically (not from user actions)
     */
    internal fun write(closure: NotificationsFormModel.() -> Unit) {
        isWriting.set(true)
        closure()
        isWriting.set(false)
        notifyChange()
    }

    private fun onChange(unused: Boolean?) {
        if (!isWriting.get()) {
            onUpdateListener?.invoke()
        }
    }
}

/* *********************************************
 * Factory
 * *********************************************/

class NotificationsViewModelFactory(private val getOptInsUseCase: GetOptInsUseCase, private val updateOptInsUseCase: UpdateOptInsUseCase, private val notificationManager: MobileNotificationsManager) {
    fun create() = NotificationsViewModel(getOptInsUseCase, updateOptInsUseCase, notificationManager)
}
