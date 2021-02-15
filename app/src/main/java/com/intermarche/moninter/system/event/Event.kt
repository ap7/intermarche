package com.intermarche.moninter.system.event

import java.util.concurrent.atomic.AtomicBoolean

/**
 * An event class that has a flag indicating if the event has been consumed
 */
class Event<out T>(private val data: T?) {
    private var _isEventConsumed: AtomicBoolean = AtomicBoolean(false)
    val isEventConsumed: Boolean
        get() {
            return _isEventConsumed.get()
        }

    /**
     * This method will return the event data and sets the event status to "consumed"
     */
    fun getValue(): T? {
        _isEventConsumed.set(true)
        return data
    }
}