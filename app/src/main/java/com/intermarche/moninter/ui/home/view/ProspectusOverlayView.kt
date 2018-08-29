package com.intermarche.moninter.ui.home.view


import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import com.intermarche.moninter.R


interface OnCloseButtonListener{
    fun onClick()
}

class ProspectusOverlayView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0) : RelativeLayout(context, attrs)  {

    var onCloseListener: OnCloseButtonListener? = null

    constructor(context: Context, title: String) : this(context) {
        initToolbar(title)
    }

    init {
        View.inflate(context, R.layout.prospectus_overlay, this)
    }

    private fun initToolbar(title: String) {
        findViewById<TextView>(R.id.title).text = title
        findViewById<ImageView>(R.id.prospectus_back).setOnClickListener { onCloseListener?.onClick() }
    }

    fun updatePosition(position: String) {
        findViewById<TextView>(R.id.prospectus_position).text = position
    }
}