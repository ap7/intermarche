package com.intermarche.moninter.tools.analytics


interface TagProvider {
    fun sendTag(tagReference: TagReference, params: Map<TagParam, String>)
}
