package com.intermarche.moninter.ui.usabilla

import android.view.View
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

class UsabillaViewWrapper(private val realView: View) : UsabillaCta {
    override fun show() {
        realView.show()
    }

    override fun hide() {
        realView.go()
    }

    override fun setOnClickListener(listener: (View) -> Unit) {
        realView.setOnClickListener(listener)
    }
}

class UsabillaExtendedFabWrapper(private val fab: ExtendedFloatingActionButton) : UsabillaCta {

    override fun show() {
        fab.show()
    }

    override fun hide() {
        fab.hide()
    }

    override fun setOnClickListener(listener: (View) -> Unit) {
        fab.setOnClickListener(listener)
    }
}
