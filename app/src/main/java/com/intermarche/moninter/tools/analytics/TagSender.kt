package com.intermarche.moninter.tools.analytics

import java.util.concurrent.LinkedBlockingQueue
import kotlin.concurrent.thread


class TagSender(vararg providers: TagProvider) {

    private val tagsQueue = LinkedBlockingQueue<Pair<TagReference, Map<TagParam, String>>>()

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

    fun sendTag(tagReference: TagReference, tagParams: Map<TagParam, String>) = tagsQueue.add(Pair(tagReference, tagParams))
}
