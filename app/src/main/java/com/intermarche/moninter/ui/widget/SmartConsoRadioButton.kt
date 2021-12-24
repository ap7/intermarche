package com.intermarche.moninter.ui.widget

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.RadioButton
import androidx.core.content.ContextCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.convertDpToPixel

class SmartConsoRadioButton @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : FrameLayout(context, attrs, defStyleAttr) {

    private val background: View
    private val radioButton: RadioButton
    private val image: ImageView

    var listener: OnSmartConsoRadioButtonChecked? = null
    var excludesOthers = true
    var exclusionGroup: Int = 0

    private var defaultColorTint = ContextCompat.getColor(context, R.color.grey_border)
    private var defaultSelectedColorTint = ContextCompat.getColor(context, R.color.filter_group)
    private var defaultUnselectedColorTint =
        ContextCompat.getColor(context, android.R.color.transparent)

    init {
        LayoutInflater.from(context)
            .inflate(R.layout.smartconso_preferences_filter_radio_button, this, true)

        background = findViewById(R.id.tile_background)
        radioButton = findViewById(R.id.radio_button_questions_type_answered)
        image = findViewById(R.id.image_left)

        val attributes = context.obtainStyledAttributes(attrs, R.styleable.SmartConsoRadioButton)
        if (attributes.hasValue(R.styleable.SmartConsoRadioButton_radioLabel)) {
            radioButton.text = attributes.getString(R.styleable.SmartConsoRadioButton_radioLabel)
        }
        if (attributes.hasValue(R.styleable.SmartConsoRadioButton_radioLogo)) {
            image.setImageDrawable(attributes.getDrawable(R.styleable.SmartConsoRadioButton_radioLogo))
        }
        if (attributes.hasValue(R.styleable.SmartConsoRadioButton_radioCheck)) {
            radioButton.isChecked =
                attributes.getBoolean(R.styleable.SmartConsoRadioButton_radioCheck, false)
        }
        attributes.recycle()

        radioButton.setOnCheckedChangeListener { _, checked ->
            listener?.onCheckChanged(this)
            if (checked) {
                setBackgroundStroke(defaultSelectedColorTint)
            } else {
                setBackgroundStroke(defaultUnselectedColorTint)
            }
        }
        setBackgroundStroke(defaultUnselectedColorTint)
        setTint()
    }

    fun setTint(colorAsString: String) {
        defaultColorTint = Color.parseColor(colorAsString)
        defaultSelectedColorTint = Color.parseColor(colorAsString)
        setTint()
    }

    private fun setTint() {
        val colorStateList = ColorStateList(
            arrayOf(intArrayOf(android.R.attr.state_enabled)),
            intArrayOf(defaultSelectedColorTint)
        )
        val backgroundImage = image.background
        if (backgroundImage is GradientDrawable) {
            backgroundImage.setColor(defaultColorTint)
        }
        radioButton.buttonTintList = colorStateList
        setBackgroundStroke(defaultUnselectedColorTint)
    }

    fun setBackgroundStroke(color: Int) {
        val gradientDrawable = ContextCompat.getDrawable(context, R.drawable.smartconso_filter_tile)
        if (gradientDrawable is GradientDrawable) {
            gradientDrawable.setStroke(context.convertDpToPixel(2), color)
        }
        background.background = gradientDrawable
    }

    fun setExclusionPolitic(excludes: Boolean, group: Int) {
        excludesOthers = excludes
        exclusionGroup = group
    }

    fun setRadioLabel(value: String) {
        radioButton.text = value
    }

    fun unCheckButton() {
        radioButton.isChecked = false
    }

    fun checkButton() {
        radioButton.isChecked = true
    }

    fun isButtonChecked() = radioButton.isChecked

    fun setRadioCheck(boolean: Boolean) {
        radioButton.isChecked = boolean
    }
}
