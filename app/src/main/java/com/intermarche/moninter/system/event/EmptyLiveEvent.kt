package com.intermarche.moninter.system.event

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.MutableLiveData

/**
 * an empty event live data.
 * it should be used to handle events that do not carry any data
 * such as a click.
 * it should be observed by the EmptyEventObserver.
 */
class EmptyLiveEvent : MutableLiveData<EmptyEvent>() {

    fun pushEvent() {
        value = EmptyEvent()
    }

    fun observe(lifecycleOwner: LifecycleOwner, observer: () -> Unit) {
        observe(lifecycleOwner, EmptyEventObserver(observer))
    }
}
