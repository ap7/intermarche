package com.intermarche.moninter.tools.analytics

import java.util.concurrent.LinkedBlockingQueue
import kotlin.concurrent.thread


class TagLooper {

    private val tagsQueue = LinkedBlockingQueue<() -> Unit>()

    init {
        thread {
            while (true) {
                val tag = tagsQueue.take()
                tag()
            }
        }
    }

    fun sendTag(tag: () -> Unit) = tagsQueue.add(tag)
}
