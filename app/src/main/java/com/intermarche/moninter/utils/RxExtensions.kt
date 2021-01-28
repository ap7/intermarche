package com.intermarche.moninter.utils

import androidx.lifecycle.LiveData
import androidx.lifecycle.toLiveData
import io.reactivex.BackpressureStrategy
import io.reactivex.Observable

fun <T> Observable<T>.toLiveData(): LiveData<T>
        = this.toFlowable(BackpressureStrategy.LATEST).toLiveData()
