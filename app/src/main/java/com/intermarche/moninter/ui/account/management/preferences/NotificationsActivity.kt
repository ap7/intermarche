package com.intermarche.moninter.ui.account.management.preferences

import android.app.Activity
import android.os.Bundle
import android.support.design.widget.CoordinatorLayout
import android.support.design.widget.Snackbar
import android.view.ViewGroup
import com.intermarche.moninter.R
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.account.management.smsoptin.RequestCellPhoneDialogFragment
import com.intermarche.moninter.ui.account.signup.OptinValue
import com.intermarche.moninter.ui.asError
import com.intermarche.moninter.ui.asSuccess
import com.intermarche.moninter.ui.loadingDialog
import com.intermarche.moninter.ui.shared.views.form.FormRadioGroupLayout
import com.intermarche.moninter.ui.shared.views.optInArrayOptionAdapter
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.displaySnackbar
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import javax.inject.Inject

class NotificationsActivity : NavigableActivity(R.layout.account_preferences_notifications_activity, Type.ACCOUNT, false),
        RequestCellPhoneDialogFragment.Callbacks {

    @Inject
    override lateinit var tagManager: TagManager

    @Inject
    lateinit var viewModelFactory: NotificationsViewModelFactory
    lateinit var viewModel: NotificationsViewModel

    private val smsOptInView by unsafeLazy { findViewById<FormRadioGroupLayout>(R.id.full_form_optin_sms).radioGroup }
    private val emailOptInView by unsafeLazy { findViewById<FormRadioGroupLayout>(R.id.full_form_optin_email).radioGroup }
    private val mailOptInView by unsafeLazy { findViewById<FormRadioGroupLayout>(R.id.full_form_optin_mail).radioGroup }
    private val shareDetailsOptInView by unsafeLazy { findViewById<FormRadioGroupLayout>(R.id.full_form_optin_share_details).radioGroup }
    private val loadingDialog by lazy { loadingDialog() }
    private var snackbar: Snackbar? = null
    private val coordinator by bindView<CoordinatorLayout>(R.id.notifications)

    private val formValidator = FormValidator()

    private val disposables = CompositeDisposable()

    private val rootView by bindView<ViewGroup>(R.id.notifications)


    /* ***************** */
    /*     Life cycle    */
    /* ***************** */

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        viewModel = getViewModel { viewModelFactory.create() }

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        formValidator.setFormRootView(rootView)
        initFormFields()
    }

    override fun onResume() {
        super.onResume()
        disposables += viewModel.optIns
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({ state ->
                               when {
                                   state.success -> onSuccess(state.asSuccess().data)
                                   state.loading -> onLoading()
                                   state.error -> onError(state.asError().throwable)
                               }
                           },
                           { error -> onError(error) })
    }

    override fun onPause() {
        disposables.clear()
        loadingDialog.dismiss()
        super.onPause()
    }


    /* ***************** */
    /*       View        */
    /* ***************** */

    private fun initFormFields() {
        val optInValues = viewModel.optInValues.map { Pair(it.label, it) }

        smsOptInView.apply {
            adapter = optInArrayOptionAdapter(optInValues)
            addOnOptionChangeListener { _, _ -> submit() }
        }
        emailOptInView.apply {
            adapter = optInArrayOptionAdapter(optInValues)
            addOnOptionChangeListener { _, _ -> submit() }
        }
        mailOptInView.apply {
            adapter = optInArrayOptionAdapter(optInValues)
            addOnOptionChangeListener { _, _ -> submit() }
        }
        shareDetailsOptInView.apply {
            adapter = optInArrayOptionAdapter(optInValues)
            addOnOptionChangeListener { _, _ -> submit() }
        }
    }

    private fun onLoading() {
        loadingDialog.show()
        snackbar?.dismiss()
    }

    private fun onSuccess(optIns: UiOptIns) {
        optIns.run {
            smsOptInView.selectOption(sms)
            emailOptInView.selectOption(email)
            mailOptInView.selectOption(mail)
            shareDetailsOptInView.selectOption(shareDetails)
        }
        loadingDialog.hide()
    }

    private fun onError(throwable: Throwable) {
        loadingDialog.hide()
        snackbar = displaySnackbar(messageResId = throwable.toCommonErrorStringRes(isWriteOperation = true),
                                   duration = Snackbar.LENGTH_LONG,
                                   view = coordinator)
    }

    private fun submit() {
        val isSmsSelected = (smsOptInView.selectedOption as OptinValue).value
        if (isSmsSelected && !viewModel.hasValidMobilePhone()) {
            RequestCellPhoneDialogFragment.newInstance().show(supportFragmentManager, "SMS_OPTIN")
            return
        }

        if (formValidator.validateForm()) {
            viewModel.updateOptIns(UiOptIns(email = emailOptInView.selectedOption as OptinValue,
                                            sms = smsOptInView.selectedOption as OptinValue,
                                            mail = mailOptInView.selectedOption as OptinValue,
                                            shareDetails = shareDetailsOptInView.selectedOption as OptinValue))
        }
    }

    /* ****************************************
     * Fragment callbacks
     * ****************************************/
    override fun onSmsOptinValidated() {
        snackbar = displaySnackbar(
                messageResId = R.string.preferences_notifications_saved,
                duration = Snackbar.LENGTH_SHORT,
                view = coordinator
        )
        viewModel.refresh()
    }

    override fun onSmsOptinInvalidated() {
        viewModel.refresh()
    }

    /* ***************** */
    /*       Static      */
    /* ***************** */

    companion object {
        fun createIntent(source: Activity) = source.intentFor<NotificationsActivity>()
    }
}
