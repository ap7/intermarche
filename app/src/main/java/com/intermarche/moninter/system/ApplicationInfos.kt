package com.intermarche.moninter.system

import android.content.Context
import android.content.pm.PackageManager
import timber.log.Timber

class ApplicationInfos(context: Context) {

    var versionName: String = ""
        private set
    var versionCode: Int = 0
        private set

    init {
        try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            versionName = packageInfo.versionName
            versionCode = packageInfo.versionCode
        } catch (e: PackageManager.NameNotFoundException) {
            Timber.w(e)
        }
    }
}