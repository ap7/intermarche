package com.intermarche.moninter.ui.home

import android.content.Intent
import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import com.google.gson.Gson
import com.intermarche.moninter.data.AndroidSharedPreferencesStorage
import com.intermarche.moninter.data.UserPreferences
import com.intermarche.moninter.data.store.Store
import com.intermarche.moninter.ui.account.SignUpActivity
import com.intermarche.moninter.ui.store.StoreLocatorActivity
import org.parceler.Parcels
import kotlin.LazyThreadSafetyMode.NONE

class SplashScreenActivity : AppCompatActivity() {

    private val userPreferences by lazy(NONE) { UserPreferences(AndroidSharedPreferencesStorage(this), Gson()) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (userPreferences.containsStore()) {
            SignUpActivity.start(this, userPreferences.getStore()!!)
            finish()
        } else {
            StoreLocatorActivity.startForResult(this, 1)
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == RESULT_OK) {
            val store = Parcels.unwrap<Store>(data?.getParcelableExtra(StoreLocatorActivity.EXTRA_STORE))
            SignUpActivity.start(this, store)
        }
        finish()
    }
}