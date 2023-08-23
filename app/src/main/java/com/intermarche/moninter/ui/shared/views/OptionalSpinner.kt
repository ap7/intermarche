package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.graphics.Rect
import android.util.AttributeSet
import android.view.View
import android.widget.AdapterView
import android.widget.AdapterView.OnItemSelectedListener
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.annotation.AttrRes
import androidx.databinding.BindingAdapter
import androidx.databinding.InverseBindingAdapter
import androidx.databinding.InverseBindingListener
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.RequiredField
import com.intermarche.moninter.ui.shared.views.form.FormInputValidator
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import com.intermarche.moninter.utils.tint
import timber.log.Timber

/**
 * A spinner that accepts optional values, and that is compatible with validation and FormTextInputLayouts
 */
class OptionalSpinner @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    @AttrRes defStyleAttr: Int = 0,
    defStyleRes: Int = 0,
) : LinearLayout(context, attrs), FormInputValidator {

    private val errorView: TextView by bindView(R.id.error)
    private val spinner: Spinner by bindView(R.id.spinner)
    private val hintView: TextView by bindView(R.id.hint)

    var hint: String? = null
        set(value) {
            field = value + if (isRequired) "*" else ""
            hintView.wording = field
            contentDescription = context.getString(
                if (isRequired) R.string.optional_spinner_required_content_desc else R.string.optional_spinner_content_desc,
                value,
            )
        }
    var isEmptyAllowed = true
    private var isRequired: Boolean = true
    var validator: Field<in Any> = RequiredField

    var error: String? = null
        set(value) {
            field = value
            errorView.wording = value
            refreshErrorState()
        }

    private val compositeListener = object : OnItemSelectedListener {
        private val listeners = mutableListOf<(Any?, Boolean) -> Unit>()
        private var isFirstTime = true

        override fun onNothingSelected(parent: AdapterView<*>?) {
            listeners.forEach { it.invoke(null, isFirstTime) }
        }

        override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
            refreshHintState()
            val item = spinner.adapter.getItem(position)
            listeners.forEach { it.invoke(item, isFirstTime) }
            isFirstTime = false
        }

        operator fun plusAssign(listener: (Any?, Boolean) -> Unit) {
            listeners += listener
        }
    }

    init {
        orientation = VERTICAL
        View.inflate(context, R.layout.optional_spinner_view, this)

        attrs?.let {
            val styledAttributes = context.obtainStyledAttributes(
                it,
                R.styleable.OptionalSpinner,
                defStyleAttr,
                defStyleRes,
            )
            isRequired = styledAttributes.getBoolean(R.styleable.OptionalSpinner_isRequired, true)
            isEmptyAllowed =
                styledAttributes.getBoolean(R.styleable.OptionalSpinner_isEmptyAllowed, true)
            hint = styledAttributes.getString(R.styleable.OptionalSpinner_android_hint)
            styledAttributes.recycle()
        }
        spinner.onItemSelectedListener = compositeListener
    }

    var withOldValueManagement = true

    var values: List<Pair<Any, String>>? = null
        set(newValues) {
            field = newValues
            val oldSelection = selectedValue
            spinner.adapter = newValues?.let {
                OptionalSpinnerAdapter(context, it, isEmptyAllowed, hint ?: "")
            }
            if (oldSelection != null && newValues != null && withOldValueManagement) {
                spinner.setSelection(newValues.indexOfFirst { it.first == oldSelection })
            }
            newValues.let {
                if (newValues?.size == 1) {
                    spinner.setSelection(1)
                }
            }
        }

    var selectedValue: Any?
        set(value) {
            spinner.apply {
                val indexOfElement = (adapter as? OptionalSpinnerAdapter)?.indexOf(value)
                if (indexOfElement != null) {
                    setSelection(indexOfElement)
                } else {
                    Timber.w("Could not set value $value into spinner that does not have this value in adapter.")
                }
            }
        }
        get() = spinner.selectedItem

    fun addOnValueChangeListener(
        notifyOnFirstTime: Boolean = false,
        listener: (newValue: Any?) -> Unit,
    ) {
        compositeListener += { newValue, isFirstTime ->
            if (!isFirstTime || notifyOnFirstTime) {
                listener(
                    newValue,
                )
            }
        }
    }

    /* ****************************************
     * Graphical management
     * ****************************************/
    private fun refreshErrorState() {
        if (error == null) {
            errorView.visibility = INVISIBLE
            spinner.background.clearColorFilter()
        } else {
            errorView.visibility = View.VISIBLE
            spinner.background = spinner.background.tint(errorView.currentTextColor)
        }
    }

    private fun refreshHintState() {
        if (spinner.selectedItem == null && isEmptyAllowed) {
            hintView.hide(false) // Because hint is shown inside spinner
        } else {
            hintView.show(true)
        }
        spinner.requestLayout() // fix design glitch
    }

    /* ****************************************
     * Validation
     * ****************************************/

    override fun isEmpty(): Boolean = selectedValue == null

    override fun validate(checkIfEmpty: Boolean, hideErrorIfEmpty: Boolean): Boolean {
        val isEmpty = isEmpty()
        if (!checkIfEmpty && isEmpty) return true

        val validationResult = validator.validate(selectedValue, isRequired)
        error = if (validationResult.value || (isEmpty && hideErrorIfEmpty)) {
            null
        } else {
            context.getString(validationResult.message)
        }
        return validationResult.value
    }

    override val view: View
        get() = this

    override fun requestFocus(direction: Int, previouslyFocusedRect: Rect?): Boolean {
        return Rect().let {
            getHitRect(it)
            requestRectangleOnScreen(it, true)
        }
    }
}

/* ****************************************
 * Adapters
 * ****************************************/

@BindingAdapter(value = ["possibleValues"])
fun setPossibleValues(view: OptionalSpinner, possibleValues: List<Pair<Any, String>>?) {
    view.values = possibleValues
}

@BindingAdapter(value = ["possibleValuesRes"])
fun setPossibleValuesRes(view: OptionalSpinner, possibleValues: List<Pair<Any, Int>>?) {
    view.values = possibleValues?.map { Pair(it.first, view.context.getString(it.second)) }
}

@BindingAdapter(value = ["selectedValue", "selectedValueAttrChanged"], requireAll = false)
fun bindSpinnerData(
    view: OptionalSpinner,
    newSelectedValue: Any?,
    changeListener: InverseBindingListener?,
) {
    view.addOnValueChangeListener(true) { changeListener?.onChange() }

    if (newSelectedValue != null) {
        view.selectedValue = newSelectedValue
    }
}

@InverseBindingAdapter(attribute = "selectedValue", event = "selectedValueAttrChanged")
fun captureSelectedValue(view: OptionalSpinner): Any? = view.selectedValue

@BindingAdapter(value = ["withOldValue"])
fun setWithOldValue(view: OptionalSpinner, withOldValue: Boolean) {
    view.withOldValueManagement = withOldValue
}
