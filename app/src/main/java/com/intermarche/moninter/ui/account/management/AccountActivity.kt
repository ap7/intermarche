package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.fullName
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import io.reactivex.disposables.CompositeDisposable
import javax.inject.Inject

class AccountActivity : NavigableActivity(R.layout.account_activity, Type.ACCOUNT, true) {

    //================================================
    // Companion Object
    //================================================

    companion object {
        private const val NEED_STORE_UPDATED_NOTIFICATION = "NEED_STORE_UPDATED_NOTIFICATION"

        fun createIntent(source: Activity, needStoreUpdatedNotification: Boolean) =
                source.intentFor<AccountActivity>().apply {
                    putExtra(NEED_STORE_UPDATED_NOTIFICATION, needStoreUpdatedNotification)
                }
    }

    //================================================
    // Fields
    //================================================

    private var alertDialog: AlertDialog? = null

    private val nameView by bindView<TextView>(R.id.account_user_name)
    private val profileView by bindView<View>(R.id.account_item_info)
    private val helpView by bindView<View>(R.id.account_item_help)

    private val disposable = CompositeDisposable()

    @Inject lateinit var viewModel: AccountViewModel

    //================================================
    // Lifecycle
    //================================================

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        initViews()

        val needStoreUpdateNotification = intent.getBooleanExtra(NEED_STORE_UPDATED_NOTIFICATION, false)
        if (needStoreUpdateNotification && savedInstanceState == null) showStoreUpdatedDialog()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.account_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.account_menu_signout -> showLogoutDialog()
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onPause() {
        alertDialog?.dismiss()
        super.onPause()
    }

    override fun onDestroy() {
        disposable.dispose()
        super.onDestroy()
    }

    //================================================
    // Private methods
    //================================================

    private fun initViews() {
        nameView.text = viewModel.getAccount()?.fullName
        profileView.setOnClickListener { goTo(AccountInfoActivity.createIntent(this)) }
        helpView.setOnClickListener { goTo(AccountHelpActivity.createIntent(this)) }
    }

    private fun showLogoutDialog() {
        alertDialog = showAlertDialog {
            setTitle(R.string.account_signout_title)
            setMessage(R.string.account_signout_msg)
            setCancelable(false)
            setPositiveButton(R.string.confirm) { dialog, _ ->
                viewModel.signOut()
                goTo(createIntent(this@AccountActivity, false))
                dialog.dismiss()
                finish()
            }
            setNegativeButton(R.string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    private fun showStoreUpdatedDialog() {
        alertDialog = showAlertDialog {
            setTitle(R.string.account_profile_store_updated)
            setPositiveButton(R.string.ok) { dialog, _ -> dialog.dismiss() }
        }
    }
}
