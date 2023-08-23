package com.intermarche.moninter.ext.rx

import io.reactivex.Scheduler
import io.reactivex.schedulers.Schedulers as RxSchedulers

object ItmSchedulers {

    private lateinit var io: Scheduler
    private lateinit var computation: Scheduler
    private lateinit var trampoline: Scheduler
    private lateinit var mainThread: Scheduler

    fun init(
        computation: Scheduler = RxSchedulers.computation(),
        io: Scheduler = RxSchedulers.io(),
        trampoline: Scheduler = RxSchedulers.trampoline(),
        mainThread: Scheduler = RxSchedulers.trampoline(),
    ) {
        ItmSchedulers.io = io
        ItmSchedulers.computation = computation
        ItmSchedulers.trampoline = trampoline
        ItmSchedulers.mainThread = mainThread
    }

    fun computation() = computation
    fun io() = io
    fun trampoline() = trampoline
    fun mainThread() = mainThread
}

fun ItmSchedulers.initForTests() {
    init(
        io = RxSchedulers.trampoline(),
        computation = RxSchedulers.trampoline(),
        mainThread = RxSchedulers.trampoline(),
    )
}
