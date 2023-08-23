package com.intermarche.moninter.tools.debugger

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Process
import kotlin.system.exitProcess

class RestartApplicationActivity : Activity() {

    companion object {

        private const val EXTRA_KILL_PROCESS_KEY = "KILL_PROCESS_KEY"
        private const val EXTRA_APPLICATION_PACKAGE_KEY = "APPLICATION_PACKAGE_KEY"
        private const val NO_PID = -1
        fun restartApplication(
            context: Context,
            applicationPackageName: String,
            killProcessPid: Int,
        ) {
            val intent = Intent(context, RestartApplicationActivity::class.java).apply {
                putExtra(EXTRA_APPLICATION_PACKAGE_KEY, applicationPackageName)
                putExtra(EXTRA_KILL_PROCESS_KEY, killProcessPid)
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED,
                )
            }
            context.startActivity(intent)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val applicationPackageName = intent?.getStringExtra(EXTRA_APPLICATION_PACKAGE_KEY)
        intent?.getIntExtra(EXTRA_KILL_PROCESS_KEY, NO_PID)
            ?.takeIf { it > NO_PID }
            ?.run {
                Process.killProcess(this)
                restartApplication(applicationPackageName)
                Process.killProcess(Process.myPid())
                exitProcess(Process.SIGNAL_KILL)
            }
    }

    private fun restartApplication(applicationPackageName: String?) {
        applicationPackageName?.let {
            applicationContext.packageManager.getLaunchIntentForPackage(it)
                ?.let { intent ->
                    intent.addCategory(Intent.CATEGORY_LAUNCHER)
                    intent.addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED,
                    )
                    applicationContext.startActivity(intent)
                }
        }
    }
}
