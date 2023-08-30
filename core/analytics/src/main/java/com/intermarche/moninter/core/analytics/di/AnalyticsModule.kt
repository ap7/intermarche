package com.intermarche.moninter.core.analytics.di

import android.content.Context
import com.google.gson.Gson
import com.intermarche.moninter.core.analytics.BuildConfig
import com.intermarche.moninter.core.analytics.TagLooper
import com.intermarche.moninter.core.analytics.data.batch.BatchTagSender
import com.intermarche.moninter.core.analytics.pdm.PDMParser
import com.intermarche.moninter.core.analytics.trackers.adjust.AdjustTagManager
import com.intermarche.moninter.core.analytics.trackers.batch.BatchTagManager
import com.intermarche.moninter.core.analytics.trackers.contentsquare.ContentSquareTagManager
import com.intermarche.moninter.core.analytics.trackers.google.FireBaseTagManager
import com.intermarche.moninter.core.analytics.trackers.pixie.PixieTagManager
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.UniqueIdGenerator
import com.intermarche.moninter.domain.dmp.DmpTagUseCase
import com.intermarche.moninter.tools.consent.ConsentManager
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class AnalyticsModule {
    @Provides
    @Singleton
    fun provideFireBaseTagManager(
        dmpTagUseCase: DmpTagUseCase,
        context: Context,
        consentManager: ConsentManager,
    ): FireBaseTagManager {
        return FireBaseTagManager(
            dmpTagUseCase,
            consentManager,
            context = context,
        )
    }

    @Provides
    @Singleton
    fun provideAdjustTagManager(
        onlinePreferences: OnlinePreferences,
        context: Context,
        consentManager: ConsentManager,
    ): AdjustTagManager {
        return AdjustTagManager(
            onlinePreferences,
            BuildConfig.DEBUG,
            context = context,
            consentManager = consentManager,
        )
    }

    @Provides
    @Singleton
    fun provideContentSquareTagManager(consentManger: ConsentManager) =
        ContentSquareTagManager(consentManger)

    @Singleton
    @Provides
    fun providePdmParser(gson: Gson, context: Context): PDMParser {
        return PDMParser(gson = gson, context = context)
    }

    @Singleton
    @Provides
    fun provideTagLooper() = TagLooper()

    @Provides
    @Singleton
    fun providePixieTagManager(
        context: Context,
        onlinePreferences: OnlinePreferences,
        gson: Gson,
        uniqueIdGenerator: UniqueIdGenerator,
    ): PixieTagManager {
        return PixieTagManager(
            context = context,
            onlinePreferences = onlinePreferences,
            gson = gson,
            uniqueIdGenerator = uniqueIdGenerator,
        )
    }

    @Provides
    @Singleton
    fun provideBatchTagSender(): BatchTagSender = BatchTagSender()

    @Provides
    @Singleton
    fun provideBatchTagManager(tagSender: BatchTagSender) = BatchTagManager(tagSender)
}
