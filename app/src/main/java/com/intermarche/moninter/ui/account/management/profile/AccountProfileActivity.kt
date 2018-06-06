package com.intermarche.moninter.ui.account.management.profile

import android.app.Activity
import android.app.DatePickerDialog
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.View
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.UpdateProfileInteractor.WarningOnLostLoyaltyException
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendAccountProfileViewTag
import com.intermarche.moninter.tools.analytics.sendSavedUserProfile
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.error.toCommonErrorStringRes
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.inflateStub
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import com.intermarche.moninter.utils.showLegalBirthDatePicker
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.plusAssign
import timber.log.Timber
import java.util.Locale
import javax.inject.Inject


class AccountProfileActivity : NavigableActivity(R.layout.account_profile_activity, Type.ACCOUNT) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountProfileActivity>()
        const val PROFILE_REQUEST_CODE = 1
        private const val STATE_SHOULD_SHOW_SUBMIT_BUTTON = "SHOULD_SHOW_SUBMIT_BUTTON"
    }


    //================================================
    // Fields
    //================================================


    @Inject lateinit var factory: AccountProfileViewModelFactory
    lateinit var viewModel: AccountProfileViewModel
    @Inject lateinit var locale: Locale
    @Inject override lateinit var tagManager: TagManager

    private val formValidator = FormValidator()
    private val compositeDisposable = CompositeDisposable()
    private var alertDialog: AlertDialog? = null
    private var datePickerDialog: DatePickerDialog? = null

    private var shouldShowSubmitButton = false
    private lateinit var viewManager: FormViewManager


    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.signUpComponent().inject(this)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel = getViewModel { factory.supply() }

        val rootView = findViewById<View>(R.id.account_profil_container).apply {
            inflateStub<View>(if (viewModel.form.isProfessionnal) R.id.account_profil_pro_stub
                              else R.id.account_profil_individual_stub)
        }

        formValidator.setFormRootView(findViewById(R.id.account_profil_container))

        viewManager = if (viewModel.form.isProfessionnal) {
            ProfessionalFormViewManager(rootView,
                                        viewModel.form,
                                        viewModel.genders,
                                        ::submitForm)
        } else {
            IndividualFormViewManager(rootView,
                                      viewModel.form,
                                      viewModel.genders,
                                      locale,
                                      { date, listener -> showLegalBirthDatePicker(listener, date) },
                                      ::submitForm)
        }
    }

    override fun onResume() {
        super.onResume()
        if (shouldShowSubmitButton) viewManager.showSubmitButton(animated = false)

        tagManager.sendAccountProfileViewTag()
    }

    override fun onStop() {
        compositeDisposable.clear()
        datePickerDialog?.dismiss()
        alertDialog?.dismiss()
        super.onStop()
    }

    override fun onDestroy() {
        super.onDestroy()
        injector.releaseSignUpComponent()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(STATE_SHOULD_SHOW_SUBMIT_BUTTON, shouldShowSubmitButton)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        shouldShowSubmitButton = savedInstanceState.getBoolean(STATE_SHOULD_SHOW_SUBMIT_BUTTON, false)
    }

    //================================================
    // Private methods
    //================================================


    private fun updateUserAccount(deleteLoyaltyOnConflict: Boolean = false) {
        compositeDisposable += viewModel.updateAccount(deleteLoyaltyOnConflict)
                .subscribeOn(ItmSchedulers.io())
                .observeOn(ItmSchedulers.mainThread())
                .doOnSubscribe { viewManager.submitButton.startAnimation() }
                .doFinally { viewManager.submitButton.revertAnimation() }
                .subscribe(
                        {
                            setResult(Activity.RESULT_OK, intent)
                            finish()
                        },
                        { t ->
                            Timber.e(t)
                            when (t) {
                                is WarningOnLostLoyaltyException -> {
                                    alertDialog = showAlertDialog {
                                        setTitle(R.string.account_profile_loyalty_warning_dialog_title)
                                        setIcon(R.drawable.img_warning)
                                        setMessage(R.string.account_profile_loyalty_warning_dialog_msg)
                                        setPositiveButton(R.string.account_profile_loyalty_warning_dialog_cancel) { dialog, _ -> dialog.dismiss() }
                                        setNegativeButton(R.string.account_profile_loyalty_warning_dialog_confirm) { _, _ -> updateUserAccount(deleteLoyaltyOnConflict = true) }
                                    }
                                }
                                else -> {
                                    alertDialog = showAlertDialog {
                                        setTitle(R.string.account_profile_error_dialog_unkown_msg)
                                        setMessage(t.toCommonErrorStringRes(true))
                                        setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
                                        setPositiveButton(R.string.retry) { dialog, _ ->
                                            dialog.dismiss()
                                            updateUserAccount()
                                        }
                                    }
                                }
                            }
                        }
                )
        tagManager.sendSavedUserProfile()
    }


    private fun submitForm() {
        if (formValidator.validateForm()) {
            updateUserAccount()
        }
    }
}
