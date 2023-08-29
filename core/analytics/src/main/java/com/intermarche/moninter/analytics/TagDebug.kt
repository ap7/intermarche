package com.intermarche.moninter.analytics

import com.intermarche.moninter.BuildConfig
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale

abstract class TagDebug<T> {
    abstract val debugger: String
    private val tags: MutableList<Pair<Date, T>> = Collections.synchronizedList(mutableListOf())

    fun addTag(tag: T) {
        if (BuildConfig.DEBUG) {
            synchronized(tags) {
                tags.add(Date() to tag)
            }
        }
    }

    fun getTags(): List<Pair<String, Pair<String, List<String>>>> =
        if (BuildConfig.DEBUG) {
            synchronized(tags) {
                tags.map {
                    it.first.format() to it.second.format()
                }
            }
        } else {
            emptyList()
        }

    fun getTagsForPdm(): List<Pair<String, T>> =
        if (BuildConfig.DEBUG) {
            synchronized(tags) {
                tags.map {
                    it.first.format() to it.second
                }
            }
        } else {
            emptyList()
        }

    private fun Date.format(): String {
        return SimpleDateFormat("MM/dd/yyyy -- HH:mm:ss:SSS", Locale.FRANCE).format(this)
    }

    abstract fun T.format(): Pair<String, List<String>>
}
