package com.intermarche.moninter.tools.analytics.atinternet

import com.atinternet.tracker.ATInternet
import com.atinternet.tracker.CustomVar.CustomVarType
import com.atinternet.tracker.Gesture
import com.atinternet.tracker.Screen
import com.intermarche.moninter.tools.analytics.TagContextParam
import com.intermarche.moninter.tools.analytics.TagContextParams
import com.intermarche.moninter.tools.analytics.TagProvider
import com.intermarche.moninter.tools.analytics.TagReference
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.ACTION_VIEW
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.EXIT
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.NAVIGATION
import com.intermarche.moninter.tools.analytics.atinternet.AtActionType.TOUCH

class AtTagProvider : TagProvider() {

    private val tracker = ATInternet.getInstance().defaultTracker!!
    private val tagFactory = AtTagFactory()

    //================================================
    // Tag Sender
    //================================================

    override fun sendTag(tagReference: TagReference, contextParams: TagContextParams) {
        val tag = tagFactory.tagsMap[tagReference.id]
        when (tag?.action) {
            ACTION_VIEW -> {
                buildScreenTag(tag, contextParams).sendView()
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
    }

    //================================================
    // Tag building methods
    //================================================

    private fun buildScreenTag(atTag: AtTag, contextParams: TagContextParams): Screen {
        val screen = tracker.Screens()
                .add(atTag.name)
                .setLevel2(atTag.level2)
                .setChapter1(atTag.chapter1)
                .setChapter2(atTag.chapter2)
                .setChapter3(atTag.chapter3)

        atTag.customVarApps?.let { initCustomVars(screen, it, contextParams) }
        return screen
    }

    private fun buildGestureTag(atTag: AtTag): Gesture {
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

    private fun initCustomVars(screen: Screen, customVarApps: List<TagContextParam>, contextParams: TagContextParams) {
        customVarApps.map { contextParams[it] }
                .forEachIndexed { index, customVarAppValue -> customVarAppValue.let { screen.CustomVars().add(index + 1, it, CustomVarType.App) } }
    }

//    private fun initUserDynamicVars(atTag: AtTag) {
//        // Todo voir si on récupère le rcid ou si on laisse tel quel
//        tracker.IdentifiedVisitor().set(tracker.userIdSync, tagContext.customerTypeCrm)
//    }
}
