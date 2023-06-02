package com.intermarche.moninter.system.event

import androidx.lifecycle.Observer

class EventObserver<T>(private val onEvent: (T) -> Unit) : Observer<Event<T>> {

    override fun onChanged(value: Event<T>) {
        if (!value.isEventConsumed) {
            onEvent.invoke(value.getValue())
        }
    }
}
