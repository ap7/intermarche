package com.intermarche.moninter.ui.shared.views

import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.LinearLayout
import android.widget.RadioButton
import androidx.core.widget.TextViewCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.BindingMethod
import androidx.databinding.BindingMethods
import androidx.databinding.InverseBindingListener
import androidx.databinding.InverseBindingMethod
import androidx.databinding.InverseBindingMethods
import com.intermarche.moninter.R
import com.intermarche.moninter.R.styleable
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.ui.shared.views.form.Field
import com.intermarche.moninter.ui.shared.views.form.Field.DelegatedField
import com.intermarche.moninter.ui.shared.views.form.FormInputValidator
import com.intermarche.moninter.ui.utils.databinding.isFullyVisible
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.Either
import com.intermarche.moninter.utils.hide
import com.intermarche.moninter.utils.injector
import com.intermarche.moninter.utils.show
import javax.inject.Inject
import kotlinx.android.synthetic.main.view_boolean_radio_group.view.*
import kotlinx.android.synthetic.main.view_boolean_radio_group.view.error as errorView
import kotlinx.android.synthetic.main.view_boolean_radio_group.view.title as titleView

@BindingMethods(
    BindingMethod(type = BooleanRadioGroup::class, attribute = "value", method = "setValue"),
    BindingMethod(type = BooleanRadioGroup::class, attribute = "label", method = "setLabel")
)
@InverseBindingMethods(
    InverseBindingMethod(
        type = BooleanRadioGroup::class,
        attribute = "value",
        method = "getValue"
    )
)
class BooleanRadioGroup @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr), FormInputValidator {

    companion object {
        val yesIds = listOf(
            R.id.yes,
            R.id.full_form_optin_email_yes,
            R.id.full_form_optin_mail_yes,
            R.id.full_form_optin_sms_yes,
            R.id.full_form_optin_email_partner_yes,
            R.id.full_form_optin_sms_partner_yes,
            R.id.full_form_optin_groupement_yes,
            R.id.full_form_optin_share_details_yes
        )
        val noIds = listOf(
            R.id.no,
            R.id.full_form_optin_email_no,
            R.id.full_form_optin_mail_no,
            R.id.full_form_optin_sms_no,
            R.id.full_form_optin_email_partner_no,
            R.id.full_form_optin_sms_partner_no,
            R.id.full_form_optin_groupement_no,
            R.id.full_form_optin_share_details_no
        )
    }

    @Inject
    lateinit var tagManager: TagManager

    var gaName: String? = null

    private val listeners = mutableListOf<(Boolean?) -> Unit>()

    private lateinit var yesRadioButton: RadioButton
    private lateinit var noRadioButton: RadioButton

    init {
        if (!::tagManager.isInitialized) {
            if (context is Activity) {
                context.injector.appComponent().inject(this)
            }
        }
        orientation = VERTICAL
        inflate(context, R.layout.view_boolean_radio_group, this)

        yesRadioButton = findViewById(R.id.yes)
        noRadioButton = findViewById(R.id.no)

        attrs?.let {
            val attributes = context.obtainStyledAttributes(it, R.styleable.BooleanRadioGroup)

            label = attributes.getString(styleable.BooleanRadioGroup_label)
            gaName = attributes.getString(styleable.BooleanRadioGroup_gaName)

            val titleTextAppearance =
                attributes.getResourceId(R.styleable.BooleanRadioGroup_titleTextAppearance, -1)
            if (titleTextAppearance != -1) {
                TextViewCompat.setTextAppearance(titleView, titleTextAppearance)
            }

            val errorTextAppearance =
                attributes.getResourceId(R.styleable.BooleanRadioGroup_errorTextAppearance, -1)
            if (errorTextAppearance != -1) {
                TextViewCompat.setTextAppearance(errorView, errorTextAppearance)
            }

            val yesId = attributes.getResourceId(R.styleable.BooleanRadioGroup_yesId, -1)
            if (yesId != -1) {
                yesRadioButton.id = yesId
            }

            val noId = attributes.getResourceId(R.styleable.BooleanRadioGroup_noId, -1)
            if (noId != -1) {
                noRadioButton.id = noId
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
                true -> yesRadioButton.isChecked = true
                false -> noRadioButton.isChecked = true
                null -> Unit
            }
            gaName?.let { name ->
                if (this.isFullyVisible()) {
                    value?.let {
                        tagManager.tagEvent(appellant = name, eventLabel = it.toFr())
                    }
                }
            }
        }

    private fun Int.toBooleanValue(): Boolean? {
        return when {
            yesIds.contains(this) -> true
            noIds.contains(this) -> false
            else -> null
        }
    }

    fun addOnOptionChangeListener(listener: (Boolean?) -> Unit) {
        listeners.add(listener)
    }

    override fun isEmpty(): Boolean {
        return radio_group.checkedRadioButtonId == -1
    }

    var validator: Field<Boolean?> =
        DelegatedField { Either(it != null, R.string.signup_error_field_required) }

    override fun validate(checkIfEmpty: Boolean, hideErrorIfEmpty: Boolean): Boolean {
        val isEmpty = value == null
        if (!checkIfEmpty && isEmpty) {
            return true
        }
        validator.validate(value, true).let { (success, error) ->
            if (success || (hideErrorIfEmpty && isEmpty)) {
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
