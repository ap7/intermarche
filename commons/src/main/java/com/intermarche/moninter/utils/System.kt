package com.intermarche.moninter.utils

import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Scheduler

fun doAsync(block: () -> Unit, scheduler: Scheduler = ItmSchedulers.io()) {
    scheduler.scheduleDirect(block)
}
