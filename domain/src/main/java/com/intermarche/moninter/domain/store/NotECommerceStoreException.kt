package com.intermarche.moninter.domain.store

import androidx.annotation.Keep

@Keep
object NotECommerceStoreException : Exception("This store is not an ECommerce store")
