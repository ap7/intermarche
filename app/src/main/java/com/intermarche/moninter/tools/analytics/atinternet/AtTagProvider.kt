package com.intermarche.moninter.tools.analytics.atinternet

import com.atinternet.tracker.ATInternet
import com.atinternet.tracker.CustomVar.CustomVarType
import com.atinternet.tracker.Gesture
import com.atinternet.tracker.Screen
import com.atinternet.tracker.SetConfigCallback
import com.intermarche.moninter.tools.analytics.TagParam
import com.intermarche.moninter.tools.analytics.TagProvider
import com.intermarche.moninter.tools.analytics.TagReference
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.ACTION_VIEW
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.EXIT
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.NAVIGATION
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.TOUCH
import com.intermarche.moninter.tools.analytics.atinternet.AtTag.AtAggregate
import com.intermarche.moninter.tools.analytics.atinternet.AtTag.AtEventTag

class AtTagProvider : TagProvider {

    private val tracker = ATInternet.getInstance().defaultTracker!!.apply { setConfig("enableCrashDetection", true, SetConfigCallback { }) }
    private val tagFactory = AtTagFactory()

    //================================================
    // Tag Sender
    //================================================

    override fun sendTag(tagReference: TagReference, params: Map<TagParam, String>) {
        val tag = tagFactory.tagsMap[tagReference]
        doSend(tag, params)
    }

    private fun doSend(tag: AtTag?, params: Map<TagParam, String>) {
        when (tag) {
            is AtEventTag -> when (tag.action) {
                ACTION_VIEW -> {
                    buildScreenTag(tag, params).sendView()
                }
                NAVIGATION -> {
                    buildGestureTag(tag).sendNavigation()
                }
                TOUCH -> {
                    buildGestureTag(tag).sendTouch()
                }
                EXIT -> {
                    buildGestureTag(tag).sendExit()
                }
            }
        // TODO manage Order here
            is AtAggregate -> tag.attributes.forEach { doSend(tag, params) }
        }
    }

    //================================================
    // Tag building methods
    //================================================

    private fun buildScreenTag(atTag: AtEventTag, params: Map<TagParam, String>): Screen {
        val screen = tracker.Screens()
                .add(atTag.name)
                .setLevel2(atTag.level2)
                .setChapter1(atTag.chapter1)
                .setChapter2(atTag.chapter2)
                .setChapter3(atTag.chapter3)

        atTag.customVarApps.let { initAppCustomVars(screen, it, params) }
        atTag.customVarScreens.let { initScreenCustomVars(screen, it, params) }
        return screen
    }

    private fun buildGestureTag(atTag: AtEventTag): Gesture {
        return tracker.Gestures()
                .add(atTag.name)
                .setLevel2(atTag.level2)
                .setChapter1(atTag.chapter1)
                .setChapter2(atTag.chapter2)
                .setChapter3(atTag.chapter3)
    }

    //================================================
    // Dynamic vars building
    //================================================

    private fun initAppCustomVars(screen: Screen, customVarApps: List<TagParam>, params: Map<TagParam, String>) = initCustomVars(screen, customVarApps, params, CustomVarType.App)

    private fun initScreenCustomVars(screen: Screen, customVarApps: List<TagParam>, params: Map<TagParam, String>) = initCustomVars(screen, customVarApps, params, CustomVarType.Screen)

    private fun initCustomVars(screen: Screen, customVarApps: List<TagParam>, params: Map<TagParam, String>, customVarType: CustomVarType) {
        customVarApps.map { params[it] }
                .forEachIndexed { index, customVarAppValue -> customVarAppValue.let { screen.CustomVars().add(index + 1, it, customVarType) } }
    }

//    private fun initUserDynamicVars(atTag: AtEventTag) {
//        // Todo voir si on récupère le rcid ou si on laisse tel quel
//        tracker.IdentifiedVisitor().set(tracker.userIdSync, tagContext.customerTypeCrm)
//    }
}
