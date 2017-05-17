package com.intermarche.moninter

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.View

inline fun <reified T> Context.intentFor() = Intent(this, T::class.java)
inline fun <reified T : Activity> Context.startActivity() = startActivity(intentFor<T>())

inline fun <reified T : View?> Activity.bindView(viewId: Int): Lazy<T> = lazy(LazyThreadSafetyMode.NONE) { findViewById(viewId) as T }