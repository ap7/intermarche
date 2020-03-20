package com.intermarche.moninter.domain.wording

import android.content.res.Resources
import timber.log.Timber
import java.lang.Exception

interface WordingService {
    fun getStringByName(name: String): String
}

