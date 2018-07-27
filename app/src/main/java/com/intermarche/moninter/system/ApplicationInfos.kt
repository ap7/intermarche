package com.intermarche.moninter.system

import android.content.Context
import android.content.pm.PackageManager
import com.intermarche.moninter.BuildConfig
import timber.log.Timber

class ApplicationInfos(context: Context) {

    var versionName: String = ""
        private set
    var versionCode: Int = 0
        private set

    init {
        try {
            val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            versionName = BuildConfig.HEADER_VERSION
            versionCode = packageInfo.versionCode
        } catch (e: PackageManager.NameNotFoundException) {
            Timber.w(e)
        }
    }
}
