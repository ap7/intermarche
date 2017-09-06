package com.intermarche.moninter.ui.search

import android.support.design.widget.NavigationView
import android.support.v4.widget.DrawerLayout
import android.view.Gravity
import android.widget.CompoundButton
import android.widget.CompoundButton.OnCheckedChangeListener
import android.widget.RadioButton
import com.intermarche.moninter.R.id
import com.intermarche.moninter.ui.search.SortDrawerManager.Sort.DEFAULT

class SortDrawerManager(private val sortDrawer: DrawerLayout) {

    var onSortChangedListener: ((Sort) -> Unit)? = null

    private val navigationView = sortDrawer.findViewById<NavigationView>(id.search_sort_navigation_view)
    private val defaultMenuItem = navigationView.menu.findItem(id.search_sort_default)
    private val defaultRadioButton = defaultMenuItem.actionView as RadioButton
    private val priceAscMenuItem = navigationView.menu.findItem(id.search_sort_price_asc)
    private val priceAscRadioButton = priceAscMenuItem.actionView as RadioButton
    private val priceDescMenuItem = navigationView.menu.findItem(id.search_sort_price_desc)
    private val priceDescRadioButton = priceDescMenuItem.actionView as RadioButton
    private val capAscMenuItem = navigationView.menu.findItem(id.search_sort_price_cap_asc)
    private val capAscRadioButton = capAscMenuItem.actionView as RadioButton
    private val capDescMenuItem = navigationView.menu.findItem(id.search_sort_price_cap_desc)
    private val capDescRadioButton = capDescMenuItem.actionView as RadioButton

    enum class Sort(val value: Int) {
        DEFAULT(0),
        PRICE_ASC(1),
        PRICE_DESC(2),
        CAP_ASC(3),
        CAP_DESC(4);
    }

    private var invokeListener = true

    init {
        sortDrawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED)
        defaultMenuItem.isChecked = true
        defaultRadioButton.performClick()

        navigationView.setNavigationItemSelectedListener { item ->

            val radioButton = item.actionView as RadioButton
            if (item.isChecked) return@setNavigationItemSelectedListener true
            radioButton.performClick()
            true
        }


        val onCheckedChangeListener = CompoundButton.OnCheckedChangeListener { radioButton, isChecked ->
            if (!isChecked || !invokeListener) {
                return@OnCheckedChangeListener
            }
            resetFilters()
            radioButton.postDelayed({
                                        invokeListener = false
                                        radioButton.isChecked = true
                                        invokeListener = true
                                    }, 5)
            val sort: Sort
            when (radioButton) {
                defaultRadioButton -> {
                    defaultMenuItem.isChecked = true
                    sort = Sort.DEFAULT
                }
                priceAscRadioButton -> {
                    priceAscMenuItem.isChecked = true
                    sort = Sort.PRICE_ASC
                }

                priceDescRadioButton -> {
                    priceDescMenuItem.isChecked = true
                    sort = Sort.PRICE_DESC
                }
                capAscRadioButton -> {
                    capAscMenuItem.isChecked = true
                    sort = Sort.CAP_ASC
                }
                capDescRadioButton -> {
                    capDescMenuItem.isChecked = true
                    sort = Sort.CAP_DESC
                }
                else -> sort = DEFAULT
            }

            if (invokeListener) onSortChangedListener?.invoke(sort)
            closeDrawer()
        }

        initListeners(onCheckedChangeListener)

    }

    private fun resetFilters() {
        invokeListener = false
        defaultRadioButton.isChecked = false
        priceAscRadioButton.isChecked = false
        priceDescRadioButton.isChecked = false
        capAscRadioButton.isChecked = false
        capDescRadioButton.isChecked = false
        invokeListener = true
    }

    fun isDrawerOpen() = sortDrawer.isDrawerOpen(Gravity.END)

    fun closeDrawer() {
        sortDrawer.closeDrawer(Gravity.END)
    }

    fun openDrawer() {
        sortDrawer.openDrawer(Gravity.END)
    }

    private fun initListeners(listener: OnCheckedChangeListener) {
        defaultRadioButton.setOnCheckedChangeListener(listener)
        priceAscRadioButton.setOnCheckedChangeListener(listener)
        priceDescRadioButton.setOnCheckedChangeListener(listener)
        capAscRadioButton.setOnCheckedChangeListener(listener)
        capDescRadioButton.setOnCheckedChangeListener(listener)
    }

}