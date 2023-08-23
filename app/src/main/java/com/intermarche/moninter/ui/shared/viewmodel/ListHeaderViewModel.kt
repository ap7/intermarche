package com.intermarche.moninter.ui.shared.viewmodel

import androidx.annotation.StringRes
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

/**
 * Autobinded list header separator, used in lists
 */
class ListHeaderViewModel(
    @StringRes val title: Int,
    override val layout: Int = R.layout.commons_list_header,
    override val variable: Int = BR.model,
) : AutobindedViewModel
