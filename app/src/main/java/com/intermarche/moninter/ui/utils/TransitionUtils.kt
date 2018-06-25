package com.intermarche.moninter.ui.utils

import android.support.v4.app.Fragment
import android.transition.ChangeBounds
import android.transition.ChangeImageTransform
import android.transition.Explode
import android.transition.Slide
import android.transition.Transition
import android.transition.TransitionSet


fun <T : Fragment> T.applyDefaultTransitions(enter: Transition = Slide(),
                                             enterStartOffset: Long? = null,
                                             reenter: Transition = Explode(),
                                             reenterStartOffset: Long? = null,
                                             exit: Transition = Explode(),
                                             exitStartOffset: Long? = null,
                                             sharedElementsEnter: Transition = sharedEltsTransition(),
                                             sharedElementsEnterStartOffset: Long? = null,
                                             sharedElementsReturn: Transition = sharedEltsTransition(),
                                             sharedElementsReturnStartOffset: Long? = null): T = apply {
    this.enterTransition = enter.apply {
        enterStartOffset?.let { setStartDelay(it) }
    }
    this.exitTransition = exit.apply {
        exitStartOffset?.let { setStartDelay(it) }
    }
    this.sharedElementEnterTransition = sharedElementsEnter.apply {
        sharedElementsEnterStartOffset?.let { setStartDelay(it) }
    }
    this.sharedElementReturnTransition = sharedElementsReturn.apply {
        sharedElementsReturnStartOffset?.let { setStartDelay(it) }
    }
    this.reenterTransition = reenter.apply {
        reenterStartOffset?.let { setStartDelay(it) }
    }
}

private fun sharedEltsTransition() = TransitionSet()
        .addTransition(ChangeImageTransform())
        .addTransition(ChangeBounds())