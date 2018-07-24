package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
import android.graphics.Rect
import android.view.View
import android.widget.Button
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.collapse
import com.intermarche.moninter.utils.expand
import com.intermarche.moninter.utils.setDrawableRight
import java.lang.ref.WeakReference
import java.util.WeakHashMap

/**
 * Expand or collapse target view on button click.
 * Use it inside XML by simply adding :
 * ```
 *     toggleView="@{refOfMyView}"
 * ```
 * ...where `refOfMyView` is the R.id name of the referenced view in camelCase. In case of doubt, use AndroidStudio
 * completion.
 * As an option, one can add a `toggleExclusionParent` in order to maintain at most 1 element open at a time.
 * Every view sharing the same exclusion parent will use it as a mutex to prevent multiple views to be open
 * simultaneously.
 *
 */
@BindingAdapter("toggleView", "toggleExclusionParent", requireAll = false)
fun addToggleFeature(button: Button, targetView: View, toggleExclusionParent: View?) {

    // Get optional toggle group
    val toggleGroup = toggleExclusionParent?.let { groupsPerParent.getOrPut(it) { ToggleGroup() } }
            ?.apply {
                add(button, targetView)
            }

    button.apply {
        setDrawableRight(if (targetView.visibility == View.VISIBLE) R.drawable.ic_keyboard_arrow_up else R.drawable.ic_keyboard_arrow_down)

        setOnClickListener {
            when (targetView.visibility) {
                View.VISIBLE -> {
                    targetView.collapse { setDrawableRight(R.drawable.ic_keyboard_arrow_down) }
                }
                View.GONE -> {
                    targetView.expand {
                        setDrawableRight(R.drawable.ic_keyboard_arrow_up)
                        val buttonRect = Rect()
                        button.getDrawingRect(buttonRect)
                        val targetRect = Rect()
                        targetView.getDrawingRect(targetRect)
                        targetRect.union(buttonRect)
                        button.requestRectangleOnScreen(targetRect)
                    }
                    toggleGroup?.collapseAllBut(targetView)
                }
            }
        }
    }
}

/**
 * Parent view that will make sure that at most one child is expanded at a time. To a parent we associate a "group" in
 * which at most 1 element is open at a time.
 */
private val groupsPerParent = WeakHashMap<View, ToggleGroup>()

private class ToggleGroup {
    private val views = WeakHashMap<Button, WeakReference<View>>()

    fun add(button: Button, view: View) {
        views[button] = WeakReference(view)
    }

    fun collapseAllBut(view: View) {
        views.mapNotNull { (button, view) -> button to view }
                .filter { it.second !== view && it.second.get()?.isShown ?: false }
                .forEach { (button, view) -> view.get()?.collapse { button.setDrawableRight(R.drawable.ic_keyboard_arrow_down) } }
    }
}