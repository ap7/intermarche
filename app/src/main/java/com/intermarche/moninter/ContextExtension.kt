package com.intermarche.moninter

import android.app.Activity
import android.content.Context
import android.content.Intent

inline fun <reified T> Context.intentFor() = Intent(this, T::class.java)
inline fun <reified T : Activity> Context.startActivity() = startActivity(intentFor<T>())