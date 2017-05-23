package com.intermarche.moninter.ui.home

import android.content.Context
import android.os.Bundle
import android.support.v7.widget.Toolbar
import android.view.Menu
import android.view.MenuItem
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.search.SearchActivity
import com.intermarche.moninter.utils.intentFor

class HomeActivity : BaseActivity(R.layout.home_activity) {

    companion object {
        fun start(source: Context, pdv: Int) {
            val intent = source.intentFor<HomeActivity>().apply { putExtra(EXTRA_PDV, pdv) }
            source.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setSupportActionBar((findViewById(R.id.home_toolbar) as Toolbar))
        supportActionBar?.apply {
            setDisplayShowTitleEnabled(false)
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.home_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.home_menu_action_search -> {
                SearchActivity.start(this, pdv, disableAnimation = true)
                true
            }
            R.id.home_menu_action_shopping_cart -> {
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

}