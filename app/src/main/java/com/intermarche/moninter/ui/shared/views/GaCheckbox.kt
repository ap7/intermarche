package com.intermarche.moninter.ui.shared.views

import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatCheckBox
import com.intermarche.moninter.R
import com.intermarche.moninter.R.styleable
import com.intermarche.moninter.analytics.TagManager
import com.intermarche.moninter.ui.utils.databinding.isFullyVisible
import com.intermarche.moninter.utils.injector
import javax.inject.Inject

class GaCheckbox @JvmOverloads constructor(
    context: Context,
    attributeSet: AttributeSet? = null,
    defStyleAttr: Int = R.attr.checkboxStyle
) : AppCompatCheckBox(context, attributeSet, defStyleAttr) {

    var gaEventNameCheckbox: String? = null

    @Inject
    lateinit var tagManager: TagManager

    init {
        if (!::tagManager.isInitialized) {
            if (context is Activity) {
                context.injector.appComponent().inject(this)
            }
        }
        val attrs = attributeSet?.let {
            context.theme.obtainStyledAttributes(it, R.styleable.GaCheckbox, defStyleAttr, 0)
        }
        attrs?.let {
            gaEventNameCheckbox = it.getString(styleable.GaCheckbox_gaEventNameCheckbox)
        }
        setOnClickListener {
            gaEventNameCheckbox?.let {
                if (this.isFullyVisible()) {
                    tagManager.tagEvent(context, appellant = it, eventLabel = isChecked.toOpt())
                }
            }
        }
    }
}
