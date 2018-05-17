package com.intermarche.moninter.ui.shared.views

import android.view.View

class OnClickListenerWrapper(var listener: View.OnClickListener? = null,
                             private val action: (View) -> Unit) : View.OnClickListener {
    override fun onClick(view: View) {
        action(view)
        listener?.onClick(view)
    }
}