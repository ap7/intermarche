package com.intermarche.moninter.ui.account.loyalty

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.intermarche.moninter.R
import com.intermarche.moninter.utils.tint
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Shows a certain amount of cadis icons in line, to represent a number of visits.
 */
class OngoingVisitsView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val visitedColor = ContextCompat.getColor(context, R.color.benefit_loyalty_card)
    private val notVisitedColor = ContextCompat.getColor(context, R.color.grey_shade)

    private val visitedPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply {
        color = visitedColor
        style = Paint.Style.FILL
        typeface = Typeface.DEFAULT_BOLD
    }

    private val notVisitedPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG).apply {
        color = notVisitedColor
        style = Paint.Style.FILL
        typeface = Typeface.DEFAULT
    }

    /* *********************************************
     * Caution !!! Important to invoke
     * context.getDrawable() thrice, in order not to
     * share the same mutated instance of drawable
     * then tint each drawable properly.
     * *********************************************/
    private val cadisDrawable = ContextCompat.getDrawable(context, R.drawable.ic_cadis)
    private val cadisDrawableVisited =
        ContextCompat.getDrawable(context, R.drawable.ic_cadis)?.tint(visitedColor)
    private val cadisDrawableUnvisited =
        ContextCompat.getDrawable(context, R.drawable.ic_cadis)?.tint(notVisitedColor)

    private val distanceBetweenCadis: Int
    private val drawableSpacing: Int
    private val fontSize: Int
    private val textHeight: Float
    private val columns: Int

    private val nbHorizontalCadis
        get() = min(maxCadisCount, columns)

    private val nbVerticalCadis
        get() = ceil(maxCadisCount * 1F / columns).toInt()

    /* *********************************************
     * Exposed values
     * *********************************************/

    var maxCadisCount: Int = 4
        set(value) {
            field = value
            updateContentDesc()
        }

    var currentCadisCount: Int = 0
        set(value) {
            val hasToRefresh = field != value
            field = value
            updateContentDesc()
            if (hasToRefresh) invalidate()
        }

    private fun updateContentDesc() {
        contentDescription = resources.getString(
            R.string.loyalty_ongoing_visits_content_desc,
            currentCadisCount,
            maxCadisCount
        )
    }

    /* *********************************************
     * Init
     * *********************************************/
    init {
        val styleAttrs = context.obtainStyledAttributes(attrs, R.styleable.OngoingVisitsView)
        distanceBetweenCadis = styleAttrs.getDimensionPixelSize(
            R.styleable.OngoingVisitsView_spacing,
            resources.getDimensionPixelSize(R.dimen.value_8dp)
        )
        drawableSpacing =
            styleAttrs.getDimensionPixelSize(R.styleable.OngoingVisitsView_drawableSpacing, 0)
        fontSize = styleAttrs.getDimensionPixelSize(
            R.styleable.OngoingVisitsView_fontSize,
            resources.getDimensionPixelSize(R.dimen.value_16dp)
        )
        visitedPaint.textSize = fontSize.toFloat()
        notVisitedPaint.textSize = fontSize.toFloat()
        columns = styleAttrs.getInt(R.styleable.OngoingVisitsView_cadisColumns, 2)

        textHeight = visitedPaint.fontMetrics.let { ceil(it.descent - it.ascent) }

        if (isInEditMode) {
            maxCadisCount = 4
            currentCadisCount = 2
        }

        styleAttrs.recycle()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val width = when (widthMeasureSpec) {
            MeasureSpec.EXACTLY, MeasureSpec.AT_MOST -> getDefaultSize(
                suggestedMinimumWidth,
                widthMeasureSpec
            )
            else -> computeWidth()
        }
        val height = when (heightMeasureSpec) {
            MeasureSpec.EXACTLY, MeasureSpec.AT_MOST -> getDefaultSize(
                suggestedMinimumHeight,
                heightMeasureSpec
            )
            else -> computeHeight()
        }
        setMeasuredDimension(width, height)
    }

    private fun computeWidth(): Int {
        return cadisDrawable?.let {
            paddingLeft + paddingRight + it.intrinsicWidth * nbHorizontalCadis + distanceBetweenCadis * maxOf(
                nbHorizontalCadis - 1,
                0
            )
        } ?: 0
    }

    private fun computeHeight(): Int {
        return cadisDrawable?.let { paddingTop + (drawableSpacing * 2 + it.intrinsicHeight + textHeight.roundToInt()) * nbVerticalCadis + paddingBottom }
            ?: 0
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Cadis area Y axis
        val cadisWidth = cadisDrawable?.intrinsicWidth ?: 0
        val cadisHeight = cadisDrawable?.intrinsicHeight ?: 0

        val lineHeight = cadisHeight + textHeight + drawableSpacing * 2

        // Draw
        for (currentCadis in 1..maxCadisCount) {
            val line = (currentCadis - 1) / columns
            val column = (currentCadis - 1) % columns

            val currentX = column * (cadisWidth + distanceBetweenCadis) + paddingStart
            val startTextY = paddingTop + line * lineHeight + textHeight
            val startCadisY = (startTextY + drawableSpacing).toInt()

            // Text
            val text = currentCadis.toString()
            val paint = if (currentCadis > currentCadisCount) notVisitedPaint else visitedPaint
            val textWidth = paint.measureText(text)
            val xOffset = max((cadisWidth - textWidth) / 2f, 0f)
            canvas.drawText(text, currentX + xOffset, startTextY, paint)

            // Cadis
            val currentDrawable =
                if (currentCadis > currentCadisCount) cadisDrawableUnvisited else cadisDrawableVisited
            currentDrawable?.setBounds(
                currentX,
                startCadisY,
                currentX + cadisWidth,
                startCadisY + cadisHeight
            )
            currentDrawable?.draw(canvas)
        }
    }
}
