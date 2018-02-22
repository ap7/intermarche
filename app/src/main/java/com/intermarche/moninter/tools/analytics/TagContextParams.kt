package com.intermarche.moninter.tools.analytics


interface TagContextParams {
    operator fun get(tagContextParam: TagContextParam): String
}
