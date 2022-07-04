package com.intermarche.moninter.domain.store

fun Store.eCommerceIsAvailable() = eCommerceServices.isNotEmpty()

val Store.fullStoreName
    get() = fullStoreName(modelLabel, address.townLabel)

fun fullStoreName(modelLabel: String?, town: String?) = "${modelLabel ?: ""} ${town ?: ""}"
