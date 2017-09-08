package com.intermarche.moninter.ui

import android.content.Intent
import android.os.Bundle
import android.support.design.widget.BottomNavigationView
import android.support.v4.widget.DrawerLayout
import android.util.Log
import android.view.ViewGroup
import com.intermarche.moninter.BaseActivity
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.home.HomeActivity
import com.intermarche.moninter.ui.search.SearchActivity
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.inflate


abstract class NavigableActivity(private val layoutId: Int) : BaseActivity(R.layout.navigable_activity) {

    open val bottomNavigationView by bindView<BottomNavigationView>(R.id.nav_bar_navigation_view)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (layoutId > 0) inflate(layoutId, findViewById<ViewGroup>(R.id.nav_bar_view_container), true)
        findViewById<DrawerLayout>(R.id.navigable_drawer_layout).setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)

        bottomNavigationView.setOnNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_bar_account -> Log.i(this.javaClass.canonicalName, "Account")
                R.id.nav_bar_shelves -> if (this !is SearchActivity) SearchActivity.start(this, disableAnimation = true)
                R.id.nav_bar_loyalty -> Log.i(this.javaClass.canonicalName, "Loyalty")
                R.id.nav_bar_my_products -> Log.i(this.javaClass.canonicalName, "my products")
                R.id.nav_bar_store -> if (this !is HomeActivity) HomeActivity.start(this)
            }
            true
        }


    }

    override fun onResume() {
        super.onResume()
        bottomNavigationView.selectedItemId = when (this.javaClass) {
            SearchActivity::class.java -> R.id.nav_bar_shelves
            HomeActivity::class.java -> R.id.nav_bar_store
            else -> R.id.nav_bar_store
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        overridePendingTransition(0, 0)
    }


}