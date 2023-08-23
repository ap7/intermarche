package com.intermarche.moninter.ui.widget

import android.content.Context
import android.content.res.Resources
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.ImageView.ScaleType.FIT_XY
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.R.styleable
import com.intermarche.moninter.utils.go
import com.intermarche.moninter.utils.show

/**
 * A linearLayout to which we can add elements, but are only visible when we click on the "see more" button.
 * Default visible views : "DEFAULT_MAX_LINES" lines of message - gradient on top of it - see more button
 * Click on see more button makes all added elements visible, expends message and hides the gradient and see more button
 */
class SeeMoreView : LinearLayout {

    companion object {
        private val DEFAULT_MAX_LINES = 4
    }

    private lateinit var messageView: TextView
    private lateinit var seeMoreBtn: TextView
    private lateinit var seeMoreGradient: ImageView
    private lateinit var messageContainer: FrameLayout
    private var isLayoutSet: Boolean = false

    constructor(context: Context) : super(context) {
        populateView(context)
    }

    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {
        populateView(context)
        setupView(context, attrs)
    }

    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(
        context,
        attrs,
        defStyleAttr,
    ) {
        populateView(context)
        setupView(context, attrs)
    }

    override fun onViewAdded(child: View?) {
        super.onViewAdded(child)
        if (child != seeMoreBtn && child != messageContainer) {
            child?.go()
        }
    }

    private fun getStrings(context: Context, attrs: AttributeSet?): Pair<String?, String?> {
        val typedArray = context.obtainStyledAttributes(attrs, styleable.SeeMoreView)
        val text = typedArray.getString(styleable.SeeMoreView_text)
        val seeMoreString = typedArray.getString(styleable.SeeMoreView_seeMoreText)
        typedArray.recycle()
        return Pair(text, seeMoreString)
    }

    private fun populateView(context: Context) {
        orientation = VERTICAL

        val font: Typeface? = try {
            ResourcesCompat.getFont(context, R.font.opensans)
        } catch (e: Resources.NotFoundException) {
            null
        }

        // Setup Message Style
        messageView = TextView(context)
        if (font != null) {
            messageView.typeface = font
        }
        messageView.setTextColor(ContextCompat.getColor(context, R.color.default_text_color))
        messageView.maxLines = DEFAULT_MAX_LINES

        messageView.layoutParams = LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        }

        // Setup btn style
        seeMoreBtn = TextView(context)
        seeMoreBtn.typeface = font
        seeMoreBtn.setTextColor(ContextCompat.getColor(context, R.color.red))
        seeMoreBtn.gravity = Gravity.CENTER
        seeMoreBtn.layoutParams = LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
        ).apply { gravity = Gravity.CENTER_HORIZONTAL }

        // Setup gradient style
        seeMoreGradient = ImageView(context)
        seeMoreGradient.setImageResource(R.drawable.bg_alpha_gradient_textview)
        seeMoreGradient.scaleType = FIT_XY
        seeMoreGradient.setBackgroundResource(R.drawable.bg_alpha_gradient_textview)

        // Add Views
        messageContainer = FrameLayout(context).apply {
            layoutParams = LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
            )
        }

        messageContainer.addView(messageView)
        messageContainer.addView(seeMoreGradient)

        addView(messageContainer)
        addView(seeMoreBtn)
    }

    private fun setupView(context: Context, attrs: AttributeSet?) {
        val (text, seeMoreString) = getStrings(context, attrs)

        if (text?.isEmpty() == true) {
            go()
            return
        }
        messageView.text = text

        if (seeMoreString?.isEmpty() == true) {
            seeMoreGradient.go()
            seeMoreBtn.go()
            messageView.maxLines = Int.MAX_VALUE
            return
        }

        seeMoreBtn.apply {
            this.text = seeMoreString
            this.setOnClickListener {
                for (i in 0..childCount) {
                    getChildAt(i)?.show()
                }
                messageView.show()
                messageView.maxLines = Int.MAX_VALUE
                seeMoreGradient.go()
                seeMoreBtn.go()
            }
        }
    }

    /**
     * Make the height of the gradient half the height of the COLLAPSED message
     */
    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        super.onLayout(changed, l, t, r, b)

        if (!isLayoutSet) {
            seeMoreGradient.layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                messageView.height / 2,
            ).apply { gravity = Gravity.BOTTOM }
            seeMoreGradient.invalidate()
            isLayoutSet = true
        }
    }

    override fun requestLayout() {
        super.requestLayout()
        isLayoutSet = false
    }
}
