package com.intermarche.moninter.ui.utils.databinding

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import android.text.Layout
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextUtils
import android.text.method.LinkMovementMethod
import android.text.style.ImageSpan
import android.text.style.URLSpan
import android.util.TypedValue
import android.view.MotionEvent
import android.widget.EditText
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.appcompat.content.res.AppCompatResources
import androidx.constraintlayout.widget.Guideline
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.BindingMethod
import androidx.databinding.BindingMethods
import com.intermarche.moninter.R
import com.intermarche.moninter.core.currency
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.ItmLinkSpan
import com.intermarche.moninter.ui.setTextUrlSpan
import com.intermarche.moninter.utils.PriceFormatter
import com.intermarche.moninter.utils.android.containsHtml
import com.intermarche.moninter.utils.android.toHtmlSpanned
import com.intermarche.moninter.utils.android.toSpannable
import com.intermarche.moninter.utils.android.withSpan
import com.intermarche.moninter.utils.convertDpToPixel
import com.intermarche.moninter.utils.countryLocale
import com.intermarche.moninter.utils.getColorCompat
import com.intermarche.moninter.utils.getStringResourceId
import timber.log.Timber

@BindingAdapter("bold")
fun setBold(view: TextView, bold: Boolean) {
    val currentTypeface = view.typeface
    val modifier = when {
        bold && currentTypeface.isItalic -> Typeface.BOLD_ITALIC
        bold && !currentTypeface.isItalic -> Typeface.BOLD
        !bold && currentTypeface.isItalic -> Typeface.ITALIC
        else -> Typeface.NORMAL
    }

    view.setTypeface(Typeface.DEFAULT, modifier)
}

@BindingAdapter(value = ["textRes", "textArgs", "isPlural", "textString"], requireAll = false)
@Suppress("SpreadOperator")
fun setTextResource(
    view: TextView,
    stringRes: Int?,
    args: Array<Any?>?,
    isPlural: Boolean?,
    textStringValue: String?,
) {
    if (stringRes == null && textStringValue == null) return
    val stringRes = stringRes ?: 0
    val isPlural = isPlural ?: false
    val text = if (stringRes == 0) {
        textStringValue ?: ""
    } else {
        if (args == null) {
            if (isPlural) {
                view.context.resources.getQuantityString(stringRes, 0)
            } else {
                view.context.resources.getString(stringRes)
            }
        } else {
            if (isPlural) {
                val getQuantity: Int = args[0] as Int
                view.context.resources.getQuantityString(stringRes, getQuantity, *args)
            } else {
                view.context.getString(stringRes, *args)
            }
        }
    }

    if (text.containsHtml()) view.setTextUrlSpan(text) else view.wording = text
}

@BindingAdapter("numericText")
fun setNumericText(view: TextView, number: Number?) {
    view.wording = number?.toString()
}

@BindingAdapter("imagesAsText")
fun setImagesAsText(view: TextView, images: List<Int>?) {
    if (images == null) {
        view.wording = null
        return
    }
    view.wording =
        images.joinTo(buffer = SpannableStringBuilder(), separator = " ") { drawableRes ->
            " ".toSpannable().withSpan(ImageSpan(view.context, drawableRes))
        }
}

@BindingAdapter(
    "drawableStartRes", "drawableTopRes", "drawableEndRes", "drawableBottomRes",
    "drawableTint", "drawableTintRes",
    "totalPaddingStart", "totalPaddingTop", "totalPaddingEnd", "totalPaddingBottom",
    "drawableStartWidthDp", "drawableTopHeightDp", "drawableEndWidthDp", "drawableBottomHeightDp",
    requireAll = false,
)
fun drawableRes(
    view: TextView,
    @DrawableRes start: Int?,
    @DrawableRes top: Int?,
    @DrawableRes end: Int?,
    @DrawableRes bottom: Int?,
    @ColorInt color: Int?,
    @ColorRes colorRes: Int?,
    totalPaddingStart: Float?,
    totalPaddingTop: Float?,
    totalPaddingEnd: Float?,
    totalPaddingBottom: Float?,
    drawableStartWidthDp: Int?,
    drawableTopHeightDp: Int?,
    drawableEndWidthDp: Int?,
    drawableBottomHeightDp: Int?,
) {
    try {
        val drawables = listOf(start, top, end, bottom).map { drawble ->
            drawble?.let {
                if (it == 0) null else AppCompatResources.getDrawable(view.context, it)
            }
        }
        drawable(
            view, drawables[0], drawables[1], drawables[2], drawables[3], color, colorRes,
            totalPaddingStart, totalPaddingTop, totalPaddingEnd, totalPaddingBottom,
            drawableStartWidthDp, drawableTopHeightDp, drawableEndWidthDp, drawableBottomHeightDp,
        )
    } catch (e: Exception) {
        Timber.e(e)
    }
}

@BindingAdapter(
    "drawableStart", "drawableTop", "drawableEnd", "drawableBottom",
    "drawableTint", "drawableTintRes",
    "totalPaddingStart", "totalPaddingTop", "totalPaddingEnd", "totalPaddingBottom",
    "drawableStartWidthDp", "drawableTopHeightDp", "drawableEndWidthDp", "drawableBottomHeightDp",
    requireAll = false,
)
fun drawable(
    view: TextView,
    start: Drawable?,
    top: Drawable?,
    end: Drawable?,
    bottom: Drawable?,
    @ColorInt color: Int?,
    @ColorRes colorRes: Int?,
    totalPaddingStart: Float?,
    totalPaddingTop: Float?,
    totalPaddingEnd: Float?,
    totalPaddingBottom: Float?,
    drawableStartWidthDp: Int?,
    drawableTopHeightDp: Int?,
    drawableEndWidthDp: Int?,
    drawableBottomHeightDp: Int?,
) {
    val drawables = mutableListOf(start, top, end, bottom)
    val paddings =
        mutableListOf(view.paddingStart, view.paddingTop, view.paddingEnd, view.paddingBottom)
    val totalPaddings = listOf(totalPaddingStart)
    val sizes = listOf(drawableStartWidthDp)

    listOf(start, top, end, bottom).forEachIndexed { index, drawable ->
        if (drawable == null) return@forEachIndexed

        val colorInt = color ?: colorRes?.let { view.context.getColorCompat(it) }
        colorInt?.let { DrawableCompat.setTint(drawable, it) }
        if (index < totalPaddings.size) {
            totalPaddings[index]?.let { totalPadding ->
                val drawableWidth = sizes[index]?.let { view.context.convertDpToPixel(it) }
                    ?: run { drawable.intrinsicWidth }
                val padding = ((totalPadding - drawableWidth) / 2).toInt()
                paddings[index] = padding
                view.compoundDrawablePadding = padding
            }
        }
        if (index < sizes.size) {
            sizes[index]?.let { sizeDp ->
                val size = view.context.convertDpToPixel(sizeDp)
                val bmp = getBitmap(view.context, drawable, size, size)
                drawables[index] = BitmapDrawable(view.context.resources, bmp)
            }
        }
    }

    view.setPadding(paddings[0], paddings[1], paddings[2], paddings[3])
    view.setCompoundDrawablesRelativeWithIntrinsicBounds(
        drawables[0],
        drawables[1],
        drawables[2],
        drawables[3],
    )
}

private fun getBitmap(
    context: Context,
    drawable: Drawable,
    desireWidth: Int? = null,
    desireHeight: Int? = null,
): Bitmap? {
    val bitmap = Bitmap.createBitmap(
        desireWidth ?: drawable.intrinsicWidth,
        desireHeight ?: drawable.intrinsicHeight,
        Bitmap.Config.ARGB_8888,
    )
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}

@BindingAdapter("textColorRes")
fun textColorRes(view: TextView, @ColorRes colorRes: Int) {
    if (colorRes != 0) {
        view.setTextColor(ContextCompat.getColor(view.context, colorRes))
    }
}

// TODO everything that manages flags should be added to this adapter
@BindingAdapter("strikeThrough")
fun setTextViewFlags(view: TextView, strikeThrough: Boolean) {
    var flags = 0
    if (strikeThrough) {
        flags = flags or Paint.STRIKE_THRU_TEXT_FLAG
    }

    view.paintFlags = flags
}

@BindingMethods(
    BindingMethod(
        type = TextView::class,
        attribute = "maxLines",
        method = "setMaxLines",
    ),
)
class TextViewExtensionsExtensions

@BindingAdapter("styleResourceString")
fun setStyleResource(view: TextView, resourceString: String) {
    if (VERSION.SDK_INT >= VERSION_CODES.M) {
        view.setTextAppearance(
            view.context.resources.getIdentifier(
                resourceString,
                "style",
                view.context.packageName,
            ),
        )
    } else {
        view.setTextAppearance(
            view.context,
            view.context.resources.getIdentifier(resourceString, "style", view.context.packageName),
        )
    }
}

@BindingAdapter("formatPrice", "sepcialMention")
fun setPrice(view: TextView, price: Double?, specialMention: Boolean?) {
    var priceText: String = ""
    if (price != null) {
        priceText =
            if (price == 0.0) {
                view.context.getString(R.string.gratuit)
            } else {
                PriceFormatter.format(
                    countryLocale,
                    currency = currency,
                    price = price,
                )
            }
    }
    if (specialMention != null && specialMention) {
        priceText = "$priceText*"
    }
    view.wording = priceText
}

@BindingAdapter("setPriceWithFormat")
fun setPriceWithFormat(view: TextView, price: Double?) {
    var priceText: String = ""
    if (price != null) {
        priceText =
            if (price == 0.0) {
                view.context.getString(R.string.gratuit)
            } else {
                PriceFormatter.format(
                    countryLocale,
                    currency = currency,
                    price = price,
                )
            }
    }
    view.wording = priceText
}

@BindingAdapter("html_spanned_text")
fun setHtmlSpannedText(textView: TextView, htmlSpannedText: String) {
    textView.wording = htmlSpannedText.toHtmlSpanned()
}

@BindingAdapter("textAlignment", "defaultTextAlignment", requireAll = false)
fun setTextAlignment(textView: TextView, textAlignment: String?, defaultTextAlignment: String?) {
    textAlignment?.let {
        getTextAlignment(textView, it)
    } ?: defaultTextAlignment?.let {
        getTextAlignment(textView, it)
    } ?: run {
        textView.textAlignment = TextView.TEXT_ALIGNMENT_CENTER
    }
}

private fun getTextAlignment(textView: TextView, textAlignment: String) {
    when (textAlignment) {
        "center" -> textView.textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        "start" -> textView.textAlignment = TextView.TEXT_ALIGNMENT_TEXT_START
        "end" -> textView.textAlignment = TextView.TEXT_ALIGNMENT_TEXT_END
    }
}

@BindingAdapter("textSize", "defaultTextSize", requireAll = false)
fun setTextSize(textView: TextView, textSize: Int?, defaultTextSize: Int?) {
    (textSize ?: defaultTextSize)?.let {
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, it.toFloat())
    }
}

@BindingAdapter("textHtml")
fun setTextHtml(textView: TextView, textHtml: String?) {
    if (textHtml == null) return
    val spannable = textHtml.toHtmlSpanned() as Spannable
    for (urlSpan in spannable.getSpans(0, spannable.length, URLSpan::class.java)) {
        spannable.setSpan(
            ItmLinkSpan(),
            spannable.getSpanStart(urlSpan),
            spannable.getSpanEnd(urlSpan),
            0,
        )
    }
    textView.text = spannable
}

@BindingAdapter("textHtml")
fun setTextHtml(textView: TextView, textId: Int) {
    if (textId == 0) {
        textView.text = null
    } else {
        setTextHtml(textView, textView.resources.getString(textId))
    }
}

@BindingAdapter("textUrlSpan")
fun setTextUrlSpan(textView: TextView, text: String) {
    textView.setTextUrlSpan(text)
}

@BindingAdapter("setLinkClickInterceptor")
fun setLinkClickInterceptor(textView: TextView, textViewLinkHandler: TextViewLinkHandler) {
    textView.movementMethod = textViewLinkHandler
}

@BindingAdapter("constraintGuidePercent")
fun setConstraintGuidePercent(guideline: Guideline, value: Float) {
    guideline.setGuidelinePercent(value)
}

@BindingAdapter("onEditorAction")
fun setOnEditorActionListener(view: EditText, listener: () -> Unit) {
    view.setOnEditorActionListener { _, _, _ ->
        listener.invoke()
        false
    }
}

@BindingAdapter("backgroundParsedColorRes")
fun setTextViewBackgroundColor(view: TextView, colorCode: Int) {
    view.setBackgroundColor(colorCode)
}

@BindingAdapter("typeFace")
fun setTextViewTypeFace(textView: TextView, typeface: Typeface?) {
    typeface?.let {
        textView.typeface = it
    }
}

abstract class TextViewLinkHandler : LinkMovementMethod() {
    override fun onTouchEvent(widget: TextView, buffer: Spannable, event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_UP) return super.onTouchEvent(widget, buffer, event)
        var x = event.x.toInt()
        var y = event.y.toInt()
        x -= widget.getTotalPaddingLeft()
        y -= widget.getTotalPaddingTop()
        x += widget.getScrollX()
        y += widget.getScrollY()
        val layout: Layout = widget.getLayout()
        val line = layout.getLineForVertical(y)
        val off = layout.getOffsetForHorizontal(line, x.toFloat())
        val link = buffer.getSpans(off, off, URLSpan::class.java)
        if (link.isNotEmpty()) {
            onLinkClick(link[0].url)
        }
        return true
    }

    abstract fun onLinkClick(url: String?)
}

var TextView.wording: CharSequence?
    get() = this.text
    set(value) {
        if (FeatureFlippingConfig.isDisplayWordingIdEnabled()) {
            this.ellipsize = TextUtils.TruncateAt.MIDDLE
            this.text = context.getStringResourceId(this.text, this.id)
        } else {
            this.text = value
        }
    }
