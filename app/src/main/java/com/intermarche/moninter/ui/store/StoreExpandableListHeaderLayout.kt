package com.intermarche.moninter.ui.store

import android.content.Context
import android.util.AttributeSet
import android.widget.ImageView
import android.widget.LinearLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.bindView

class StoreExpandableListHeaderLayout(context: Context?, attrs: AttributeSet? = null) : LinearLayout(context, attrs) {

    private val icon by bindView<ImageView>(R.id.store_expandable_list_header_icon)
    private val title by bindView<ImageView>(R.id.store_expandable_list_header_title)
    private val groupIndicator by bindView<ImageView>(R.id.store_expandable_list_header_group_indicator)

//    var onHeaderClickListener: OnHeaderClickListener? = null

    private var isExpanded: Boolean = false

    set(value) {
        field = value
        if (value){
            groupIndicator.setImageResource(R.drawable.ic_keyboard_arrow_up)
        } else
            groupIndicator.setImageResource(R.drawable.ic_keyboard_arrow_down)
    }

//
//    interface OnHeaderClickListener{
//        fun onHeaderClick(isExpand: Boolean)
//    }
}