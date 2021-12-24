package com.intermarche.moninter.ui.product

import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField

class FlashSaleViewModel(
    var isFlashSale: ObservableBoolean = ObservableBoolean(false),
    val flashSaleChronoText: ObservableField<String> = ObservableField<String>(),
    val flashSaleStockText: ObservableField<String> = ObservableField<String>(),
    val isInCell: Boolean = false
)
