package com.intermarche.moninter.ui.account.management.preferences

import androidx.databinding.BaseObservable
import androidx.databinding.Bindable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.analytics.INTERACTION_CONSENTEMENT_CIBLAGE_PUB
import com.intermarche.moninter.analytics.INTERACTION_CONSENTEMENT_COMMUNICATION
import com.intermarche.moninter.analytics.INTERACTION_CONSENTEMENT_NAVIGATION
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.domain.account.Account.OptOuts
import com.intermarche.moninter.domain.account.Account.Optins
import com.intermarche.moninter.domain.account.GetOptInsUseCase
import com.intermarche.moninter.domain.account.NewsletterOption
import com.intermarche.moninter.domain.account.NewsletterOptions
import com.intermarche.moninter.domain.account.NoMobilePhoneNumberException
import com.intermarche.moninter.domain.account.OptinStatus
import com.intermarche.moninter.domain.account.UpdateOptInsUseCase
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.isFrFlavor
import com.intermarche.moninter.system.MobileNotificationsManager
import com.intermarche.moninter.ui.shared.viewmodel.ActionViewModel
import com.intermarche.moninter.ui.shared.viewmodel.EmptyStateViewModel
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindable
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import java.util.concurrent.atomic.AtomicBoolean

@Suppress("TooManyFunctions")
class NotificationsViewModel(
    private val getOptInsUseCase: GetOptInsUseCase,
    private val updateOptInsUseCase: UpdateOptInsUseCase,
    val notificationManager: MobileNotificationsManager,
    val tagManager: TagManager,
) : ViewModel(), DefaultLifecycleObserver {

    val onNotificationPrefsChanged: MutableLiveData<Boolean> = MutableLiveData()

    val newsletterVisibility: Boolean = isFrFlavor()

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

    val showCustomTabObserver: MutableLiveData<Unit> = MutableLiveData()

    fun onPartnerTextInfoClick() {
        showCustomTabObserver.value = Unit
    }

    override fun onCreate(owner: LifecycleOwner) {
        super.onCreate(owner)
        initialize()
    }

    fun initialize() {
        initOptOuts()
        refresh()
        form.onUpdateListener = ::onUserOptinsChangedFromUI
        form.onNewsletterUpdateListener = ::onUserNewsLettersChangedFromUI
    }

    private fun initOptOuts() {
        optOutCommunicationsModel.set(
            CheckBoxWithFoldViewModel(
                R.string.preferences_form_communication_optout_checkbox_text,
                R.string.preferences_form_communication_optout_description,
                onCheckedChanged = {
                    onUserOptinsChangedFromUI()
                },
                tagManager = tagManager,
                eventName = INTERACTION_CONSENTEMENT_COMMUNICATION,
            ),
        )
        optOutNavigationModel.set(
            CheckBoxWithFoldViewModel(
                R.string.preferences_form_navigation_optout_checkbox_text,
                R.string.preferences_form_navigation_optout_description,
                onCheckedChanged = {
                    onUserOptinsChangedFromUI()
                },
                tagManager = tagManager,
                eventName = INTERACTION_CONSENTEMENT_NAVIGATION,
            ),
        )
        optOutPubModel.set(
            CheckBoxWithFoldViewModel(
                R.string.preferences_form_pub_optout_checkbox_text,
                R.string.preferences_form_pub_optout_description,
                onCheckedChanged = {
                    onUserOptinsChangedFromUI()
                },
                tagManager = tagManager,
                eventName = INTERACTION_CONSENTEMENT_CIBLAGE_PUB,
            ),
        )
    }

    fun refresh(force: Boolean = false) {
        compositeDisposable.clear()

        compositeDisposable += getOptInsUseCase.get(force)
            .doOnSubscribe { isLoading.set(true) }
            .doFinally { isLoading.set(false) }
            .subscribeOn(ItmSchedulers.io())
            .subscribe(::fillForm) {
                onError(ErrorType.Refresh(it))
            }
    }

    override fun onCleared() {
        super.onCleared()
        compositeDisposable.clear()
    }

    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        notificationManager.setNotificationOptin()
        form.notifyChange()
    }

    val optOutCommunicationsModel = ObservableField<CheckBoxWithFoldViewModel>()
    val optOutNavigationModel = ObservableField<CheckBoxWithFoldViewModel>()
    val optOutPubModel = ObservableField<CheckBoxWithFoldViewModel>()

    /* *********************************************
     * Internal
     * *********************************************/

    private fun fillForm(optinStatus: OptinStatus) {
        error.set(null)
        form.write {
            optinMail = optinStatus.accountOptins.mail
            optinSms = optinStatus.accountOptins.smsItm
            optinEmail = optinStatus.accountOptins.emailItm
            optinShareDetails = optinStatus.accountOptins.shareDetails
            optinGroupement = optinStatus.accountOptins.groupement
            optinPartnerSms = optinStatus.accountOptins.smsPartner
            optinPartnerEmail = optinStatus.accountOptins.emailPartner

            optOutCommunicationsModel.get()?.isChecked?.set(
                optinStatus.accountOptOuts.communications.inverseValue()
                    ?: false,
            )
            optOutNavigationModel.get()?.isChecked?.set(
                optinStatus.accountOptOuts.navigation.inverseValue()
                    ?: false,
            )
            optOutPubModel.get()?.isChecked?.set(
                optinStatus.accountOptOuts.cibling.inverseValue()
                    ?: false,
            )

            optinPromo = optinStatus.newsletterOptions.promo?.isActive
            optinDriveInfo = optinStatus.newsletterOptions.driveInfo?.isActive
            optinFid = optinStatus.newsletterOptions.fid?.isActive

            optinDriveInfoTitle = optinStatus.newsletterOptions.driveInfo?.title ?: ""
            optinPromoTitle = optinStatus.newsletterOptions.promo?.title ?: ""
            optinFidTitle = optinStatus.newsletterOptions.fid?.title ?: ""

            optinStoreNewsTitle = optinStatus.newsletterOptions.storeNews?.title ?: ""
            optinStoreNews = optinStatus.newsletterOptions.storeNews?.isActive
        }
    }

    private fun onUserOptinsChangedFromUI() {
        compositeDisposable += updateOptInsUseCase
            .updateUserOptins(prepareUserOptinsStatus())
            .doOnSubscribe { isLoading.set(true) }
            .doFinally { isLoading.set(false) }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(::onWriteSuccess) {
                onError(ErrorType.OptinsUpdate(it))
            }
    }

    private fun onUserNewsLettersChangedFromUI() {
        compositeDisposable += updateOptInsUseCase
            .updateUserNewsLetters(prepareUserOptinsStatus())
            .doOnSubscribe { isLoading.set(true) }
            .doFinally { isLoading.set(false) }
            .subscribeOn(ItmSchedulers.io())
            .observeOn(ItmSchedulers.mainThread())
            .subscribe(::onWriteSuccess) {
                onError(ErrorType.NewsLettersUpdate(it))
            }
    }

    private fun prepareUserOptinsStatus() = OptinStatus(
        accountOptins = Optins(
            email = form.optinEmail,
            mail = form.optinMail,
            sms = form.optinSms,
            shareDetails = form.optinShareDetails,
            groupement = form.optinGroupement,
            smsPartner = form.optinPartnerSms,
            emailPartner = form.optinPartnerEmail,
            emailItm = form.optinEmail,
            smsItm = form.optinSms,
        ),
        accountOptOuts = OptOuts(
            communications = optOutCommunicationsModel.get()?.isChecked?.get()
                .inverseValue(),
            navigation = optOutNavigationModel.get()?.isChecked?.get().inverseValue(),
            cibling = optOutPubModel.get()?.isChecked?.get().inverseValue(),
        ),
        newsletterOptions = NewsletterOptions(
            driveInfo = form.optinDriveInfo?.let {
                NewsletterOption(
                    form.optinDriveInfoTitle
                        ?: "",
                    form.optinDriveInfo ?: false,
                )
            },
            promo = NewsletterOption(
                form.optinPromoTitle ?: "",
                form.optinPromo
                    ?: false,
            ),
            fid = NewsletterOption(
                form.optinFidTitle ?: "",
                form.optinFid
                    ?: false,
            ),
            storeNews = NewsletterOption(
                form.optinStoreNewsTitle ?: "",
                form.optinStoreNews
                    ?: false,
            ),
        ),
    )

    private fun onWriteSuccess() {
        error.set(null)
        listener?.onUpdateSuccess()
    }

    private fun onError(errorType: ErrorType) {
        if (errorType.throwable is NoMobilePhoneNumberException) {
            manageNoMobilePhone()
        } else {
            error.set(
                EmptyStateViewModel(
                    titleRes = errorType.throwable.toCommonErrorStringRes(),
                    actions = listOf(
                        ActionViewModel(R.string.retry, {
                            when (errorType) {
                                is ErrorType.Refresh -> refresh(true)
                                is ErrorType.OptinsUpdate -> onUserOptinsChangedFromUI()
                                is ErrorType.NewsLettersUpdate -> onUserNewsLettersChangedFromUI()
                            }
                        }),
                    ),
                ),
            )
        }
    }

    private sealed class ErrorType(open val throwable: Throwable) {
        data class Refresh(override val throwable: Throwable) : ErrorType(throwable)
        data class OptinsUpdate(override val throwable: Throwable) : ErrorType(throwable)
        data class NewsLettersUpdate(override val throwable: Throwable) : ErrorType(throwable)
    }

    private fun manageNoMobilePhone() {
        form.write {
            optinSms = false
        }
        listener?.onMobilePhoneNumberRequested()
    }

    fun onCheckedChanged(newValue: Boolean) {
        if (notificationManager.isSystemNotificationEnabled() != newValue) {
            onNotificationPrefsChanged.value = newValue
        }
    }

    private fun Boolean?.inverseValue() = this?.let { !it }
}

/* *********************************************
 * Optin form
 * *********************************************/
class NotificationsFormModel(private val notificationManager: MobileNotificationsManager) :
    BaseObservable() {

    var onUpdateListener: (() -> Unit)? = null
    var onNewsletterUpdateListener: (() -> Unit)? = null

    var mobileNotifications: Boolean
        @Bindable
        get() {
            return notificationManager.isSystemNotificationEnabled()
        }
        set(value) {
            // We only trigger the Batch update if the switch value matches the system settings
            // If the users refuses to go the settings after the dialog, we won't have updated the attributes
            if (value == notificationManager.isSystemNotificationEnabled()) {
                notificationManager.setNotificationOptin()
            }
        }

    @get:Bindable
    var optinMail: Boolean? by bindable(null, BR.optinMail, ::onOptinsChange)

    @get:Bindable
    var optinSms: Boolean? by bindable(null, BR.optinSms, ::onOptinsChange)

    @get:Bindable
    var optinEmail: Boolean? by bindable(null, BR.optinEmail, ::onOptinsChange)

    @get:Bindable
    var optinDriveInfo: Boolean? by bindable(null, BR.optinDriveInfo, ::onNewsLetterChange)

    @get:Bindable
    var optinFid: Boolean? by bindable(null, BR.optinFid, ::onNewsLetterChange)

    @get:Bindable
    var optinPromo: Boolean? by bindable(null, BR.optinPromo, ::onNewsLetterChange)

    @get:Bindable
    var optinShareDetails: Boolean? by bindable(null, BR.optinShareDetails, ::onOptinsChange)

    @get:Bindable
    var optinGroupement: Boolean? by bindable(null, BR.optinGroupement, ::onOptinsChange)

    @get:Bindable
    var optinPartnerSms: Boolean? by bindable(null, BR.optinPartnerSms, ::onOptinsChange)

    @get:Bindable
    var optinPartnerEmail: Boolean? by bindable(null, BR.optinPartnerEmail, ::onOptinsChange)

    @get:Bindable
    var optinFidTitle: String by bindable("", BR.optinFidTitle)

    @get:Bindable
    var optinPromoTitle: String by bindable("", BR.optinPromoTitle)

    @get:Bindable
    var optinDriveInfoTitle: String by bindable("", BR.optinDriveInfoTitle)

    @get:Bindable
    var optinStoreNewsTitle: String by bindable("", BR.optinStoreNewsTitle)

    @get:Bindable
    var optinStoreNews: Boolean? by bindable(null, BR.optinStoreNews, ::onNewsLetterChange)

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

    private fun onOptinsChange(unused: Boolean?) {
        if (!isWriting.get()) {
            onUpdateListener?.invoke()
        }
    }

    private fun onNewsLetterChange(unused: Boolean?) {
        if (!isWriting.get()) {
            onNewsletterUpdateListener?.invoke()
        }
    }
}

/* *********************************************
 * Factory
 * *********************************************/

class NotificationsViewModelFactory(
    private val getOptInsUseCase: GetOptInsUseCase,
    private val updateOptInsUseCase: UpdateOptInsUseCase,
    private val notificationManager: MobileNotificationsManager,
    private val tagManager: TagManager,
) {
    fun create() =
        NotificationsViewModel(
            getOptInsUseCase,
            updateOptInsUseCase,
            notificationManager,
            tagManager,
        )
}
