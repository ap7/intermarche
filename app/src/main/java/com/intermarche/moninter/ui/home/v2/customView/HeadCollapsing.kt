package com.intermarche.moninter.ui.home.v2.customView
import android.content.Context
import android.graphics.Point
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.widget.Toolbar
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.material.appbar.AppBarLayout
import com.intermarche.moninter.R
import android.view.animation.TranslateAnimation
import android.view.WindowManager


class HeadCollapsing(context: Context, attrs: AttributeSet?) : FrameLayout(context, attrs), AppBarLayout.OnOffsetChangedListener {

    private val expandedImageSize: Float
    private val collapsedImageSize: Float
    private val screenWidth: Float

    private val activityMargin: Float

    private var valuesCalculatedAlready = false
    private lateinit var toolbar: Toolbar
    private lateinit var toolbarSearchContainer: ConstraintLayout
    private var searchIsVisible = false

    private lateinit var appBarLayout: AppBarLayout

    private var collapsedHeight: Float = 0.toFloat()
    private var expandedHeight: Float = 0.toFloat()
    private var maxOffset: Float = 0.toFloat()
    private var lastOffset = -1

    companion object {
        const val ABROAD = 0.95f
        const val TO_EXPANDED_STATE = 0
        const val TO_COLLAPSED_STATE = 1
        const val WAIT_FOR_SWITCH = 0
        const val SWITCHED = 1
    }

    constructor(context: Context) : this(context, null) {
        init()
    }

    init {
        init()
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

    private fun init() {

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

        var toolbarLayout = toolbar.findViewById<LinearLayout>(R.id.toolbarLayout)
        toolbarSearchContainer = toolbarLayout.findViewById(R.id.toolbarSearchContainer)
        toolbarSearchContainer.visibility = View.INVISIBLE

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

        System.out.println("CollapsedADA_inversePercentage : " + inversePercentage)
        System.out.println("CollapsedADA_updatePercentage : " + updatePercentage)

        if(inversePercentage > 0.72)
        {
            System.out.println("ADA_Open")
            toolbar.setNavigationIcon(R.drawable.ic_logo_intermarche)
            showToolBarSearch(toolbarSearchContainer)

        }
        else
        {
            System.out.println("ADA_Close")
            toolbar.setNavigationIcon(R.drawable.ic_logo_intermarche_signle_ligne)
            hideToolBarSearch(toolbarSearchContainer)
        }

    }

    fun hideToolBarSearch(toolbarSearchContainer: ConstraintLayout)
    {
        if(searchIsVisible)
        {
            val animate = TranslateAnimation(0f, screenWidth,   0f, 0f)
            animate.duration = 500
            animate.fillAfter = true
            toolbarSearchContainer.startAnimation(animate)
            toolbarSearchContainer.visibility = View.INVISIBLE
            searchIsVisible = false
        }

    }

    fun showToolBarSearch(toolbarSearchContainer: ConstraintLayout)
    {
        if(!searchIsVisible)
        {
            val animate = TranslateAnimation(screenWidth,  0f, 0f, 0f)
            animate.duration = 500
            animate.fillAfter = true
            toolbarSearchContainer.startAnimation(animate)
            toolbarSearchContainer.visibility = View.VISIBLE
            searchIsVisible = true

        }

    }

}