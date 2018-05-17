package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ScrollView
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.account.Account
import com.intermarche.moninter.ui.checkout.UiPaymentOption
import com.intermarche.moninter.ui.utils.RoundRectDrawable
import com.intermarche.moninter.ui.utils.toColorStateList
import com.intermarche.moninter.utils.addView
import com.intermarche.moninter.utils.clear
import com.intermarche.moninter.utils.locationOnScreen
import com.intermarche.moninter.utils.set
import com.intermarche.moninter.utils.setDrawableRight
import com.intermarche.moninter.utils.use
import java.util.concurrent.CopyOnWriteArrayList


class OptionsTextView(context: Context, attrs: AttributeSet? = null) : EditText(context, attrs) {

    private val onOptionChangeListeners = CopyOnWriteArrayList<(optionsTextView: OptionsTextView, value: Any?) -> Unit>()
    private val onClickListenerWrapper = OnClickListenerWrapper { showMenu() }.also { super.setOnClickListener(it) }
    var options: MenuAdapter<Any> = EmptyOptionsAdapter()

    var selectedOption: Any? = null

    init {
        isFocusableInTouchMode = false
        context.obtainStyledAttributes(attrs, intArrayOf(android.R.attr.focusable)).use {
            isFocusable = getBoolean(0, true)
        }
        showCompoundArrow()
    }

    fun selectOption(value: Any?) {
        selectedOption = value
        value?.let {
            options.items.firstOrNull { it.value == value }?.let { option ->
                text.set(option.label)
            } ?: throw IllegalArgumentException()
        } ?: clear()
    }

    private fun showMenu() {
        showPopupMenu(options) { onOptionSelected(it) }
    }

    private fun onOptionSelected(option: MenuOption<Any>) {
        selectedOption = option.value
        text.set(option.label)
        onOptionChangeListeners.forEach { it.invoke(this, selectedOption) }
    }

    override fun setOnClickListener(listener: OnClickListener) {
        onClickListenerWrapper.listener = listener
    }

    fun addOnOptionChangeListener(listener: (optionsTextView: OptionsTextView, value: Any?) -> Unit) {
        if (!onOptionChangeListeners.contains(listener)) onOptionChangeListeners += listener
    }

    fun removeOnOptionChangeListener(listener: (optionsTextView: OptionsTextView, value: Any?) -> Unit) {
        onOptionChangeListeners -= listener
    }

    private fun showCompoundArrow() {
        setDrawableRight(R.drawable.ic_keyboard_arrow_down)
    }
}

fun genderOptionsAdapter(items: List<Account.Gender>): MenuAdapter<Any> = ArrayOptionsAdapter(items.map { MenuOption(it.label, it) })
fun countryOptionsAdapter(items: List<Account.Country>): MenuAdapter<Any> = ArrayOptionsAdapter(items.map { MenuOption(it.label, it) })
fun paymentOptionsAdapter(items: List<UiPaymentOption>): MenuAdapter<Any> = ArrayOptionsAdapter(items.map { MenuOption(it.label, it) })


private fun <T> View.showPopupMenu(menuAdapter: MenuAdapter<T>, onMenuItemClickListener: (MenuOption<T>) -> Unit) {
    val anchorView = this
    val location = locationOnScreen
    val resources = context.resources

    PopupWindow(context).apply {
        width = ViewGroup.LayoutParams.WRAP_CONTENT
        height = ViewGroup.LayoutParams.WRAP_CONTENT
        setBackgroundDrawable(RoundRectDrawable(Color.WHITE.toColorStateList(), resources.getDimension(R.dimen.corner_radius)))
        elevation = resources.getDimension(R.dimen.menu_elevation)
        isClippingEnabled = false
        isFocusable = true
        isOutsideTouchable = true
        context.createContentView(menuAdapter) { item ->
            dismiss()
            onMenuItemClickListener(item)
        }.let {
            it.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    it.viewTreeObserver.removeOnGlobalLayoutListener(this)
                    isClippingEnabled = true

                    update(location.x + anchorView.width - it.width,
                           location.y + anchorView.height / 2 - it.width / 2,
                           width,
                           height)
                }
            })
            contentView = it
        }
    }.showAtLocation(anchorView, Gravity.NO_GRAVITY, 0, 0)
}

private fun <T> Context.createContentView(menuAdapter: MenuAdapter<T>, onMenuItemClickListener: (MenuOption<T>) -> Unit): View {
    return ScrollView(this).also { scrollView ->
        scrollView.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        LinearLayout(this).also {
            it.orientation = LinearLayout.VERTICAL
            it.layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            menuAdapter.items.forEach { item ->
                (it.addView(R.layout.options_list_item) as TextView).apply {
                    text = item.label
                    setOnClickListener { onMenuItemClickListener(item) }
                }
            }
        }.let { scrollView.addView(it) }
    }
}

