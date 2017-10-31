package com.intermarche.moninter.domain

interface PreferencesStorage {

    fun contains(key: String): Boolean
    fun get(key: String): String?
    fun save(key: String, value: String)
    fun remove(key: String)
}

