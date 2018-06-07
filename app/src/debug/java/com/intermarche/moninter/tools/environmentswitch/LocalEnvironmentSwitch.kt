package com.intermarche.moninter.tools.environmentswitch

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import com.intermarche.moninter.BuildConfig
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.INT
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.PREPROD
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.PROD
import com.intermarche.moninter.tools.environmentswitch.EnvironmentEnum.QA
import com.intermarche.moninter.utils.safeValueOf

object LocalEnvironmentSwitch : EnvironmentSwitch {

    private lateinit var sharedPreferences: SharedPreferences

    fun init(application: Application) {
        sharedPreferences = application.getSharedPreferences(ENVIRONMENT_KEY, Context.MODE_PRIVATE)
    }

    override fun selectedEnvironment(): EnvironmentEnum = sharedPreferences.all.filter { it.value as Boolean }
            .keys.firstOrNull()?.let { safeValueOf<EnvironmentEnum>(it) } ?: defaultEnvironment()

    override fun updateSelectedEnvironment(environment: Environment) {
        sharedPreferences.all.keys.forEach {
            saveEnvironmentInSharedPref(Environment(safeValueOf<EnvironmentEnum>(it) ?: PROD, false))
        }
        saveEnvironmentInSharedPref(environment)
    }

    private fun saveEnvironmentInSharedPref(environment: Environment) = sharedPreferences.edit().putBoolean(environment.env.name, environment.isActivated).apply()

    private fun defaultEnvironment() : EnvironmentEnum{
        return when(BuildConfig.BUILD_TYPE) {
            "debug" -> INT
            "latest" -> QA
            "delivery" -> PREPROD
            else -> PROD
        }
    }
}

private const val ENVIRONMENT_KEY = "ENVIRONMENT"

