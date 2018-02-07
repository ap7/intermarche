package com.intermarche.moninter.ui.utils.databinding

import android.databinding.BindingAdapter
import android.view.View

/**
 * Databinding extension method to avoid using this kind of code inside the XML :
 * ```
 *     android:visibility="@{model.isShown ? View.VISIBLE : View.GONE}"
 * ```
 * Though this notation is valid, it is discouraged to have java code inside the XML, and it's better that the view
 * shall have no reference to the java variables. Then it's easier to have a simple `boolean` set to toggle the
 * visibility of the view, and more readable inside the unit tests of the viewModel.
 */
@BindingAdapter("visible")
fun setVisible(view: View, visible: Boolean) {
    view.visibility = if (visible) View.VISIBLE else View.GONE
}
