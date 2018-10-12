package com.intermarche.moninter.ui.account.management.preferences

import android.arch.lifecycle.Lifecycle
import android.arch.lifecycle.LifecycleObserver
import android.arch.lifecycle.OnLifecycleEvent
import android.arch.lifecycle.ViewModel
import android.databinding.BaseObservable
import android.databinding.Bindable
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account.Optins
import com.intermarche.moninter.domain.account.GetOptInsUseCase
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
                             notificationManager: MobileNotificationsManager) : ViewModel(), LifecycleObserver {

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

            optinPromo = optinStatus.newsletterOptions.promo
            optinDriveInfo = optinStatus.newsletterOptions.driveInfo
            optinVouchers = optinStatus.newsletterOptions.voucher
        }
    }

    private fun onDataChangedFromUI() {
        compositeDisposable += updateOptInsUseCase
                .set(OptinStatus(
                        accountOptins = Optins(
                                email = form.optinEmail,
                                mail = form.optinMail,
                                sms = form.optinSms,
                                shareDetails = form.optinShareDetails
                        ),
                        newsletterOptions = NewsletterOptions(
                                driveInfo = form.optinDriveInfo,
                                promo = form.optinPromo,
                                voucher = form.optinVouchers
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
    var optinVouchers: Boolean? by bindable(null, BR.optinVouchers, ::onChange)

    @get:Bindable
    var optinPromo: Boolean? by bindable(null, BR.optinPromo, ::onChange)

    @get:Bindable
    var optinShareDetails: Boolean? by bindable(null, BR.optinShareDetails, ::onChange)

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
