package com.intermarche.moninter.tools.analytics

import java.util.concurrent.LinkedBlockingQueue
import kotlin.concurrent.thread


class TagSender {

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
