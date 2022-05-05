package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor

class AccountCompletionActivity : BaseActivity(R.layout.full_form_activity) {

    companion object {
        fun createIntent(source: Context) = source.intentFor<AccountCompletionActivity>()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        displayUpAsBack(true)
        supportFragmentManager.beginTransaction()
            .add(R.id.full_form_container, AccountCompletionFragment.newInstance())
            .commit()
    }

    override fun onBackPressed() {
        showAccountCompletionDialog()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }

    private fun showAccountCompletionDialog() {
        tagManager.tagScreenAccountCompletionFlowQuitPopup()
        dialog?.dismiss()
        dialog = showAlertDialog {
            setTitle(R.string.shopping_cart_account_completion_title)
            setMessage(R.string.account_empty_address_msg_dialog)
            setPositiveButton(R.string.common_continue) { dialog, _ ->
                tagManager.tagInteractionAccountCompletionFlowQuitPopup(false)
                dialog.dismiss()
            }
            setNegativeButton(R.string.quitter) { dialog, _ ->
                tagManager.tagInteractionAccountCompletionFlowQuitPopup(true)
                dialog.dismiss()
                finish()
            }
            setCancelable(false)
        }
    }

    override fun onPause() {
        super.onPause()
        dialog?.dismiss()
    }

    override fun onDestroy() {
        super.onDestroy()
        injector.releaseSignUpComponent()
    }
}
