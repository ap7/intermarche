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
import android.widget.ArrayAdapter
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.france
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.analytics.TagManager
import com.intermarche.moninter.tools.analytics.sendPartAccountCreationPartViewTag
import com.intermarche.moninter.ui.Field.FirstNameField
import com.intermarche.moninter.ui.Field.LastNameField
import com.intermarche.moninter.ui.Field.PhoneField
import com.intermarche.moninter.ui.Field.SmsOptinField
import com.intermarche.moninter.ui.FormTextInputLayout
import com.intermarche.moninter.ui.FormValidator
import com.intermarche.moninter.ui.ItmLinkSpan
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.widget.AutoCompleteSpinner
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.set
import com.intermarche.moninter.utils.text
import io.reactivex.disposables.CompositeDisposable
import timber.log.Timber
import javax.inject.Inject


class SignUpTypePartFragment : Fragment() {

    companion object {
        fun newInstance() = SignUpTypePartFragment()
    }

    //================================================
    // Fields
    //================================================

    private val genderSpinner by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_gender_autocomplete)
    private val lastNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_lastname)
    private val firstNameInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_firstname)
    private val phoneInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_textinput_phone)
    private val optinSmsInput by bindView<FormTextInputLayout>(R.id.signup_identity_form_part_textinput_optin_sms)
    private val optinSms by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_optin_sms_autocomplete)
    private val optinEmail by bindView<AutoCompleteSpinner>(R.id.signup_identity_form_optin_email_autocomplete)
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

        val genderAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, viewModel.form.genders)
        genderSpinner.setAdapter(genderAdapter)
        genderSpinner.setOnItemClickListener { _, _, position, _ -> viewModel.form.gender = genderAdapter.getItem(position) }
        viewModel.form.gender?.let { genderSpinner.text.set(it.toString()) }

        optinSmsInput.validator = SmsOptinField(viewModel.form.optinValues.find { it.value }!!.label, { viewModel.form.countries.france }, { viewModel.form.phone })::validate
        val optinSmsAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, viewModel.form.optinValues)
        optinSmsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinSms.setAdapter(optinSmsAdapter)
        optinSms.setOnItemClickListener { _, _, position, _ ->
            viewModel.form.optinSms = optinSmsAdapter.getItem(position)
            optinSmsInput.validate()
        }
        viewModel.form.optinSms?.let { optinSms.text.set(it.toString()) }

        val optinEmailAdapter = ArrayAdapter(activity, android.R.layout.simple_spinner_item, viewModel.form.optinValues)
        optinEmailAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        optinEmail.setAdapter(optinEmailAdapter)
        optinEmail.setOnItemClickListener { _, _, position, _ -> viewModel.form.optinEmail = optinEmailAdapter.getItem(position) }
        viewModel.form.optinEmail?.let { optinEmail.text.set(it.toString()) }

        phoneInput.apply {
            validator = { value, required -> PhoneField(false, { viewModel.form.countries.france }).validate(value, required) }
            text = viewModel.form.phone
            textChangeListener = {
                viewModel.form.phone = it
                optinSmsInput.validate(checkIfEmpty = false)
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
        tagManager.sendPartAccountCreationPartViewTag()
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
            viewModel.createAccount(isMinimum = true)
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
