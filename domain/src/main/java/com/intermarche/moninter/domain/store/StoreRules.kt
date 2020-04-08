package com.intermarche.moninter.domain.store

fun Store.eCommerceIsAvailable() = eCommerceServices.isNotEmpty()

fun Store.isPhysical(): Boolean = true // TODO fix this when information are available on API call

val Store.fullStoreName
    get() = fullStoreName(modelLabel, address.townLabel)

fun fullStoreName(modelLabel: String?, town: String?) = "${modelLabel ?: ""} ${town ?: ""}"
