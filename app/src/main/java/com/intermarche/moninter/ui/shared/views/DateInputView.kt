package com.intermarche.moninter.ui.shared.views

import android.app.DatePickerDialog
import android.app.DatePickerDialog.OnDateSetListener
import android.content.Context
import android.os.Build
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.View.OnClickListener
import android.view.autofill.AutofillValue
import android.widget.DatePicker
import androidx.annotation.AttrRes
import androidx.databinding.BindingAdapter
import androidx.databinding.BindingMethod
import androidx.databinding.BindingMethods
import androidx.databinding.InverseBindingListener
import androidx.databinding.InverseBindingMethod
import androidx.databinding.InverseBindingMethods
import com.google.android.material.textfield.TextInputLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.R.style
import com.intermarche.moninter.databinding.ViewDatePickerBinding
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.DelegatedField
import com.intermarche.moninter.ui.shared.views.form.FormInputValidator
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.DateFormatter
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.ZONE_ID_PARIS
import com.intermarche.moninter.utils.hideKeyboard
import com.intermarche.moninter.utils.setDrawableRight
import com.intermarche.moninter.utils.toEpochMilli
import org.threeten.bp.Instant
import org.threeten.bp.LocalDate

@BindingMethods(
    BindingMethod(type = DateInputView::class, attribute = "minDate", method = "setMinDate"),
    BindingMethod(type = DateInputView::class, attribute = "maxDate", method = "setMaxDate"),
    BindingMethod(type = DateInputView::class, attribute = "date", method = "setDate")
)
@InverseBindingMethods(
    InverseBindingMethod(type = DateInputView::class, attribute = "date", method = "getDate")
)
class DateInputView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    @AttrRes defStyleAttr: Int = 0
) : TextInputLayout(context, attrs, defStyleAttr),
    FormInputValidator,
    OnClickListener,
    OnDateSetListener {

    interface Listener {
        fun onDateChanged(date: LocalDate?)
    }

    var onDateChanged: ((LocalDate?) -> Unit)? = null

    val binding: ViewDatePickerBinding

    var date: LocalDate? = null
        set(value) {
            field = value
            if (value == null) {
                binding.dateTextField.wording = null
            } else {
                binding.dateTextField.setText(DateFormatter.format(value))
            }
            onDateChanged?.invoke(date)
        }

    var minDate: LocalDate? = null

    var maxDate: LocalDate? = null

    var isRequired: Boolean = false
        set(value) {
            field = value
            refreshHint()
        }

    private var localHint: CharSequence? = null
        set(value) {
            field = value
            refreshHint()
        }

    private fun refreshHint() {
        hint = if (isRequired) {
            "$localHint*"
        } else {
            localHint
        }
    }

    init {
        binding = ViewDatePickerBinding.inflate(LayoutInflater.from(context), this)
        inflate(context, R.layout.view_date_picker, this)

        attrs?.let {
            val attributes = context.obtainStyledAttributes(it, R.styleable.DateInputView)

            localHint = attributes.getText(R.styleable.DateInputView_hint)

            val calendarView = attributes.getResourceId(
                R.styleable.DateInputView_calendarDrawable,
                R.drawable.ic_calendar
            )
            binding.dateTextField.setDrawableRight(calendarView)

            isRequired = attributes.getBoolean(R.styleable.DateInputView_isRequired, false)

            attributes.recycle()
        }

        binding.dateTextField.isFocusable = true
        binding.dateTextField.isFocusableInTouchMode = false

        binding.dateTextField.setOnClickListener(this)
        setOnClickListener(this)

        setOnFocusChangeListener { view, hasFocus ->
            if (hasFocus) {
                binding.dateTextField.requestFocus()
                onClick(view)
            }
        }
    }

    override fun onClick(v: View) {
        post { hideKeyboard() }
        post { showDatePicker() }
    }

    private var dialog: DatePickerDialog? = null

    private fun showDatePicker() {
        if (dialog?.isShowing == true) {
            return
        }

        val date = this.date ?: LocalDate.now()

        dialog = DatePickerDialog(
            context,
            style.custom_datepicker_spinner_style,
            this,
            date.year,
            date.monthValue.minus(1),
            date.dayOfMonth
        ).apply {
            localHint?.let { setTitle(it) }
            maxDate?.let { datePicker.maxDate = it.toEpochMilli() }
            minDate?.let { datePicker.minDate = it.toEpochMilli() }
            show()
        }
    }

    override fun onDateSet(view: DatePicker, year: Int, month: Int, dayOfMonth: Int) {
        date = LocalDate.of(year, month + 1, dayOfMonth)
        this.error = null
    }

    var validator: Field<LocalDate> = DelegatedField {
        when {
            it == null -> Either(!isRequired, R.string.signup_error_field_required)
            maxDate == null && minDate == null -> Either.OK
            minDate != null && it < minDate -> Either(false, R.string.common_error_invalid_date)
            maxDate != null && it > maxDate -> Either(false, R.string.common_error_invalid_date)
            else -> Either.OK
        }
    }

    override fun isEmpty(): Boolean = date == null

    override fun validate(checkIfEmpty: Boolean, hideErrorIfEmpty: Boolean): Boolean {
        val isEmpty = date == null
        if (!checkIfEmpty && isEmpty) {
            return true
        }
        val (isValid, message) = validator.validate(date, isRequired)
        this.error =
            if (isValid || (isEmpty && hideErrorIfEmpty)) null else context.getString(message)
        return isValid
    }

    override val view: View
        get() = this

    override fun getAutofillType(): Int = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        View.AUTOFILL_TYPE_DATE
    } else {
        0
    }

    override fun getAutofillValue() = date?.let {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            AutofillValue.forDate(it.toEpochMilli())
        } else {
            null
        }
    }

    override fun autofill(value: AutofillValue) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && value.isDate) {
            kotlin.runCatching {
                date = Instant.ofEpochMilli(value.dateValue)
                    .atZone(ZONE_ID_PARIS)
                    .toLocalDate()
            }
        }
    }
}

@BindingAdapter("dateAttrChanged")
fun addDateChangedEvent(view: DateInputView, listener: InverseBindingListener) {
    view.onDateChanged = { listener.onChange() }
}
