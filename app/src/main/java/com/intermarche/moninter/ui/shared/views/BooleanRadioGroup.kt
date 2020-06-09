package com.intermarche.moninter.ui.shared.views

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout
import androidx.core.widget.TextViewCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.BindingMethod
import androidx.databinding.BindingMethods
import androidx.databinding.InverseBindingListener
import androidx.databinding.InverseBindingMethod
import androidx.databinding.InverseBindingMethods
import com.intermarche.moninter.R
import com.intermarche.moninter.R.styleable
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.DelegatedField
import com.intermarche.moninter.ui.shared.views.form.FormInputValidator
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.show
import kotlinx.android.synthetic.main.view_boolean_radio_group.view.*
import kotlinx.android.synthetic.main.view_boolean_radio_group.view.error as errorView
import kotlinx.android.synthetic.main.view_boolean_radio_group.view.title as titleView


@BindingMethods(
        BindingMethod(type = BooleanRadioGroup::class, attribute = "value", method = "setValue"),
        BindingMethod(type = BooleanRadioGroup::class, attribute = "label", method = "setLabel")
)
@InverseBindingMethods(InverseBindingMethod(type = BooleanRadioGroup::class, attribute = "value", method = "getValue"))
class BooleanRadioGroup @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : LinearLayout(context, attrs, defStyleAttr), FormInputValidator {

    private val listeners = mutableListOf<(Boolean?) -> Unit>()

    init {
        orientation = VERTICAL
        inflate(context, R.layout.view_boolean_radio_group, this)

        attrs?.let {
            val attributes = context.obtainStyledAttributes(it, R.styleable.BooleanRadioGroup)

            label = attributes.getString(styleable.BooleanRadioGroup_label)

            val titleTextAppearance = attributes.getResourceId(R.styleable.BooleanRadioGroup_titleTextAppearance, -1)
            if (titleTextAppearance != -1) {
                TextViewCompat.setTextAppearance(titleView, titleTextAppearance)
            }

            val errorTextAppearance = attributes.getResourceId(R.styleable.BooleanRadioGroup_errorTextAppearance, -1)
            if (errorTextAppearance != -1) {
                TextViewCompat.setTextAppearance(errorView, errorTextAppearance)
            }

            attributes.recycle()
        }

        radio_group.setOnCheckedChangeListener { _, checkedId ->
            val currentValue = checkedId.toBooleanValue()
            listeners.forEach { it(currentValue) }
        }
    }

    var label: String? = null
        set(value) {
            field = value
            if (value.isNullOrBlank()) {
                titleView.hide()
            } else {
                titleView.show()
                titleView.wording = value
            }
        }

    var value: Boolean?
        get() =
            radio_group.checkedRadioButtonId.toBooleanValue()
        set(value) {
            when (value) {
                true -> yes.isChecked = true
                false -> no.isChecked = true
            }
        }

    private fun Int.toBooleanValue(): Boolean? {
        return when (this) {
            R.id.yes -> true
            R.id.no -> false
            else -> null
        }
    }


    fun addOnOptionChangeListener(listener: (Boolean?) -> Unit) {
        listeners.add(listener)
    }

    override fun isEmpty(): Boolean {
        return radio_group.checkedRadioButtonId == -1
    }

    var validator: Field<Boolean?> = DelegatedField { Either(it != null, R.string.signup_error_field_required) }

    override fun validate(checkIfEmpty: Boolean): Boolean {
        if (!checkIfEmpty && value == null) {
            return true
        }
        validator.validate(value, true).let { (success, error) ->
            if (success) {
                errorView.wording = null
                errorView.hide()
            } else {
                errorView.setText(error)
                errorView.show()
            }
            return success
        }
    }

    override fun setEnabled(enabled: Boolean) {
        super.setEnabled(enabled)
        if (!enabled) {
            errorView.hide()
        }
    }

    override val view: View
        get() = this

}

@BindingAdapter("valueAttrChanged")
fun attachValueChangedEvent(view: BooleanRadioGroup, event: InverseBindingListener?) {
    event?.let { l ->
        view.addOnOptionChangeListener { l.onChange() }
    }
}
