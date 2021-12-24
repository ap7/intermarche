package com.intermarche.moninter.system.event

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData

/**
 * A LiveData class that wraps its data into an event.
 * it should be observed using the "EventObserver" instead of the regular Observer.
 */
class LiveEvent<T> : MutableLiveData<Event<T>>() {
    /**
     * returns the last saved event
     */
    fun getEventValue() = value?.getValue()

    /**
     * Creates "usable" event.
     */
    fun pushEvent(data: T) {
        value = Event(data)
    }

    fun observe(lifecycleOwner: LifecycleOwner, observer: (T) -> Unit) {
        observe(lifecycleOwner, EventObserver(observer))
    }
}
