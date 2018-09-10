package com.intermarche.moninter.tools.analytics.atinternet

import com.atinternet.tracker.ATInternet
import com.atinternet.tracker.CustomVar.CustomVarType.App
import com.atinternet.tracker.CustomVar.CustomVarType.Screen
import com.atinternet.tracker.Gesture
import com.atinternet.tracker.SetConfigCallback

class AtTagSender {

    private val tracker = ATInternet.getInstance().defaultTracker!!.apply { setConfig("enableCrashDetection", true, SetConfigCallback { }) }

    //================================================
    // Tag building methods
    //================================================

    fun sendScreen(name: String, level2: Int, screenVars: List<String>, appVars: List<String>, chapter1: String? = null, chapter2: String? = null, chapter3: String? = null) {
        val screen = tracker.Screens()
                .add(name)
                .setLevel2(level2)
                .setChapter1(chapter1)
                .setChapter2(chapter2)
                .setChapter3(chapter3)

        appVars.forEachIndexed { index, elt ->
            screen.CustomVars().add(index + 1, elt, App)
        }

        screenVars.forEachIndexed { index, elt ->
            screen.CustomVars().add(index + 1, elt, Screen)
        }

        screen.sendView()
    }

    fun sendTouch(name: String, level2: Int, chapter1: String? = null, chapter2: String? = null, chapter3: String? = null) {
        buildGesture(name, level2, chapter1, chapter2, chapter3)
                .sendTouch()
    }

    fun sendNavigation(name: String, level2: Int, chapter1: String? = null, chapter2: String? = null, chapter3: String? = null) {
        buildGesture(name, level2, chapter1, chapter2, chapter3)
                .sendNavigation()
    }

    fun sendExit(name: String, level2: Int, chapter1: String? = null, chapter2: String? = null, chapter3: String? = null) {
        buildGesture(name, level2, chapter1, chapter2, chapter3)
                .sendExit()
    }

    private fun buildGesture(name: String, level2: Int, chapter1: String? = null, chapter2: String? = null, chapter3: String? = null): Gesture {
        return tracker.Gestures()
                .add(name)
                .setLevel2(level2)
                .setChapter1(chapter1)
                .setChapter2(chapter2)
                .setChapter3(chapter3)
    }
}
