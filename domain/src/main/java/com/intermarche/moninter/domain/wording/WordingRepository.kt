package com.intermarche.moninter.domain.wording

interface WordingRepository {
    fun getRemoteWording()
    fun getStringByName(name:String):String?
}