package com.intermarche.moninter.ui.account.sav

import android.app.Activity
import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.sav.SavTheme
import com.intermarche.moninter.ui.BaseEditTextActivity
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.activity_send_message_sav.*
import kotlinx.android.synthetic.main.layout_editext_field.*
import timber.log.Timber
import javax.inject.Inject

class SendMessageSavActivity : BaseEditTextActivity(R.layout.activity_send_message_sav) {
    companion object {
        const val REQUEST_SEND_MESSAGE_SAV_WITHOUT_COMMENT = 1222
        const val SAV_THEME = "sav theme"
        const val COMMAND_NUMBER = "command_number"
        fun createIntent(source: Context, savTheme: SavTheme, command: Int? = null) = source.intentFor<SendMessageSavActivity>().apply {
            putExtra(SAV_THEME, savTheme)
            if (command != null) {
                putExtra(COMMAND_NUMBER, command)
            }
        }

    }

    @Inject lateinit var viewModelFactory: SendMessageViewModelFactory
    lateinit var viewModel: SendMessageViewModel
    val compositeDisposable = CompositeDisposable()
    var savTheme: SavTheme? = null
    override fun actionValidate() {
        validate?.isEnabled = false
        savTheme?.let {
            compositeDisposable.add(viewModel.sendMessage(objet = it.type, message = commentField.text.toString(), commandNumber = null)
                                            .subscribe({
                                                           setResult(Activity.RESULT_OK)
                                                           finish()
                                                       }, {
                                                           validate?.isEnabled = true
                                                           Timber.e(it.toString())
                                                           validate.setLoading(false)
                                                       }))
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
        objet_field.text = getString(R.string.object_patteren, savTheme?.type).toHtmlSpanned()
        validate.text = getString(string.send_message_sav_button)
        initToolbar()
        displayUpAsBack(true)
        init()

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
