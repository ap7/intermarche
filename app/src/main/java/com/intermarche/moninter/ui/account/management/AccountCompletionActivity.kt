package com.intermarche.moninter.ui.account.management

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor


class AccountCompletionActivity : BaseActivity(R.layout.full_form_activity) {

    var dialog: AlertDialog? = null

    companion object {
        private const val CAME_FROM_CART = "CAME_FROM_CART"
        fun createIntent(source: Context, isFromCart: Boolean = false) = source.intentFor<AccountCompletionActivity>().apply {
            putExtra(CAME_FROM_CART, isFromCart)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)
        supportFragmentManager.beginTransaction()
                .add(R.id.full_form_container, AccountCompletionFragment())
                .commit()
        intent?.extras?.getBoolean(CAME_FROM_CART)?.let { isFromCart ->
            if (isFromCart) {
                showAccountCompletionReminderDialog()
            }
        }
    }

    private fun showAccountCompletionReminderDialog() {
        dialog = showAlertDialog {
            setTitle(R.string.account_empty_address_button)
            setMessage(R.string.account_empty_address_reminder_msg_dialog)
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
            }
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
        dialog = showAlertDialog {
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

    override fun onPause() {
        super.onPause()
        dialog?.dismiss()
    }
}
