package com.intermarche.moninter.ui.account.management.smartconso

import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import androidx.annotation.LayoutRes
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.BaseActivity
import com.intermarche.moninter.ui.account.faq.subjects.AccountFAQActivity
import com.intermarche.moninter.utils.goTo

abstract class BaseSmartConsoActivity(@LayoutRes val layoutRes: Int) :
    BaseActivity(layoutId = layoutRes) {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setTitle(R.string.score_title)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.smart_conso_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
// Handle item selection
        return when (item.itemId) {
            R.id.faq -> {
                goTo(AccountFAQActivity.createIntent(this, true, true))
                true
            }
            R.id.cookies -> {
                goToPersonalData()
                true
            }
            R.id.cgu -> {
                goToCGU()
                true
            }
            android.R.id.home -> {
                onBackPressed()
                return true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}
