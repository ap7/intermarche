package com.intermarche.moninter.ui.mobileLanding

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.TextView
import androidx.databinding.BindingAdapter
import androidx.databinding.ObservableField
import androidx.databinding.ObservableInt
import com.intermarche.moninter.BR
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItem
import com.intermarche.moninter.domain.mobileLanding.MobileLandingItemStyle
import com.intermarche.moninter.tools.databinding.ObservableString
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.ui.utils.toColor
import com.intermarche.moninter.utils.FontProvider
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber

class MobileLandingItemViewHolder(
    val item: MobileLandingItem,
    private val onTileClicked: ((MobileLandingItem) -> Unit)? = null,
    override val layout: Int = R.layout.mobile_landing_header_tile,
    override val variable: Int = BR.model,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : AutobindedViewModel {

    val imageUrl = BuildConfig.CDN_URL + item.value
    val textColor: ObservableInt =
        ObservableInt(item.colorText?.toColor(Color.BLACK) ?: Color.BLACK)

    val ctaColor: ObservableField<Int?> = ObservableField(item.color?.toColor(R.color.primary))
    fun onCTAClicked() {
        onTileClicked?.invoke(item)
    }

    private val coroutineScope = CoroutineScope(Dispatchers.Main)
    val text: ObservableString = ObservableString("")

    init {
        coroutineScope.launch {
            text.set(
                item.setSubTextAndReplace(backgroundDispatcher),
            )
        }
    }

    fun getFontFamily(context: Context): Typeface? {
        return if (item.type == MobileLandingItem.Type.HEADER || item.type ==
            MobileLandingItem.Type.HEADER_TITLE
        ) {
            FontProvider.getFont(
                context,
                FontProvider.FontType.OPENSANS,
                Typeface.BOLD,
            )
        } else {
            when (item.style?.fontWegiht) {
                MobileLandingItemStyle.FontWeight.BOLD -> FontProvider.getFont(
                    context,
                    FontProvider.FontType.OPENSANS,
                    Typeface.BOLD,
                )
                MobileLandingItemStyle.FontWeight.REGULAR -> FontProvider.getFont(
                    context,
                    FontProvider.FontType.OPENSANS,
                    Typeface.NORMAL,
                )
                MobileLandingItemStyle.FontWeight.ITALIC -> FontProvider.getFont(
                    context,
                    FontProvider.FontType.OPENSANS,
                    Typeface.ITALIC,
                )
                else -> FontProvider.getFont(
                    context,
                    FontProvider.FontType.OPENSANS,
                    Typeface.NORMAL,
                )
            }
        }
    }

    override fun onCleared() {
        coroutineScope.cancel()
        super.onCleared()
    }
}

data class MobileLandingDividerItemViewHolder(
    private val item: MobileLandingItem,
    override val layout: Int = R.layout.mobile_landing_divder,
    override val variable: Int = BR.model,
) : AutobindedViewModel {
    val color = item.style?.color?.toColor(defaultColor = R.color.outline)
}

suspend fun MobileLandingItem.setSubTextAndReplace(backgroundDispatcher: CoroutineDispatcher): String {
    return withContext(backgroundDispatcher) {
        var text = this@setSubTextAndReplace.value
        this@setSubTextAndReplace.subTexts?.forEach {
            val textColor = it.style.color
            val htmlTag = it.style.fontWegiht?.htmlTag ?: ""
            val textToReplace = if (htmlTag.isNotBlank()) {
                if (textColor != null) {
                    "<font color=\"${textColor}\"><$htmlTag>${it.text}</$htmlTag></font>"
                } else {
                    "<$htmlTag>${it.text}</$htmlTag>"
                }
            } else {
                if (textColor != null) {
                    "<font color=\"${textColor}\">${it.text}</font>"
                } else {
                    ""
                }
            }
            Timber.e("textContient\n ${it.text}\n ${text.contains(it.text)}")
            text = text.replace(it.text, textToReplace)
        }
        text
    }
}

@BindingAdapter("textAlignmentMobileLanding")
fun setTextAlignmentMobileLanding(textView: TextView, item: MobileLandingItem) {
    when (item.style?.textAlignment) {
        MobileLandingItemStyle.TextAlignment.START -> textView.gravity = Gravity.START
        MobileLandingItemStyle.TextAlignment.CENTER -> textView.gravity = Gravity.CENTER
        MobileLandingItemStyle.TextAlignment.END -> textView.gravity = Gravity.END
        null -> {
            Gravity.START
        }
    }
}
