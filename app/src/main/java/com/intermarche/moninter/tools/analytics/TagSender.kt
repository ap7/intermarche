package com.intermarche.moninter.tools.analytics

import java.util.concurrent.LinkedBlockingQueue
import kotlin.concurrent.thread


class TagSender(vararg providers: TagProvider) {

    private val tagsQueue = LinkedBlockingQueue<Pair<TagReference, TagContextParams>>()

    init {
        thread {
            while (true) {
                val tag = tagsQueue.take()
                for (provider in providers) {
                    provider.sendTag(tag.first, tag.second)
                }
            }
        }
    }

    fun sendTag(tagReference: TagReference, tagContextParams: TagContextParams) = tagsQueue.add(Pair(tagReference, tagContextParams))
}
