package com.intermarche.moninter.analytics

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


abstract class TagDebug<T> {
    abstract val debugger: String
    private val tags: MutableList<Pair<Date, T>> = mutableListOf()

    fun addTag(tag: T) {
        tags.add(Date() to tag)
    }

    fun getTags(): List<Pair<String, Pair<String, List<String>>>> {
        return tags.map {
            it.first.format() to it.second.format()
        }
    }

    fun getTagsForPdm() : List<Pair<String, T>> {
        return tags.map {
            it.first.format() to it.second
        }
    }

    private fun Date.format(): String {
        return SimpleDateFormat("MM/dd/yyyy -- HH:mm:ss:SSS", Locale.FRANCE).format(this)
    }

    abstract fun T.format(): Pair<String, List<String>>
}