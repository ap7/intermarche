package com.intermarche.moninter.uitests.utils

import android.content.Context
import androidx.test.runner.screenshot.Screenshot

class Screenshotter(private val testName: TestFullName, context: Context) {
    private var index = 1
    private val screenCaptureProcessor =  NoPermissionsScreenCaptureProcessor(context)

    fun capture(tag: String) {
        val screencapture = Screenshot.capture()
        var indexStr = index.toString()
        if (index < 10) {
            indexStr = "0$indexStr"
        }
        index++

        screencapture.name = "${testName.fullName()}-$indexStr-$tag"
        screencapture.process(setOf(screenCaptureProcessor))
    }
}
