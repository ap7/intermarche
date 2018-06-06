package com.intermarche.moninter.ui.account.signup

import android.content.Context
import android.os.Bundle
import android.support.v4.app.Fragment
import android.support.v7.app.AlertDialog
import android.text.Html
import android.text.Spannable
import android.text.method.LinkMovementMethod
import android.text.style.URLSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.domain.account.france
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.ext.rx.plusAssign
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.ui.ItmLinkSpan
import com.intermarche.moninter.ui.shared.views.OptionalSpinner
import com.intermarche.moninter.ui.shared.views.form.Field.FirstNameField
import com.intermarche.moninter.ui.shared.views.form.Field.LastNameField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneField
import com.intermarche.moninter.ui.shared.views.form.Field.PhoneType.ANY
import com.intermarche.moninter.ui.shared.views.form.Field.SmsOptinField
import com.intermarche.moninter.ui.shared.views.form.FormRadioGroupLayout
import com.intermarche.moninter.ui.shared.views.form.FormTextInputLayout
import com.intermarche.moninter.ui.shared.views.form.FormValidator
import com.intermarche.moninter.ui.shared.views.optInOptionsAdapter
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.findView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.text
import com.intermarche.moninter.utils.unsafeLazy
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject


class SignUpTypePartMinimumFragment : Fragment() {

    companion object {
        fun newInstance() = SignUpTypePartMinimumFragment()
    }

    //================================================
    // Fields
    //================================================

    private val genderView by bindView<OptionalSpinner>(R.id.signup_identity_form_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_firstname)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_phone)
    private val optinSms by bindView<FormRadioGroupLayout>(R.id.signup_identity_form_part_optin_sms)
    private val optinEmail by unsafeLazy { findView<FormRadioGroupLayout>(R.id.signup_identity_form_part_optin_email).radioGroup }
    private val button by bindView<LoadingButton>(R.id.signup_identity_form_next_button)
    private val termsOfService by bindView<TextView>(R.id.signup_identity_form_part_terms_of_service)

    @Inject lateinit var viewModel: SignUpViewModel
    @Inject lateinit var tagManager: TagManager

    private val formValidator = FormValidator()

    private var alertDialog: AlertDialog? = null

    private lateinit var disposable: CompositeDisposable

    //================================================
    // Lifecycle
    //================================================

    override fun onAttach(context: Context?) {
        super.onAttach(context)
        activity.injector.signUpComponent().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.signup_identity_form_part_fragment, container, false)
    }

    override fun onViewCreated(view: View?, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        formValidator.setFormRootView(view as ViewGroup)

        val termsOfServiceSpannable = Html.fromHtml(resources.getString(R.string.signup_terms_of_service)) as Spannable
        for (urlSpan in termsOfServiceSpannable.getSpans(0, termsOfServiceSpannable.length, URLSpan::class.java)) {
            termsOfServiceSpannable.setSpan(ItmLinkSpan(), termsOfServiceSpannable.getSpanStart(urlSpan), termsOfServiceSpannable.getSpanEnd(urlSpan), 0)
        }
        termsOfService.movementMethod = LinkMovementMethod.getInstance()
        termsOfService.text = termsOfServiceSpannable

        genderView.apply {
            values = viewModel.form.genders.map { it to it.label }
            addOnValueChangeListener { value -> viewModel.form.gender = value as Account.Gender? }
            viewModel.form.gender?.let { selectedValue = it }
        }

        val optinValues = viewModel.form.optinValues.map { Pair(it.label, it) }

        optinSms.validator = SmsOptinField(viewModel.form.optinValues.find { it.value }!!.toString(), { viewModel.form.countries.france }, { viewModel.form.phone })::validate
        optinSms.radioGroup.apply {
            adapter = optInOptionsAdapter(optinValues)
            addOnOptionChangeListener { _, value -> viewModel.form.optinSms = value as OptinValue? }
            viewModel.form.optinSms?.let { selectOption(it) }
        }

        optinEmail.apply {
            adapter = optInOptionsAdapter(optinValues)
            addOnOptionChangeListener { _, value -> viewModel.form.optinEmail = value as OptinValue? }
            viewModel.form.optinEmail?.let { selectOption(it) }
        }

        phoneInput.apply {
            validator = { value, required -> PhoneField(ANY, { viewModel.form.countries.france }).validate(value, required) }
            text = viewModel.form.phone
            textChangeListener = {
                viewModel.form.phone = it
                optinSms.validate(checkIfEmpty = false)
            }
        }
        lastNameInput.apply {
            validator = LastNameField::validate
            text = viewModel.form.lastName
            textChangeListener = viewModel.form::lastName::set
        }
        firstNameInput.apply {
            validator = FirstNameField::validate
            text = viewModel.form.firstName
            textChangeListener = viewModel.form::firstName::set
        }

        button.setOnClickListener { attemptSubmit() }
    }

    override fun onResume() {
        super.onResume()
        disposable = CompositeDisposable()
    }


    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
        disposable.dispose()
    }

    override fun onDestroy() {
        super.onDestroy()
        button.dispose()
    }

    //================================================
    // Private method
    //================================================

    private fun attemptSubmit() {
        if (formValidator.validateForm()) {
            disposable += viewModel.createAccount(isMinimum = true)
                    .subscribeOn(ItmSchedulers.io())
                    .observeOn(ItmSchedulers.mainThread())
                    .doOnSubscribe { button.startAnimation() }
                    .doFinally { button.revertAnimation() }
                    .subscribe(
                            {
                                activity.goTo(SignUpSuccessActivity.createIntent(activity, viewModel.form.email!!))
                                activity.injector.releaseSignUpComponent()
                            },
                            { t ->
                                Timber.w(t)
                                alertDialog = activity.showAlertDialog {
                                    setTitle(R.string.signup_email_error_dialog_unkown_title)
                                    t.message?.let { setMessage(it) }
                                    setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
                                }
                            }
                    )
        } else {
            alertDialog = activity.showAlertDialog {
                setTitle(R.string.signup_form_alert_title)
                setMessage(R.string.signup_form_alert_body)
                setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
            }
        }
    }
}
