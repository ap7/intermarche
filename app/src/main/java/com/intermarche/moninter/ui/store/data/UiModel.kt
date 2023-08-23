package com.intermarche.moninter.ui.store.data

import androidx.annotation.Keep

@Keep
enum class StoreType(val value: Int) {
    DRIVE(0),
    LOYALTY(1),
    ;

    companion object {
        private val map = values().associateBy(StoreType::value)
        fun fromInt(type: Int) = map[type]
    }
}

object StoreLocatorNavConstant {
    const val EXTRA_STORE = "EXTRA_STORE"
    const val EXTRA_STORE_ID = "EXTRA_STORE_ID"
    const val EXTRA_STORE_TYPE = "storeType"
    const val EXTRA_STORE_LOC_FLOW_TYPE = "flowType"
}
