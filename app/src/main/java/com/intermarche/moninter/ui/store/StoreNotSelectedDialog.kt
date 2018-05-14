package com.intermarche.moninter.ui.store

import android.app.Activity
import android.app.Dialog
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.showAlertDialog
import com.intermarche.moninter.utils.goTo

internal fun Activity.showStoreSelectDialog(): Dialog =
        showAlertDialog {
            setTitle(R.string.account_profile_store_select_dialog_title)
            setMessage(R.string.account_profile_store_select_dialog_msg)
            setCancelable(false)
            setFinishOnTouchOutside(false)
            setPositiveButton(R.string.ok) { dialog, _ ->
                dialog.dismiss()
                goTo(StoreLocatorActivity.createIntent(this@showStoreSelectDialog))
            }
        }
