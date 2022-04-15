package com.intermarche.moninter.ui.mkpSellerInfo

import com.intermarche.moninter.domain.mkpSellerInfo.MkpSellerInfo

data class MkpSellerInfoState(
    val isLoading: Boolean = false,
    val mkpSellerInfo: MkpSellerInfo? = null,
    val error: Int? = null
)
