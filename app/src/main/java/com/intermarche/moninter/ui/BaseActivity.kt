package com.intermarche.moninter.ui

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.support.v7.widget.Toolbar
import android.view.MotionEvent
import com.atinternet.tracker.ATInternet
import com.atinternet.tracker.Debugger
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R.id
import com.intermarche.moninter.tools.featureflipping.FeatureEnum.AT_DEBUGGER
import com.intermarche.moninter.tools.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.ui.feedback.FeedbackActivity
import com.intermarche.moninter.ui.shared.gestures.TwoFingerLongPressDetector
import com.intermarche.moninter.utils.unsafeLazy


abstract class BaseActivity(private val layoutId: Int = 0) : BuildTypeActivity() {

    var toolbar: Toolbar? = null
    private val gestureDetector by unsafeLazy { TwoFingerLongPressDetector(this) { startActivity(FeedbackActivity.createIntent(this)) } }

    open fun shouldLockOrientation(): Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (shouldLockOrientation()) requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        if (layoutId > 0) setContentView(layoutId)
    }

    override fun onResume() {
        super.onResume()
        if (LocalFeatureFlipping.isFeatureActivated(AT_DEBUGGER)) Debugger.create(this, ATInternet.getInstance().defaultTracker)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (BuildConfig.HAS_BETA_FEATURES && gestureDetector.onTouchEvent(event)) {
            event.action = MotionEvent.ACTION_CANCEL
        }
        return super.dispatchTouchEvent(event)
    }

    override fun onPause() {
        super.onPause()
        if (LocalFeatureFlipping.isFeatureActivated(AT_DEBUGGER)) Debugger.remove()
    }

    override fun setContentView(layoutResID: Int) {
        super.setContentView(layoutResID)
        initToolbar()
    }

    override fun setTitle(titleId: Int) {
        super.setTitle(titleId)
        supportActionBar?.apply {
            setTitle(titleId)
            setDisplayShowTitleEnabled(true)
        }
    }

    fun initToolbar() {
        findViewById<Toolbar>(id.toolbar)?.let {
            toolbar = it
            setSupportActionBar(it)
        }
    }

    fun displayUpAsBack(isEnabled: Boolean) {
        supportActionBar?.setDisplayHomeAsUpEnabled(isEnabled)
    }

    fun showTitle(isEnabled: Boolean) {
        supportActionBar?.setDisplayShowTitleEnabled(isEnabled)
    }
}

