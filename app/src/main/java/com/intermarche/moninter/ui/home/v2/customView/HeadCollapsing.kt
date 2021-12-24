package com.intermarche.moninter.ui.home.v2.customView

import android.content.Context
import android.graphics.Point
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.view.animation.TranslateAnimation
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.RelativeLayout
import androidx.appcompat.widget.Toolbar
import com.google.android.material.appbar.AppBarLayout
import com.intermarche.moninter.R
import com.intermarche.moninter.ui.shared.logic.SearchType
import com.intermarche.moninter.ui.shared.logic.SearchType.NOT_AVAILABLE
import com.intermarche.moninter.ui.shared.logic.SearchType.SCAN_ONLY
import com.intermarche.moninter.ui.shared.logic.SearchType.TEXT_AND_SCAN
import com.intermarche.moninter.utils.hide

class HeadCollapsing(context: Context, attrs: AttributeSet?) :
    FrameLayout(context, attrs),
    AppBarLayout.OnOffsetChangedListener {

    private val expandedImageSize: Float
    private val collapsedImageSize: Float
    private val screenWidth: Float

    private val activityMargin: Float

    private var valuesCalculatedAlready = false
    private lateinit var toolbar: Toolbar
    private var toolbarSearchContainer: View? = null
    private lateinit var icnNavigationToolbar: ImageView
    private var searchIsVisible = false
    private var isSearchAvailable = false
    private var animationsSearch: Pair<Animation, Animation>? = null

    var searchType: SearchType = NOT_AVAILABLE
        set(value) {
            field = value
            isSearchAvailable = value.visibleToolbar
            findViews()
        }

    private lateinit var appBarLayout: AppBarLayout

    private var collapsedHeight: Float = 0f
    private var expandedHeight: Float = 0f
    private var maxOffset: Float = 0f
    private var lastOffset = -1

    companion object {
        const val ANIMATION_DELAY: Long = 700
    }

    constructor(context: Context) : this(context, null)

    init {
        val resources = resources
        collapsedImageSize = resources.getDimension(R.dimen.default_collapsed_image_size)
        expandedImageSize = resources.getDimension(R.dimen.default_expanded_image_size)
        activityMargin = resources.getDimension(R.dimen.value_200dp)

        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val display = wm.defaultDisplay
        val size = Point()
        display.getSize(size)
        screenWidth = (size.x).toFloat()
    }

    private fun findParentAppBarLayout(): AppBarLayout {
        val parent = this.parent
        return parent as? AppBarLayout ?: if (parent.parent is AppBarLayout) {
            parent.parent as AppBarLayout
        } else {
            throw IllegalStateException("Must be inside an AppBarLayout")
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        findViews()
        appBarLayout.addOnOffsetChangedListener(this)
    }

    private fun findViews() {
        appBarLayout = findParentAppBarLayout()
        toolbar = findSiblingToolbar()
        if (toolbarSearchContainer != null) {
            toolbarSearchContainer?.hide()
        }
        val toolbarLayout = toolbar.findViewById<RelativeLayout>(R.id.toolbarLayout)
        toolbarSearchContainer = when (searchType) {
            SCAN_ONLY -> {
                animationsSearch = Pair(
                    AlphaAnimation(
                        toolbarLayout.findViewById<ImageButton>(R.id.home_scan_toolbar).alpha,
                        1.0F
                    ).apply {
                        this.fillAfter = true
                    },
                    AlphaAnimation(
                        toolbarLayout.findViewById<ImageButton>(R.id.home_scan_toolbar).alpha,
                        0.0F
                    ).apply {
                        this.fillAfter = true
                    }
                )

                toolbarLayout.findViewById(R.id.home_scan_toolbar)
            }
            TEXT_AND_SCAN -> {
                animationsSearch = Pair(
                    TranslateAnimation(screenWidth, 0f, 0f, 0f).apply {
                        this.fillAfter = true
                        this.duration = ANIMATION_DELAY
                    },
                    TranslateAnimation(0f, screenWidth, 0f, 0f).apply {
                        this.fillAfter = true
                        this.duration = ANIMATION_DELAY
                    }
                )
                toolbarLayout.findViewById(R.id.toolbarSearchContainer)
            }
            NOT_AVAILABLE -> null
        }
        icnNavigationToolbar = toolbar.findViewById(R.id.icnNavigationToolbar)
    }

    private fun findSiblingToolbar(): Toolbar {
        val parent = this.parent as ViewGroup
        var i = 0
        val c = parent.childCount
        while (i < c) {
            val child = parent.getChildAt(i)
            if (child is Toolbar) {
                return child
            }
            i++
        }
        throw IllegalStateException("No toolbar found as sibling")
    }

    override fun onOffsetChanged(appBarLayout: AppBarLayout, offset: Int) {
        if (lastOffset == offset) {
            return
        }
        lastOffset = offset
        if (!valuesCalculatedAlready) {
            calculateValues()
            valuesCalculatedAlready = true
        }
        val expandedPercentage = 1 - -offset / maxOffset
        updateViews(expandedPercentage)
    }

    private fun calculateValues() {
        collapsedHeight = toolbar.height.toFloat()
        expandedHeight = (appBarLayout.height - toolbar.height).toFloat()
        maxOffset = expandedHeight
    }

    private fun updateViews(updatePercentage: Float) {
        val inversePercentage = 1 - updatePercentage
        val searchView = toolbarSearchContainer
        if (isSearchAvailable && searchView != null) {
            if (inversePercentage > 0.72) {
                showToolBarSearch(searchView)
            } else {
                hideToolBarSearch(searchView)
            }
        }
    }

    private fun hideToolBarSearch(toolbarSearchContainer: View?) {
        if (searchIsVisible) {
            val animate = animationsSearch?.second
            toolbarSearchContainer?.startAnimation(animate)
            toolbarSearchContainer?.visibility = View.INVISIBLE
            changeNavigationIconWithAnimation(R.drawable.ic_logo_intermarche_signle_ligne)

            searchIsVisible = false
        }
    }

    private fun showToolBarSearch(toolbarSearchContainer: View?) {
        if (!searchIsVisible) {
            val animate = animationsSearch?.first
            toolbarSearchContainer?.startAnimation(animate)
            toolbarSearchContainer?.visibility = View.VISIBLE
            changeNavigationIconWithAnimation(R.drawable.ic_logo_intermarche)
            searchIsVisible = true
        }
    }

    private fun changeNavigationIconWithAnimation(drawableID: Int) {
        val fadeOut = AnimationUtils.loadAnimation(context, R.anim.fade_out)
        fadeOut.duration = ANIMATION_DELAY
        icnNavigationToolbar.startAnimation(fadeOut)

        fadeOut.setAnimationListener(object : Animation.AnimationListener {
            override fun onAnimationStart(animation: Animation) {}
            override fun onAnimationEnd(animation: Animation) {
                icnNavigationToolbar.setImageResource(drawableID)
                val fadeIn = AnimationUtils.loadAnimation(context, R.anim.fade_in)
                fadeIn.duration = ANIMATION_DELAY
                icnNavigationToolbar.startAnimation(fadeIn)
            }

            override fun onAnimationRepeat(animation: Animation) {}
        })
    }
}
