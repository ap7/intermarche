package com.intermarche.moninter.ui.utils.databinding

import androidx.databinding.Observable
import androidx.databinding.Observable.OnPropertyChangedCallback
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import io.reactivex.subjects.BehaviorSubject

fun <T> ObservableField<T>.observe(): io.reactivex.Observable<T> {
    val currentValue = get()
    val subject = if (currentValue == null) {
        BehaviorSubject.create<T>()
    } else {
        BehaviorSubject.createDefault<T>(currentValue)
    }
    val callback: OnPropertyChangedCallback = object : OnPropertyChangedCallback() {
        override fun onPropertyChanged(sender: Observable, propertyId: Int) {
            (sender as ObservableField<T>).get()?.let {
                subject.onNext(it)
            }
        }
    }
    addOnPropertyChangedCallback(callback)
    subject.doOnDispose { this.removeOnPropertyChangedCallback(callback) }
    return subject
}

fun ObservableBoolean.observe(): io.reactivex.Observable<Boolean> {
    val subject = BehaviorSubject.createDefault<Boolean>(get())
    val callback: OnPropertyChangedCallback = object : OnPropertyChangedCallback() {
        override fun onPropertyChanged(sender: Observable, propertyId: Int) {
            subject.onNext((sender as ObservableBoolean).get())
        }
    }
    this.addOnPropertyChangedCallback(callback)
    subject.doOnDispose { this.removeOnPropertyChangedCallback(callback) }
    return subject
}

fun ObservableBoolean.addObserver(observer: (Boolean) -> Unit) {
    this.addOnPropertyChangedCallback(object : Observable.OnPropertyChangedCallback() {
        override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
            observer(this@addObserver.get())
        }
    })
}

fun ObservableInt.addObserver(observer: (Int) -> Unit) {
    this.addOnPropertyChangedCallback(object : Observable.OnPropertyChangedCallback() {
        override fun onPropertyChanged(sender: Observable?, propertyId: Int) {
            observer(this@addObserver.get())
        }
    })
}
