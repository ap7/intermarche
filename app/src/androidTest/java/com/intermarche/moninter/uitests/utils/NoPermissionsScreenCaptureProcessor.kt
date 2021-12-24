package com.intermarche.moninter.uitests.utils

import android.content.Context
import android.os.Environment
import androidx.test.runner.screenshot.BasicScreenCaptureProcessor
import java.io.File

/**
 * Store ScreenCaptures in the current application "data" directory, wich doens't requires
 * specific permissions.
 *
 * Firebase test lab can find them using _gcloud firebase test_ option :
 * --directories-to-pull /sdcard/Android/data/[APP_ID]/files/Pictures/screenshots/
 */
class NoPermissionsScreenCaptureProcessor(context: Context) : BasicScreenCaptureProcessor() {
    init {
        mDefaultScreenshotPath = File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            "screenshots"
        )
    }
}
