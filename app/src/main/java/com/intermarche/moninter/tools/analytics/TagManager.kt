package com.intermarche.moninter.tools.analytics


class TagManager(private val tagSender: TagSender, private val tagContext: TagContext) {

    fun send(reference: TagReference) {
        tagSender.sendTag(reference, tagContext.capture())
    }
}

//================================================
// Tags sending extensions
//================================================

fun TagManager.sendAppLaunchTag() = this.send(TagReference.APP_LAUNCH)
