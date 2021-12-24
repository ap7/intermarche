package com.intermarche.moninter.utils

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.content.res.TypedArray
import android.graphics.Point
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.os.SystemClock
import android.text.Editable
import android.text.InputFilter
import android.util.Pair
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.View.OnClickListener
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams
import android.view.ViewStub
import android.view.animation.Animation
import android.view.animation.Animation.AnimationListener
import android.view.animation.Transformation
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.appcompat.widget.PopupMenu
import androidx.appcompat.widget.Toolbar
import androidx.constraintlayout.widget.Group
import androidx.databinding.BindingAdapter
import com.google.android.material.textfield.TextInputLayout
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.ui.utils.databinding.wording
import com.intermarche.moninter.utils.AnimationDuration.MEDIUM
import com.intermarche.moninter.utils.AnimationDuration.VERY_SHORT
import io.reactivex.Observable
import io.reactivex.android.MainThreadDisposable
import timber.log.Timber

inline fun <reified T> View.findById(resId: Int): T = findViewById<View>(resId) as T
inline fun <reified T : View?> View.bindView(viewId: Int): Lazy<T> =
    unsafeLazy { findViewById<View>(viewId) as T }

const val DEBOUNCE_CLICK = 1000

// View
fun View.hideKeyboard() {
    context.inputMethodManager.hideSoftInputFromWindow(windowToken, 0)
}

fun View.showKeyboard() {
    context.inputMethodManager.toggleSoftInput(
        InputMethodManager.SHOW_FORCED,
        InputMethodManager.HIDE_IMPLICIT_ONLY
    )
}

fun View.removeOnClickListener() = setOnClickListener(null)

inline fun <reified T : View> View.inflateStub(resId: Int) =
    findViewById<ViewStub>(resId).inflate() as T

fun View.setContentDescription(resId: Int) {
    contentDescription = context.getString(resId)
}

fun View.fadeIn(duration: AnimationDuration = MEDIUM) {
    if (visibility != View.VISIBLE) {
        alpha = 0.0f
        visibility = View.VISIBLE
        animate().alpha(1.0f)
            .setDuration(duration.duration)
            .setListener(null)
    }
}

fun View.fadeOut(
    duration: AnimationDuration = MEDIUM,
    gone: Boolean = false,
    onEnd: (() -> Unit)? = null
) {
    if (visibility == View.VISIBLE) {
        animate().alpha(0.0f)
            .setDuration(duration.duration)
            .setListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    visibility = if (gone) View.GONE else View.INVISIBLE
                    onEnd?.invoke()
                }
            })
    }
}

fun View.blink(doWhenHidden: (() -> Unit)? = null) {
    if (visibility == View.VISIBLE) {
        fadeOut(duration = VERY_SHORT) {
            doWhenHidden?.invoke()
            fadeIn(duration = VERY_SHORT)
        }
    } else {
        doWhenHidden?.invoke()
        fadeIn(duration = VERY_SHORT)
    }
}

fun View.show(animated: Boolean = false) {
    if (animated) {
        fadeIn()
    } else {
        visibility = View.VISIBLE
        alpha = 1.0f
    }
}

fun View.hide(animated: Boolean = false) {
    if (animated) {
        fadeOut()
    } else {
        visibility = View.INVISIBLE
    }
}

fun View.go(animated: Boolean = false) {
    if (animated) {
        fadeOut(gone = true)
    } else {
        visibility = View.GONE
    }
}

enum class AnimationDuration(val duration: Long) {
    VERY_SHORT(100), SHORT(200), MEDIUM(400), LONG(600)
}

fun <T : View> T.onDetached(action: (T) -> Unit) {
    addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
        override fun onViewDetachedFromWindow(view: View) {
            action(view as T)
            removeOnAttachStateChangeListener(this)
        }

        override fun onViewAttachedToWindow(view: View) {
            // Nothing to do
        }
    })
}

fun View.showPopupMenu(resId: Int, onMenuItemClickListener: (MenuItem) -> Unit) {
    val popup = PopupMenu(context, this)
    popup.inflate(resId)
    popup.setOnMenuItemClickListener { item ->
        onMenuItemClickListener(item)
        true
    }

    if (FeatureFlippingConfig.isDisplayWordingIdEnabled()) {
        for (i in 0 until popup.menu.size()) {
            val menuItem = popup.menu.getItem(i)
            menuItem.title = context.getStringResourceId(menuItem.title, menuItem.itemId)
        }
    }

    popup.show()
}

fun View.expand(then: (() -> Unit)? = null) {
    visibility = View.VISIBLE
    measure(layoutParams.width, layoutParams.height)
    val initialLayoutHeight = measuredHeight

    layoutParams.height = 0
    val a = object : Animation() {
        override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
            layoutParams.height = if (interpolatedTime == 1f) {
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            } else
                (initialLayoutHeight * interpolatedTime).toInt()
            requestLayout()
        }

        override fun willChangeBounds(): Boolean {
            return true
        }
    }
    a.duration = 300
    a.setAnimationListener(object : Animation.AnimationListener {
        override fun onAnimationStart(animation: Animation?) {
        }

        override fun onAnimationRepeat(animation: Animation?) {
        }

        override fun onAnimationEnd(animation: Animation?) {
            then?.invoke()
        }
    })
    startAnimation(a)
}

fun View.collapse(then: (() -> Unit)? = null) {
    val initialLayoutHeight = measuredHeight

    val a = object : Animation() {
        override fun applyTransformation(interpolatedTime: Float, t: Transformation) {
            if (interpolatedTime == 1f) {
                visibility = View.GONE
            } else {
                layoutParams.height =
                    initialLayoutHeight - (initialLayoutHeight * interpolatedTime).toInt()
                requestLayout()
            }
        }

        override fun willChangeBounds(): Boolean {
            return true
        }
    }
    a.duration = 300
    a.setAnimationListener(object : AnimationListener {
        override fun onAnimationRepeat(animation: Animation?) {
        }

        override fun onAnimationStart(animation: Animation?) {
        }

        override fun onAnimationEnd(animation: Animation?) {
            then?.invoke()
        }
    })
    startAnimation(a)
}

val View.locationOnScreen: Point
    get() {
        IntArray(2).let {
            getLocationOnScreen(it)
            return Point(it[0], it[1])
        }
    }

// TextView
var TextInputLayout.wording: String?
    get() = editText?.text?.toString()
    set(value) {
        value?.let {
            editText?.text?.set(value)
        }
    }

fun Editable.set(text: CharSequence) {
    clear()
    insert(0, text)
}

fun TextView.setCompoundDrawables(left: Int = 0, top: Int = 0, right: Int = 0, bottom: Int = 0) {
    setCompoundDrawablesWithIntrinsicBounds(left, top, right, bottom)
}

inline fun TypedArray.use(f: TypedArray.() -> Unit) {
    try {
        f()
    } finally {
        recycle()
    }
}

inline fun <T : TextInputLayout> T.applyWithoutHintAnimation(action: T.() -> Unit) {
    val previousValue = isHintAnimationEnabled
    isHintAnimationEnabled = false
    action()
    isHintAnimationEnabled = previousValue
}

// ViewGroup
inline fun ViewGroup.forEachChild(f: (View) -> Unit) {
    (0 until childCount).forEach { f(getChildAt(it)) }
}

fun ViewGroup.inflate(layoutId: Int, attachToRoot: Boolean = false): View =
    LayoutInflater.from(context).inflate(layoutId, this, attachToRoot)

fun ViewGroup.addView(layoutId: Int, layoutParams: LayoutParams? = null): View =
    inflate(layoutId).also {
        if (layoutParams == null) {
            this.addView(it)
        } else {
            this.addView(it, layoutParams)
        }
    }

fun ViewGroup.getTopCoordinateOfChild(child: View?): Int {
    val offsetViewBounds = Rect()
    child?.getDrawingRect(offsetViewBounds)
    try {
        offsetDescendantRectToMyCoords(child, offsetViewBounds)
    } catch (exception: IllegalArgumentException) {
        Timber.e("Error while fetching child coordinate", exception)
    }
    return offsetViewBounds.top
}

val ViewGroup.children: Sequence<View>
    get() = if (childCount == 0) emptySequence() else (0..childCount).mapNotNull { getChildAt(it) }
        .asSequence()

fun <T : View> T.observeClicks(): Observable<T> {
    return Observable.create<T> { emitter ->
        setOnClickListener { view -> emitter.onNext(view as T) }
        emitter.setDisposable(object : MainThreadDisposable() {
            override fun onDispose() = setOnClickListener(null)
        })
    }
}

// Toolbar

fun Toolbar.removeNavigationOnClickListener() = setNavigationOnClickListener(null)

// TextView

fun TextView.setDrawableLeftRes(@DrawableRes drawableRes: Int?) {
    drawableLeft = drawableRes?.let { context.getDrawable(it) }
}

var TextView.drawableLeft: Drawable?
    get() = compoundDrawables[0]
    set(value) {
        val compoundDrawables = compoundDrawables
        setCompoundDrawablesWithIntrinsicBounds(
            value,
            compoundDrawables[1],
            compoundDrawables[2],
            compoundDrawables[3]
        )
    }

fun TextView.setDrawableTop(@DrawableRes drawableRes: Int?) {
    drawableTop = drawableRes?.let { context.getDrawable(it) }
}

fun TextView.setDrawableTopAlpha(alpha: Int) {
    drawableTop?.mutateAlpha(alpha)
}

var TextView.drawableTop: Drawable?
    get() = compoundDrawables[1]
    set(value) {
        val compoundDrawables = compoundDrawables
        setCompoundDrawablesWithIntrinsicBounds(
            compoundDrawables[0],
            value,
            compoundDrawables[2],
            compoundDrawables[3]
        )
    }

fun TextView.setDrawableRight(@DrawableRes drawableRes: Int?) {
    drawableRight = drawableRes?.let { context.getDrawable(it) }
}

var TextView.drawableRight: Drawable?
    get() = compoundDrawables[2]
    set(value) {
        val compoundDrawables = compoundDrawables
        setCompoundDrawablesWithIntrinsicBounds(
            compoundDrawables[0],
            compoundDrawables[1],
            value,
            compoundDrawables[3]
        )
    }

fun TextView.setDrawableBottom(@DrawableRes drawableRes: Int?) {
    drawableBottom = drawableRes?.let { context.getDrawable(it) }
}

var TextView.drawableBottom: Drawable?
    get() = compoundDrawables[3]
    set(value) {
        val compoundDrawables = compoundDrawables
        setCompoundDrawablesWithIntrinsicBounds(
            compoundDrawables[0],
            compoundDrawables[1],
            compoundDrawables[2],
            value
        )
    }

/**
 * Apply a quantity string to the [TextView], with the patch of zero value.
 * @param resId the plurals resource identifier
 * @param zeroResId the (optional) string resource to invoke in case of zero value (patch android zero-resId bug)
 * @param args the varargs to apply to the string or plurals that is used
 * @param quantity the quantity to apply to the plurals
 */
fun TextView.setQuantityText(
    @PluralsRes resId: Int,
    @StringRes zeroResId: Int? = null,
    quantity: Int,
    vararg args: Any
) {
    wording = if (quantity == 0 && zeroResId != null) {
        resources.getString(zeroResId, *args)
    } else {
        resources.getQuantityString(resId, quantity, *args)
    }
}

fun TextView.clear() {
    wording = ""
}

// RadioGroup
fun RadioGroup.clear() = check(-1)

fun RadioGroup.optionAt(index: Int) = getChildAt(index) as RadioButton

fun Group.setOnClickListenerToViews(listener: () -> Unit) {
    referencedIds.forEach { rootView.findViewById<View>(it).setOnClickListener { listener() } }
}

/**
 * Create an Android pair of this shared element with the given transitionName (for ActivityOptions)
 */
infix fun View.into(transitionName: String): Pair<View, String> = Pair.create(this, transitionName)

/**
 * Enable or disable the subtree of the view
 */
fun View.deepEnable(enable: Boolean) {
    if (this is ViewGroup) {
        for (child in children) {
            child.deepEnable(enable)
        }
    }
    this.isEnabled = enable
}

fun EditText.setMaxLength(maxLength: Int) {
    val filterArray = arrayOfNulls<InputFilter>(1)
    filterArray[0] = InputFilter.LengthFilter(maxLength)
    this.filters = filterArray
}

fun EditText.setImeOption(option: Int) {
    this.imeOptions = option
    this.context.inputMethodManager.restartInput(this) // refresh action
}

fun View.setonClickDebounced(action: () -> Unit) {
    this.setOnClickListener(object : OnClickListenerTimeStamped() {
        override fun onClick(view: View?) {
            if (checkTimeStamp()) {
                lastClickTimeStamp = SystemClock.elapsedRealtime()
                action.invoke()
            }
        }
    })
}

abstract class OnClickListenerTimeStamped : OnClickListener {
    protected var lastClickTimeStamp: Long? = null

    protected fun checkTimeStamp(): Boolean {
        return lastClickTimeStamp?.let {
            val clickDiff = SystemClock.elapsedRealtime() - it
            clickDiff > DEBOUNCE_CLICK
        } ?: true
    }
}

@BindingAdapter("onClickDebounced")
fun setOnclickDebouncedBinded(view: View, onClickListener: OnClickListener?) {
    view.setonClickDebounced {
        onClickListener?.onClick(view)
    }
}
