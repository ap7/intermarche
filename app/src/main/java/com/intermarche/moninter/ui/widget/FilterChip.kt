package com.intermarche.moninter.ui.widget

import android.content.Context
import android.graphics.drawable.GradientDrawable
import androidx.annotation.ColorRes
import androidx.annotation.Dimension
import android.util.AttributeSet
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.inflate
import com.intermarche.moninter.utils.tint


class FilterChip : LinearLayout {

    constructor(context: Context) : super(context) {
        init()
        onFinishInflate()
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        init()
    }

    constructor(context: Context, attrs: AttributeSet, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {
        init()
    }

    private lateinit var chipText: TextView
    private lateinit var chipDeleteImage: ImageView
    private var chipColor: Int = context.getColorCompat(R.color.filter_brand)
    private var chipStrokeWidth: Int = context.convertDpToPixel(1)

    private fun init() {
        inflate(R.layout.chip_view, true)
    }


    override fun onFinishInflate() {
        chipText = findViewById(R.id.chip_view_text)
        chipDeleteImage = findViewById(R.id.chip_view_delete)
        setBackgroundResource(R.drawable.bg_chip)
        super.onFinishInflate()
    }

    fun setText(text: CharSequence) {
        chipText.wording = text
    }

    fun setChipColor(@ColorRes color: Int) {
        chipColor = context.getColorCompat(color)
        (background as GradientDrawable).apply {
            setStroke(chipStrokeWidth, chipColor)
        }
        chipDeleteImage.drawable?.tint(chipColor)
    }

    fun setStrokeWidth(@Dimension width: Int) {
        (background as GradientDrawable).apply {
            chipStrokeWidth = width
            setStroke(width, chipColor)
        }
    }

    fun setMaxTextViewWidth(@Dimension width: Int) {
        chipText.maxWidth = width
    }

    fun setOnDeleteClicked(onClick: () -> Unit) {
        chipDeleteImage.setOnClickListener { onClick() }
    }
}
