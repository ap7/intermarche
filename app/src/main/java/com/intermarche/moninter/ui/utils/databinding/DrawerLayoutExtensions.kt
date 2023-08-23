package com.intermarche.moninter.ui.utils.databinding

import android.view.View
import androidx.core.view.GravityCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import androidx.drawerlayout.widget.DrawerLayout
import androidx.drawerlayout.widget.DrawerLayout.DrawerListener

@BindingAdapter("isOpen", "changeEvent", requireAll = false)
fun openDrawerLayout(
    drawerLayout: DrawerLayout,
    isOpen: Boolean,
    changeEvent: InverseBindingListener?,
) {
    if (isOpen) {
        drawerLayout.openDrawer(GravityCompat.END)
    } else {
        drawerLayout.closeDrawer(GravityCompat.END)
    }

    changeEvent?.run {
        drawerLayout.addDrawerListener(object : DrawerListener {
            override fun onDrawerStateChanged(newState: Int) {
            }

            override fun onDrawerSlide(drawerView: View, slideOffset: Float) {
            }

            override fun onDrawerClosed(drawerView: View) {
                onChange()
            }

            override fun onDrawerOpened(drawerView: View) {
                onChange()
            }
        })
    }
}

@InverseBindingAdapter(attribute = "isOpen", event = "changeEvent")
fun captureDrawerState(drawerLayout: DrawerLayout): Boolean {
    return drawerLayout.isDrawerOpen(GravityCompat.END)
}
