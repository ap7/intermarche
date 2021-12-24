package com.intermarche.moninter.uitests.utils

import android.view.View
import android.widget.LinearLayout
import androidx.annotation.IdRes
import org.hamcrest.Description
import org.hamcrest.Matcher
import org.hamcrest.TypeSafeMatcher

private const val NO_VIEW_ID: Int = -1

fun atPositionOnFixedList(
    @IdRes listId: Int,
    position: Int,
    @IdRes targetViewId: Int = NO_VIEW_ID
): Matcher<View> {
    return object : TypeSafeMatcher<View>() {
        override fun describeTo(description: Description) {
            description.appendText("not found in list with id $listId at position $position")
        }

        override fun matchesSafely(view: View): Boolean {
            val listView: View? = view.rootView.findViewById(listId)
            if (listView is LinearLayout) {
                val childView: View? = listView.getChildAt(position)

                return if (targetViewId == NO_VIEW_ID) {
                    view == childView
                } else {
                    val targetView: View? = childView?.findViewById(targetViewId)
                    view == targetView
                }
            } else {
                return false
            }
        }
    }
}
