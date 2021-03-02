package com.intermarche.moninter.ui.widget

import android.content.Context
import android.os.Build
import androidx.constraintlayout.widget.ConstraintLayout
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.TooltipCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView
import com.intermarche.moninter.utils.go

class HighlightFeatureView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0)
    : ConstraintLayout(context, attrs, defStyleAttr), View.OnClickListener {

    private var listener: HighlightFeatureListener? = null
    private val textHighlight: TextView

    init {
        LayoutInflater.from(context).inflate(R.layout.view_highlight_feature, this, true)

        textHighlight = findViewById(R.id.textHighlight)

        setOnClickListener(this)
        attrs?.let {
            val attributes = context.obtainStyledAttributes(it, R.styleable.HighlightFeature)
            attributes.getString(R.styleable.HighlightFeature_nameFeature)?.let { value ->
                updateText(value)
            }
            updateOrientationArrow(OrientationArrowFeature.values()[attributes.getInt(R.styleable.HighlightFeature_orientationArrowFeature, 0)])
            attributes.recycle()
        }
    }

    override fun onClick(v: View?) {
        go(true)
        listener?.onHighlightClicked()
    }

    fun updateListener(newListener: HighlightFeatureListener) {
        listener = newListener
    }

    private fun updateText(value: String) {
        textHighlight.text = value
    }

    fun updateText(resId: Int) {
        updateText(context.getString(resId))
    }

    private fun updateOrientationArrow(orientation: OrientationArrowFeature) {
        findViewById<ImageView>(orientation.refId)?.visibility = View.VISIBLE
    }

}

interface HighlightFeatureListener {
    fun onHighlightClicked()
}

enum class OrientationArrowFeature(val refId: Int) {
    TOP_LEFT(R.id.arrow_top_left),
    TOP_RIGHT(R.id.arrow_top_right),
    LEFT(R.id.arrow_left),
    RIGHT(R.id.arrow_right),
    BOTTOM_LEFT(R.id.arrow_bottom_left),
    BOTTOM_RIGHT(R.id.arrow_bottom_right),
    TOP_CENTER(R.id.arrow_top_center),
    BOTTOM_CENTER(R.id.arrow_bottom_center)
}
