package com.intermarche.moninter.ui.account

import android.app.Activity
import android.os.Bundle
import android.view.View
import com.intermarche.moninter.R.id
import com.intermarche.moninter.R.layout
import com.intermarche.moninter.ui.NavigableActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.goTo
import com.intermarche.moninter.utils.intentFor

class AccountInfoActivity : NavigableActivity(layout.account_info_activity, 4) {

    companion object {
        fun createIntent(source: Activity) = source.intentFor<AccountInfoActivity>()
    }

    private val profileView by bindView<View>(id.account_info_item_profile)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        profileView.setOnClickListener { goTo(AccountProfileActivity.createIntent(this)) }

    }
}