package com.intermarche.moninter.tools.debugger

import android.app.Application

class DebuggerToolFactory {
    fun create(application: Application): DebuggerTool = DebuggerToolImpl(application)
}
