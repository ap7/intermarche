package com.intermarche.moninter.ui.tagdebug

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

// TAG: pair<date, pair<name, values>>
class TagDebugModel(
    val tag: Pair<String, Pair<String, List<String>>>,
    val tagDebugClickListener: TagDebugClickListener,
    override val layout: Int = R.layout.item_tag_debug,
    override val variable: Int = BR.model,
) : AutobindedViewModel {

    fun getTitle(): String = tag.second.first
    fun getSubtitle(): String =
        if (tag.second.second.size == 1) tag.second.second[0] else "contains ${tag.second.second.size} params"

    fun getDetails(): String = tag.first

    fun showDetails() {
        tagDebugClickListener.onClick(tag.second)
    }

    interface TagDebugClickListener {
        fun onClick(tagValue: Pair<String, List<String>>)
    }
}
