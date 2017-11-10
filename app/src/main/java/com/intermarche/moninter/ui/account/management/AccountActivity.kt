package com.intermarche.moninter.ui.account.management

import android.app.Activity
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.R.string
import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.account.fullName
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.intentFor
import javax.inject.Inject

class AccountActivity : NavigableActivity(R.layout.account_activity, 4, true) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountActivity>()
    }

    @Inject lateinit var userProfile: UserProfile
    @Inject lateinit var viewModel: AccountViewModel

    private var alertDialog: AlertDialog? = null

    private val nameView by bindView<TextView>(R.id.account_user_name)
    private val profileView by bindView<View>(R.id.account_item_info)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        injector.appComponent().inject(this)

        nameView.text = viewModel.getAccount()?.fullName
        profileView.setOnClickListener { goTo(AccountInfoActivity.createIntent(this)) }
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

    private fun showLogoutDialog() {
        alertDialog = showAlertDialog {
            setTitle(string.account_signout_title)
            setMessage(string.account_signout_msg)
            setPositiveButton(string.confirm) { dialog, _ ->
                viewModel.signOut()
                goTo(createIntent(this@AccountActivity))
                finish()
                dialog.dismiss()
            }
            setNegativeButton(string.cancel) { dialog, _ -> dialog.dismiss() }
        }
    }

    override fun onPause() {
        super.onPause()
        alertDialog?.dismiss()
    }

}