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

    fun setOnDeleteClicked(onClick: () -> Unit) {
        chipDeleteImage.setOnClickListener { onClick() }
    }
}
