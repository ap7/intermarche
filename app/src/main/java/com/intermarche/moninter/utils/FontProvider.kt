package com.intermarche.moninter.utils

import android.content.Context
import android.graphics.Typeface
import com.intermarche.moninter.utils.FontProvider.FontType.INTER
import com.intermarche.moninter.utils.FontProvider.FontType.OPENSANS

object FontProvider {

    enum class FontType {
        INTER, OPENSANS
    }

    fun getFont(context: Context, type: FontType, style: Int): Typeface? {
        return when (type) {
            OPENSANS -> when (style) {
                Typeface.NORMAL -> Typeface.createFromAsset(context.assets, "fonts/open_sans/opensans_regular.ttf")
                Typeface.BOLD -> Typeface.createFromAsset(context.assets, "fonts/open_sans/opensans_bold.ttf")
                else -> null
            }
            INTER -> when (style) {
                Typeface.NORMAL -> Typeface.createFromAsset(context.assets, "fonts/intermarche/intermarche_regular.otf")
                Typeface.BOLD -> Typeface.createFromAsset(context.assets, "fonts/intermarche/intermarche_bold.otf")
                else -> null
            }
        }

    }
}
