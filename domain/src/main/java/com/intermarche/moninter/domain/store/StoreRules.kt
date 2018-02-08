package com.intermarche.moninter.domain.store

fun Store.eCommerceIsAvailable() = eCommerceServices.isNotEmpty()