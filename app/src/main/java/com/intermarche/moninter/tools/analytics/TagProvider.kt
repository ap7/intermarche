package com.intermarche.moninter.tools.analytics


abstract class TagProvider {
    abstract fun sendTag(tagReference: TagReference, contextParams: TagContextParams)
}
