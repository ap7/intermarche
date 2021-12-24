package com.intermarche.moninter.domain.wording

interface WordingRepository {
    fun syncWording()
    fun getStringByName(name: String): String?
}
