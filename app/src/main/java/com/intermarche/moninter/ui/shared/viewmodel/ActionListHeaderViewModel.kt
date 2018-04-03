package com.intermarche.moninter.ui.shared.viewmodel

import android.support.annotation.DrawableRes
import android.support.annotation.StringRes
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

/**
 * List header with onClick capabilities
 */
class ActionListHeaderViewModel(@StringRes val title: Int, @DrawableRes val drawableRes: Int, val onClick: () -> Unit,
                                override val layout: Int = R.layout.commons_list_header_with_action, override val variable: Int = BR.model) : AutobindedViewModel