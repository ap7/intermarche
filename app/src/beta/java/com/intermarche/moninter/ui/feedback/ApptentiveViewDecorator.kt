package com.intermarche.moninter.ui.feedback

import android.view.View
import android.view.ViewGroup
import androidx.coordinatorlayout.widget.CoordinatorLayout
import com.apptentive.android.sdk.Apptentive
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.children
import timber.log.Timber

object ApptentiveViewDecorator {

    fun injectApptentiveButton(view: View?) {
        if (view == null) return

        Apptentive.canShowMessageCenter { canShow ->
            if (canShow) {
                val coordinator = view.findCoordinator()
                if (coordinator == null) {
                    Timber.w("No coordinator found to show the Apptentive message center")
                } else {
                    coordinator.addView(R.layout.feedback_fab).setOnClickListener {
                        Apptentive.showMessageCenter(it.context)
                    }
                }
            } else {
                Timber.i("Apptentive decided that the message center can't be shown !")
            }
        }
    }

    private fun View.findCoordinator(): CoordinatorLayout? {
        return when (this) {
            is CoordinatorLayout -> this
            is ViewGroup -> children.mapNotNull { it.findCoordinator() }.first()
            else -> return null
        }
    }

}