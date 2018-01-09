package com.intermarche.moninter.tools.log

import com.crashlytics.android.answers.Answers
import com.crashlytics.android.answers.CustomEvent

class RemoteLogger(private val answers: Answers) {

    fun log(event: Event) {
        answers.logCustom(event.toCustomEvent())
    }

    class Event(val name: String, val attributes: List<Attribute> = listOf()) {
        sealed class Attribute(val name: String) {
            class StringAttribute(name: String, val value: String) : Attribute(name)
            class NumberAttribute(name: String, val value: Number) : Attribute(name)
        }
    }
}

internal fun RemoteLogger.Event.toCustomEvent() = attributes.fold(CustomEvent(name), { acc, attribute ->
    acc.apply {
        when (attribute) {
            is RemoteLogger.Event.Attribute.NumberAttribute -> putCustomAttribute(attribute.name, attribute.value)
            is RemoteLogger.Event.Attribute.StringAttribute -> putCustomAttribute(attribute.name, attribute.value)
        }
    }
})

fun RemoteLogger.logAppVersionNotFound() = log(RemoteLogger.Event("AppVersionNotFound"))
