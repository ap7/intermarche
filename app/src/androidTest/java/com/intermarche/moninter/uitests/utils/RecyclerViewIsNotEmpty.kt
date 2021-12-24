package com.intermarche.moninter.uitests.utils

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import org.hamcrest.BaseMatcher
import org.hamcrest.Description

class RecyclerViewIsNotEmpty() : BaseMatcher<View>() {
    override fun describeTo(description: Description?) {
        description?.appendText("is not empty")
    }

    override fun matches(item: Any?): Boolean {
        return if (item is RecyclerView) {
            item?.adapter?.itemCount ?: -1 > 0
        } else {
            false
        }
    }
}
