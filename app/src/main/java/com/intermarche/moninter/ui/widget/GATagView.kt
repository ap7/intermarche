package com.intermarche.moninter.ui.widget

import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.view.ContextThemeWrapper
import android.view.View
import android.view.View.OnClickListener
import androidx.appcompat.widget.AppCompatTextView
import com.intermarche.moninter.R
import com.intermarche.moninter.core.analytics.TagManager
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

open class GATagTextView @JvmOverloads constructor(
    context: Context,
    attributeSet: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AppCompatTextView(context, attributeSet, defStyleAttr) {
    var eventLabel: String? = null
    var eventName: String? = null

    init {
        val eventParams = GATAGUtils.getEventParams(context, defStyleAttr, attributeSet)
        eventLabel = eventParams.first
        eventName = eventParams.second
    }

    override fun setOnClickListener(l: OnClickListener?) {
        if (l !is GaClickListener) {
            super.setOnClickListener(GATAGUtils.warpClickListener(l))
        }
    }
}

class GATAGUtils {
    companion object {
        fun getEventParams(
            context: Context,
            defStyleAttr: Int,
            attributeSet: AttributeSet?,
        ): Pair<String?, String?> {
            val attrs = attributeSet?.let {
                context.theme.obtainStyledAttributes(it, R.styleable.GaEvent, defStyleAttr, 0)
            }
            return (
                attrs?.getString(R.styleable.GaEvent_eventLabel) to attrs?.getString(
                    R.styleable.GaEvent_eventName,
                )
                )
        }

        fun warpClickListener(l: OnClickListener?): GaClickListener {
            return object : GaClickListener() {
                override fun onClick(v: View?) {
                    super.onClick(v)
                    l?.onClick(v)
                }
            }
        }
    }
}

open class GaClickListener() : View.OnClickListener {
    @Inject
    lateinit var tagManager: TagManager
    override fun onClick(v: View?) {
        if (v != null) {
            val eventParams: Pair<String?, String?>? = when (v) {
                is GATagTextView -> v.eventLabel to v.eventName
                else -> null
            }
            val eventLabel = eventParams?.first
            val eventName = eventParams?.second
            if (eventLabel != null && eventName != null) {
                if (!::tagManager.isInitialized) {
                    // When a view has the android:theme attribute, it doesn't use its activity's context directly.
                    // Instead, the android framework will "wrap" the activity's context in a ContextThemeWrapper in order to modify the view's theme.
                    // To access the activity from this wrapper, you'll have to "unwrap" it using baseContext

                    val context =
                        if (v.context !is Activity && v.context is ContextThemeWrapper) (v.context as ContextThemeWrapper).baseContext else v.context
                    if (context is Activity) {
                        context.injector.appComponent().inject(this)
                    }
                    tagManager.tagEvent(
                        appellant = eventName,
                        eventLabel = eventLabel,
                    )
                } else {
                    tagManager.tagEvent(
                        appellant = eventName,
                        eventLabel = eventLabel,
                    )
                }
            }
        }
    }
}
