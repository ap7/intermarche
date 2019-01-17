package com.intermarche.moninter.ui.utils.databinding

import android.graphics.drawable.Drawable
import android.view.MenuItem
import android.view.MenuItem.OnMenuItemClickListener
import android.view.View.OnClickListener
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.appcompat.widget.Toolbar
import androidx.databinding.BindingAdapter

@BindingAdapter("titleRes")
fun setTitle(toolbar: Toolbar, @StringRes titleRes: Int) {
    toolbar.setTitle(titleRes)
}

@BindingAdapter("navigationIconId", "navigationIcon", "navigationListener", requireAll = false)
fun setNavigationIconAndListener(toolbar: Toolbar, @DrawableRes navigationIconId: Int?, navigationIcon: Drawable?, navigationListener: OnClickListener?) {
    toolbar.apply {
        navigationIconId?.let { setNavigationIcon(it) } ?: navigationIcon?.let { setNavigationIcon(it) }
        setNavigationOnClickListener(navigationListener)
    }
}

@BindingAdapter("menuBinding")
fun setMenuValues(toolbar: Toolbar, menuBinding: List<NavigationMenuBinding>) {
    toolbar.apply {
        menu.clear()
        menuBinding.forEach {
            menu.add(it.titleRes)
                    .setEnabled(it.isEnabled)
                    .setOnMenuItemClickListener(it.listener)
                    .setShowAsAction(it.isActionMenu)
        }
    }
}

data class NavigationMenuBinding(val titleRes: Int,
                                 val isEnabled: Boolean,
                                 val listener: OnMenuItemClickListener,
                                 val isActionMenu: Int = MenuItem.SHOW_AS_ACTION_ALWAYS
)
