package com.intermarche.moninter.system

import android.content.Context
import android.content.Intent
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import androidx.annotation.RequiresApi
import com.intermarche.moninter.R

/**
 * Factory that creates the shortcut menu with "dynamic" mode
 */
class ShortcutFactory {

    fun createShortcuts(context: Context) {
        if (VERSION.SDK_INT >= VERSION_CODES.N_MR1) {
            val shortcutManager =
                context.getSystemService<ShortcutManager>(ShortcutManager::class.java)

            shortcutManager?.dynamicShortcuts = listOf(
                createLoyaltyShortcut(context),
                createBasketShortcut(context),
                createPromotionsShortcut(context),
                createSearchShortcut(context),
                createShelvesShortcut(context),
            )
        }
    }

    @RequiresApi(VERSION_CODES.N_MR1)
    fun createLoyaltyShortcut(context: Context): ShortcutInfo {
        return ShortcutInfo.Builder(context, "loyalty")
            .setShortLabel(context.getString(R.string.shortcut_fid_label_short))
            .setLongLabel(context.getString(R.string.shortcut_fid_label_long))
            .setIcon(Icon.createWithResource(context, R.drawable.ic_shortcut_loyalty))
            .setIntent(
                Intent(context, ShortcutInterceptorActivity::class.java).apply {
                    action = ShortcutToIntentMapper.SHORTCUT_ACTION_LOYALTY
                },
            )
            .build()
    }

    @RequiresApi(VERSION_CODES.N_MR1)
    fun createShelvesShortcut(context: Context): ShortcutInfo {
        return ShortcutInfo.Builder(context, "shelves")
            .setShortLabel(context.getString(R.string.shortcut_shelf_label_short))
            .setLongLabel(context.getString(R.string.shortcut_shelf_label_long))
            .setIcon(Icon.createWithResource(context, R.drawable.ic_shortcut_shelves))
            .setIntent(
                Intent(context, ShortcutInterceptorActivity::class.java).apply {
                    action = ShortcutToIntentMapper.SHORTCUT_ACTION_SHELF
                },
            )
            .build()
    }

    @RequiresApi(VERSION_CODES.N_MR1)
    fun createPromotionsShortcut(context: Context): ShortcutInfo {
        return ShortcutInfo.Builder(context, "promotions")
            .setShortLabel(context.getString(R.string.shortcut_promo_label_short))
            .setLongLabel(context.getString(R.string.shortcut_promo_label_long))
            .setIcon(Icon.createWithResource(context, R.drawable.ic_shortcut_promotion))
            .setIntent(
                Intent(context, ShortcutInterceptorActivity::class.java).apply {
                    action = ShortcutToIntentMapper.SHORTCUT_ACTION_PROMO
                },
            )
            .build()
    }

    @RequiresApi(VERSION_CODES.N_MR1)
    fun createSearchShortcut(context: Context): ShortcutInfo {
        return ShortcutInfo.Builder(context, "search")
            .setShortLabel(context.getString(R.string.shortcut_search_label_short))
            .setLongLabel(context.getString(R.string.shortcut_search_label_long))
            .setIcon(Icon.createWithResource(context, R.drawable.ic_shortcut_search))
            .setIntent(
                Intent(context, ShortcutInterceptorActivity::class.java).apply {
                    action = ShortcutToIntentMapper.SHORTCUT_ACTION_SEARCH
                },
            )
            .build()
    }

    @RequiresApi(VERSION_CODES.N_MR1)
    fun createBasketShortcut(context: Context): ShortcutInfo {
        return ShortcutInfo.Builder(context, "basket")
            .setShortLabel(context.getString(R.string.shortcut_basket_label_short))
            .setLongLabel(context.getString(R.string.shortcut_basket_label_long))
            .setIcon(Icon.createWithResource(context, R.drawable.ic_shortcut_basket))
            .setIntent(
                Intent(context, ShortcutInterceptorActivity::class.java).apply {
                    action = ShortcutToIntentMapper.SHORTCUT_ACTION_BASKET
                },
            )
            .build()
    }
}
