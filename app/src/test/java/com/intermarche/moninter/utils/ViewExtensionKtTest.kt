package com.intermarche.moninter.utils

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.view.View
import com.google.common.truth.Truth
import com.intermarche.moninter.app.TestApplication
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = TestApplication::class, sdk = [Build.VERSION_CODES.P])
class ViewExtensionKtTest {
    private val context: Context
        get() = RuntimeEnvironment.application

    @Test
    fun testSetonClickDebounced() {
        val view = View(context)
        var countClick = 0
        view.setonClickDebounced {
            countClick++
        }
        view.performClick()
        view.performClick()
        view.performClick()
        SystemClock.setCurrentTimeMillis(SystemClock.elapsedRealtime() + 2000)
        view.performClick()
        view.performClick()
        view.performClick()
        Truth.assertThat(countClick).isEqualTo(2)
    }
}
