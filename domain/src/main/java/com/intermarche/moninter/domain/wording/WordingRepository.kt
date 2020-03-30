package com.intermarche.moninter.domain.wording

import io.reactivex.Observable


interface WordingRepository {
    fun syncWording()
    fun getStringByName(name:String):String?
}