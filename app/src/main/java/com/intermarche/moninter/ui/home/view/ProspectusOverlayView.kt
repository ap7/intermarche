package com.intermarche.moninter.ui.home.view

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.tint

interface OnClickListener {
    fun onClose()
    fun onGridChoosen()
}

class ProspectusOverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : RelativeLayout(context, attrs) {

    var onClickListener: com.intermarche.moninter.ui.home.view.OnClickListener? = null

    init {
        View.inflate(context, R.layout.prospectus_overlay, this)
        initHeader()
    }

    private fun initHeader() {
        findViewById<ImageView>(R.id.prospectus_back).setOnClickListener { onClickListener?.onClose() }
        findViewById<ImageView>(R.id.prospectus_grid).setOnClickListener { onClickListener?.onGridChoosen() }
        findViewById<ImageView>(R.id.prospectus_single_page).drawable.tint(context.getColorCompat(R.color.red_promo))
    }

    fun updatePosition(position: String) {
        findViewById<TextView>(R.id.prospectus_position).wording = position
    }
}
