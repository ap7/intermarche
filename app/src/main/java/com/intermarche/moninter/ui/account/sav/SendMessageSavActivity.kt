package com.intermarche.moninter.ui.account.sav

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.databinding.ActivitySendMessageSavBinding
import com.intermarche.moninter.databinding.ErrorSendMessageDialogBinding
import com.intermarche.moninter.domain.sav.SavTheme
import com.intermarche.moninter.tools.databinding.bind
import com.intermarche.moninter.ui.BaseEditTextActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.ui.utils.error.toMessageErrorDialog
import com.intermarche.moninter.ui.utils.error.toTitleErrorDialog
import com.intermarche.moninter.ui.widget.LoadingButton
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject
import timber.log.Timber

class SendMessageSavActivity : BaseEditTextActivity(R.layout.activity_send_message_sav) {
    override fun actionBack() {
        showAlertDialog {
            setTitle(getString(R.string.dialog_modification_title_sav))
            setMessage(getString(R.string.dialog_modification_message_sav))
            setCancelable(true)
            setNegativeButton(getString(R.string.no)) { dialog, _ ->
                dialog.dismiss()
            }
            setPositiveButton(getString(R.string.yes)) { dialogInterface, _ ->
                dialogInterface.dismiss()
                finish()
            }
        }
    }

    companion object {
        const val REQUEST_SEND_MESSAGE_SAV_WITHOUT_ORDER = 1222
        const val REQUEST_SEND_MESSAGE_SAV_WITH_ORDER = 1225
        const val SAV_THEME = "sav theme"
        const val COMMAND_NUMBER = "command_number"
        fun createIntent(source: Context, savTheme: SavTheme, command: String? = null) =
            source.intentFor<SendMessageSavActivity>().apply {
                putExtra(SAV_THEME, savTheme)
                if (command != null) {
                    putExtra(COMMAND_NUMBER, command)
                }
            }
    }

    @Inject
    lateinit var viewModelFactory: SendMessageViewModelFactory
    lateinit var viewModel: SendMessageViewModel
    val compositeDisposable = CompositeDisposable()
    var savTheme: SavTheme? = null
    var command: String? = null
    var alertDialogError: AlertDialog? = null
    var shouldLoadingButtonPrincipal = true

    private val bindingSav by bind<ActivitySendMessageSavBinding>(R.id.activity_send_message_sav)

    override fun actionValidate() {
        bindingSav.editTextField.validate.isEnabled = false
        if (shouldLoadingButtonPrincipal) {
            bindingSav.editTextField.validate.setLoading(true)
        }
        savTheme?.let { savThemeSafe ->
            compositeDisposable.add(
                viewModel.sendMessage(
                    objet = savThemeSafe.type,
                    message = bindingSav.editTextField.commentField.text.toString(),
                    commandNumber = command
                )
                    .subscribe(
                        {
                            if (shouldLoadingButtonPrincipal) {
                                bindingSav.editTextField.validate.setLoading(false)
                            }
                            dismissPopUp()
                            setResult(Activity.RESULT_OK)
                            finish()
                        },
                        { throwable ->
                            if (shouldLoadingButtonPrincipal) {
                                bindingSav.editTextField.validate.setLoading(false)
                            }
                            dismissPopUp()
                            bindingSav.editTextField.validate?.isEnabled = true
                            Timber.e(throwable.toString())
                            bindingSav.editTextField.validate.setLoading(false)
                            showPopError(throwable)
                        }
                    )
            )
        }
    }

    override val maxLength: Int
        get() = 1000
    override val hint: Int
        get() = R.string.your_message

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        viewModel = getViewModel {
            viewModelFactory.supply()
        }
        savTheme = intent.getParcelableExtra(SAV_THEME)
        command = intent.getStringExtra(COMMAND_NUMBER)
        command?.let {
            bindingSav.objetField.wording = getString(
                R.string.object_patteren_with_commend,
                savTheme?.label,
                it
            ).toHtmlSpanned()
        } ?: kotlin.run {
            bindingSav.objetField.wording =
                getString(R.string.object_patteren_without_commend, savTheme?.label).toHtmlSpanned()
        }
        bindingSav.editTextField.errorLength.wording = getString(R.string.limit_caracters)
        bindingSav.editTextField.validate.wording = getString(R.string.send_message_sav_button)
        initToolbar()
        displayUpAsBack(true)
        init()
    }

    private fun showPopError(throwable: Throwable) {
        val alertDialogBuilder = AlertDialog.Builder(this)
        val bindingError = ErrorSendMessageDialogBinding.inflate(LayoutInflater.from(this))
        alertDialogBuilder.setView(bindingError.root)
        bindingError.title.wording = getString(throwable.toTitleErrorDialog())
        bindingError.message.wording = getString(throwable.toMessageErrorDialog())
        alertDialogError = alertDialogBuilder.show()
        bindingError.cancel.setOnClickListener {
            alertDialogError?.dismiss()
        }
        bindingError.retry.setOnClickListener { buttonRetry ->
            alertDialogError?.setCancelable(false)
            shouldLoadingButtonPrincipal = false
            if (buttonRetry is LoadingButton) {
                buttonRetry.setLoading(true)
            }
            val savThemeLocal = savTheme
            if (savThemeLocal != null) {
                compositeDisposable.add(
                    viewModel.sendMessage(
                        objet = savThemeLocal.type,
                        message = bindingSav.editTextField.commentField.text.toString(),
                        commandNumber = command
                    )
                        .subscribe(
                            {
                                alertDialogError?.setCancelable(true)
                                shouldLoadingButtonPrincipal = true
                                if (buttonRetry is LoadingButton) {
                                    buttonRetry.setLoading(false)
                                }
                                alertDialogError?.dismiss()
                                setResult(Activity.RESULT_OK)
                                finish()
                            },
                            {
                                shouldLoadingButtonPrincipal = true
                                alertDialogError?.setCancelable(true)
                                if (buttonRetry is LoadingButton) {
                                    buttonRetry.setLoading(false)
                                }
                            }
                        )
                )
            }
        }
    }

    private fun dismissPopUp() {
        alertDialogError?.let {
            if (it.isShowing) {
                it.dismiss()
            }
        }
    }

    override fun finish() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(bindingSav.editTextField.commentField.windowToken, 0)
        super.finish()
    }

    override fun onDestroy() {
        compositeDisposable.clear()
        super.onDestroy()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
