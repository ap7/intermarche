package com.intermarche.moninter.data.local.product

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.intermarche.moninter.domain.product.ProductLocalPreferences

class ProductLocalSharedPreferences(application: Application) : ProductLocalPreferences {

    companion object {
        const val PREFS_NAME = "PRODUCT_LOCAL_PREFERENCES"

        const val USUAL_PRODUCTS_TUTO = "USUAL_PRODUCTS_TUTO"
        const val SUBSTITUTION_TUTO = "SUBSTITUTION_TUTO"
    }

    private val preferences: SharedPreferences = application.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    //TODO test
    override var userHasClosedSubstitutionTutorial: Boolean
        get() = preferences.getBoolean(SUBSTITUTION_TUTO, false)
        set(value) = preferences.edit()
                .putBoolean(SUBSTITUTION_TUTO, value)
                .apply()

    override var userHasClosedUsualProductsTutorial: Boolean
        get() = preferences.getBoolean(USUAL_PRODUCTS_TUTO, false)
        set(value) = preferences.edit()
                .putBoolean(USUAL_PRODUCTS_TUTO, value)
                .apply()
}