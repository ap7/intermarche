package com.intermarche.moninter.system.event

import java.util.concurrent.atomic.AtomicBoolean


/**
 * An Event that doesn't have any data
 * it only checks if the event has been
 * consumed.
 */
class EmptyEvent {
    private var _isEventConsumed: AtomicBoolean = AtomicBoolean(false)
    val isEventConsumed: Boolean
        get() {
            return _isEventConsumed.getAndSet(true)
        }

}