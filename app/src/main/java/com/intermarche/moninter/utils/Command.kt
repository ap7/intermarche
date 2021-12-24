package com.intermarche.moninter.utils

interface Command<out T> {
    fun run(): T
}

interface UndoableCommand<out T> : Command<T> {
    fun undo()
}
