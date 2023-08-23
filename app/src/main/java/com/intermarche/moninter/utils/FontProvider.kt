package com.intermarche.moninter.utils

import android.content.Context
import android.graphics.Typeface
import com.intermarche.moninter.utils.FontProvider.FontType.INTER
import com.intermarche.moninter.utils.FontProvider.FontType.OPENSANS

object FontProvider {

    enum class FontType {
        INTER, OPENSANS
    }

    private var openSansNormal: Typeface? = null
    private var openSansBold: Typeface? = null
    private var openSansItalic: Typeface? = null
    private var interNormal: Typeface? = null
    private var interBold: Typeface? = null
    private var interDemi: Typeface? = null

    fun getFont(context: Context, type: FontType, style: Int): Typeface? {
        return when (type) {
            OPENSANS -> when (style) {
                Typeface.NORMAL -> openSansNormal ?: Typeface.createFromAsset(
                    context.assets,
                    "fonts/open_sans/opensans_regular.ttf",
                ).also { openSansNormal = it }
                Typeface.BOLD -> openSansBold ?: Typeface.createFromAsset(
                    context.assets,
                    "fonts/open_sans/opensans_bold.ttf",
                ).also { openSansBold = it }
                Typeface.ITALIC -> openSansItalic ?: Typeface.createFromAsset(
                    context.assets,
                    "fonts/open_sans/opensans_italic.ttf",
                ).also { openSansItalic = it }
                else -> null
            }
            INTER -> when (style) {
                Typeface.NORMAL -> interNormal ?: Typeface.createFromAsset(
                    context.assets,
                    "fonts/intermarche/intermarche_regular.otf",
                ).also { interNormal = it }
                Typeface.BOLD -> interBold ?: Typeface.createFromAsset(
                    context.assets,
                    "fonts/intermarche/intermarche_bold.otf",
                ).also { interBold = it }
                Typeface.ITALIC -> interDemi ?: Typeface.createFromAsset(
                    context.assets,
                    "fonts/intermarche/intermarche_demi.otf",
                ).also { interDemi = it }
                else -> null
            }
        }
    }
}

fun String.withFont(context: Context, fontType: FontProvider.FontType): CharSequence {
    return CustomTypefaceText(
        CustomTypefaceSpan(
            FontProvider.getFont(context, fontType, Typeface.NORMAL)!!,
            FontProvider.getFont(context, fontType, Typeface.BOLD)!!,
        ),
        this,
    )
}
