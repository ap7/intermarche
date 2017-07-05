package com.intermarche.moninter

import android.os.Bundle
import android.support.v7.app.AppCompatActivity
import kotlin.LazyThreadSafetyMode.NONE


abstract class BaseActivity(private val layoutId: Int = 0) : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (layoutId > 0) setContentView(layoutId)
    }

}
