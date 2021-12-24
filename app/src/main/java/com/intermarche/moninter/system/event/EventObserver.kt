package com.intermarche.moninter.system.event

import androidx.lifecycle.Observer

class EventObserver<T>(private val onEvent: (T) -> Unit) : Observer<Event<T>> {

    override fun onChanged(t: Event<T>?) {
        if (t?.isEventConsumed == false) {
            onEvent.invoke(t.getValue())
        }
    }
}
