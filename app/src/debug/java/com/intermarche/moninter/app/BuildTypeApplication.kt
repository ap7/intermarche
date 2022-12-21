package com.intermarche.moninter.app

import android.app.Application
import com.google.android.gms.common.util.ProcessUtils
import com.google.firebase.FirebaseApp
import com.intermarche.moninter.ext.rx.ItmSchedulers
import com.intermarche.moninter.tools.debugger.DebuggerToolFactory
import io.reactivex.Completable

abstract class BuildTypeApplication : Application() {

    companion object {
        private const val RESTART_APPLICATION_PROCESS_NAME = "RestartApplicationProcess"
    }

    override fun onCreate() {
        super.onCreate()

        if (ProcessUtils.getMyProcessName()?.contains(RESTART_APPLICATION_PROCESS_NAME) == true) {
            FirebaseApp.initializeApp(this)
        } else {
            Completable.fromCallable {
                DebuggerToolFactory().create(this).initDebugTools()
            }.subscribeOn(ItmSchedulers.io()).subscribe()
        }
    }
}
