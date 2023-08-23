package com.intermarche.moninter.ui.productList

import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel

class ErrorStateProductListViewModel(
    override val layout: Int = R.layout.view_paging_adapter_error_message,
    override val variable: Int = BR.model,
    val onErrorAction: () -> Unit,
    val errorMessage: String? = null,
) : AutobindedViewModel
