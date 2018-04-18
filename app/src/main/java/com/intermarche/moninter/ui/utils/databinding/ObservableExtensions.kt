package com.intermarche.moninter.ui.utils.databinding

import android.databinding.Observable
import android.databinding.Observable.OnPropertyChangedCallback
import android.databinding.ObservableBoolean
import android.databinding.ObservableField
import io.reactivex.subjects.BehaviorSubject

fun <T> ObservableField<T>.observe(): io.reactivex.Observable<T> {
    val currentValue = get()
    val subject = if (currentValue == null) {
        BehaviorSubject.create<T>()
    } else {
        BehaviorSubject.createDefault<T>(currentValue)
    }
    addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
        override fun onPropertyChanged(sender: Observable, propertyId: Int) {
            subject.onNext((sender as ObservableField<T>).get())
        }
    })
    return subject
}

fun ObservableBoolean.observe(): io.reactivex.Observable<Boolean> {
    val subject = BehaviorSubject.createDefault<Boolean>(get())
    this.addOnPropertyChangedCallback(object : OnPropertyChangedCallback() {
        override fun onPropertyChanged(sender: Observable, propertyId: Int) {
            subject.onNext((sender as ObservableBoolean).get())
        }
    })
    return subject
}