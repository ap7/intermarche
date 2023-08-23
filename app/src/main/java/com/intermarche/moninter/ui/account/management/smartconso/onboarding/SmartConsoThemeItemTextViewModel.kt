package com.intermarche.moninter.ui.account.management.smartconso.onboarding

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Spannable
import android.text.SpannableString
import android.text.style.DynamicDrawableSpan
import android.text.style.ImageSpan
import android.text.style.StyleSpan
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import com.intermarche.moninter.BR
import com.intermarche.moninter.R
import com.intermarche.moninter.domain.score.SmartConsoPreferencesThemes
import com.intermarche.moninter.ui.utils.databinding.AutobindedViewModel
import com.intermarche.moninter.utils.convertDpToPixel

abstract class BaseSmartConsoThemeItemViewModel(
    val theme: SmartConsoPreferencesThemes,
    override val layout: Int,
) : AutobindedViewModel {
    override val variable: Int = BR.model
}

class SmartConsoThemeItemTextViewModel(
    theme: SmartConsoPreferencesThemes,
    layout: Int = R.layout.smart_conso_theme_text_layout,
) : BaseSmartConsoThemeItemViewModel(layout = layout, theme = theme)

class SmartConsoThemeImageItemViewModel(
    theme: SmartConsoPreferencesThemes,
    layout: Int = R.layout.smart_conso_theme_image_layout,
) : BaseSmartConsoThemeItemViewModel(layout = layout, theme = theme) {
    val themePicto = theme.getPictoTheme()
    val colorFilter = Color.parseColor("#d8d8d8")
}

@BindingAdapter("textTheme")
fun setTextTheme(textView: TextView, theme: SmartConsoPreferencesThemes) {
    val span = SpannableString("   ${theme.name}\n${theme.description ?: ""}")
    ContextCompat.getDrawable(textView.context, R.drawable.ic_theme_text)?.apply {
        val bullet = this
        if (bullet is GradientDrawable) {
            bullet.setColor(Color.parseColor(theme.color))
        }
        bullet.setBounds(
            0,
            0,
            textView.context.convertDpToPixel(10),
            textView.context.convertDpToPixel(10),
        )
        span.setSpan(
            ImageSpan(bullet, DynamicDrawableSpan.ALIGN_BASELINE),
            0,
            1,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )
        span.setSpan(
            StyleSpan(Typeface.BOLD),
            2,
            theme.name.length + 4,
            Spannable.SPAN_EXCLUSIVE_EXCLUSIVE,
        )

        textView.text = span
    }
}

fun SmartConsoPreferencesThemes.getPictoTheme(): Int? {
    return when (themeId) {
        0 -> R.drawable.ic_smart_conso_connaisance
        1 -> R.drawable.ic_smart_conso_theme_assiette
        2 -> R.drawable.ic_smart_conso_valeurs
        else -> null
    }
}
