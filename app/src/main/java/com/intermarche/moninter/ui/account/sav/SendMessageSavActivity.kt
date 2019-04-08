package com.intermarche.moninter.ui.account.sav

import android.app.Activity
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.ui.BaseEditTextActivity
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.getViewModel
import com.intermarche.moninter.utils.injector
import io.reactivex.disposables.CompositeDisposable
import kotlinx.android.synthetic.main.activity_send_message_sav.*
import kotlinx.android.synthetic.main.layout_editext_field.*
import timber.log.Timber
import javax.inject.Inject

class SendMessageSavActivity : BaseEditTextActivity(R.layout.activity_send_message_sav) {
    companion object {
        const val REQUEST_SHOW_POP_UP_SUCCEED = 1222
    }

    @Inject lateinit var viewModelFactory: SendMessageViewModelFactory
    lateinit var viewModel: SendMessageViewModel
    private val objet = "APPLICATION"
    val compositeDisposable = CompositeDisposable()
    override fun actionValidate() {
        validate?.isEnabled = false
        compositeDisposable.add(viewModel.sendMessage(objet, message = commentField.text.toString(), commandNumber = null)
                                        .subscribe({
                                                       setResult(Activity.RESULT_OK)
                                                       finish()
                                                   }, {
                                                       validate?.isEnabled = true
                                                       Timber.e(it.toString())
                                                       validate.setLoading(false)
                                                   }))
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
        objet_field.text = getString(R.string.object_patteren, objet).toHtmlSpanned()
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
