package com.intermarche.moninter.system.event

import androidx.lifecycle.Observer

class EmptyEventObserver(private val onEvent: () -> Unit) : Observer<EmptyEvent> {

    override fun onChanged(t: EmptyEvent?) {
        if (t?.isEventConsumed == false) {
            onEvent.invoke()
        }
    }

}