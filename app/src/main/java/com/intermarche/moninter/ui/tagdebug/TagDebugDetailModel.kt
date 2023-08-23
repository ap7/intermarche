package com.intermarche.moninter.ui.tagdebug

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class TagDebugDetailModel(
    val tagKeyValue: String,
    override val layout: Int = R.layout.item_tag_debug_detail,
    override val variable: Int = BR.model,
) : AutobindedViewModel
