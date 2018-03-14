package com.intermarche.moninter.ui.shared.viewmodel

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.R.drawable
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

/**
 * Autobinded empty state View Model. Displays an empty state (image, title, explanations).
 */
class EmptyStateViewModel(val titleRes: Int,
                          val imageRes: Int? = drawable.img_warning,
                          val infoRes: Int? = null,
                          val actionRes: Int? = null,
                          val action: (() -> Unit)? = null,
                          override val layout: Int = R.layout.commons_empty_state,
                          override val variable: Int = BR.model) : AutobindedViewModel

