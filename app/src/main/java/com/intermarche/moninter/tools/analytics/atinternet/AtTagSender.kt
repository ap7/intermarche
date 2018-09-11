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

    fun sendScreen(name: String, level2: Int, screenVars: List<String>, appVars: List<String>, eCommerceProduct: ATECommerceProduct? = null, chapter1: String? = null, chapter2: String? = null, chapter3: String? = null) {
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

        eCommerceProduct?.let {
            screen.Aisle(it.level1).apply {
                this.level2 = it.level2
                this.level3 = it.level3
                this.level4 = it.level4
                this.level5 = it.level5
                this.level6 = it.level6
            }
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

/**
 * Representation of a product
 */
data class ATECommerceProduct(val level1: String,
                              val level2: String? = null,
                              var level3: String? = null,
                              var level4: String? = null,
                              var level5: String? = null,
                              var level6: String? = null)