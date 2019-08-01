package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.data.analytics.TagManager
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject


class AccountCompletionActivity : BaseActivity(R.layout.full_form_activity) {

    @Inject lateinit var tagManager: TagManager

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountCompletionActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                    .add(R.id.full_form_container, AccountCompletionFragment())
                    .commit()
        }
    }

    override fun onBackPressed() {
        tagManager.sendAccountCompletionAborted()
        showAccountCompletionDialog()
    }

    override fun onSupportNavigateUp(): Boolean {
        tagManager.sendAccountCompletionAborted()
        finish()
        return true
    }

    private fun showAccountCompletionDialog() {
        val dialog = showAlertDialog {
            setTitle(R.string.account_empty_address_button)
            setMessage(R.string.account_empty_address_msg_dialog)
            setPositiveButton(R.string.common_continue) { dialog, _ ->
                dialog.dismiss()
            }
            setNegativeButton(R.string.quitter) { dialog, _ ->
                dialog.dismiss()
                finish()
            }
            setCancelable(false)
        }
    }

}
