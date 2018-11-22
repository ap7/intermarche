package com.intermarche.moninter.ui.feedback

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.FrameLayout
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
            val fab = view.findCoordinator()?.addView(R.layout.feedback_fab)
                    ?: view.findFrameLayout()?.addView(R.layout.feedback_fab, FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply { gravity = Gravity.BOTTOM or Gravity.END })
                    ?: return@canShowMessageCenter

            if (canShow) {
                fab.setOnClickListener {
                    Apptentive.showMessageCenter(it.context)
                }
            } else {
                Timber.i("Apptentive decided that the message center can't be shown ! Showing surveyMonkey instead.")
                fab.setOnClickListener { view ->
                    view.context.let { context ->
                        context.startActivity(FeedbackActivity.createIntent(context))
                    }
                }
            }
        }
    }
}

private fun View.findCoordinator(): CoordinatorLayout? {
    return when (this) {
        is CoordinatorLayout -> this
        is ViewGroup -> children.mapNotNull { it.findCoordinator() }.firstOrNull()
        else -> return null
    }
}

private fun View.findFrameLayout(): FrameLayout? {
    return when (this) {
        is FrameLayout -> this
        is ViewGroup -> children.mapNotNull { it.findFrameLayout() }.firstOrNull()
        else -> return null
    }
}
