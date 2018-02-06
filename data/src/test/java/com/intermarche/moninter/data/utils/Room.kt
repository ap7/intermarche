package com.intermarche.moninter.data.utils

import android.arch.persistence.room.Room
import com.intermarche.moninter.data.local.MonInterDatabase
import org.robolectric.RuntimeEnvironment

fun createDatabase(): MonInterDatabase = Room.inMemoryDatabaseBuilder(
        RuntimeEnvironment.application,
        MonInterDatabase::class.java)
        .allowMainThreadQueries()
        .build()