package com.intermarche.moninter.ui.wine.matcha.configuration

import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.coroutineScope
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.ui.wine.matcha.data.MatchaShelfConfiguration
import com.intermarche.moninter.ui.wine.matcha.data.MatchaShelfItemJson
import com.intermarche.moninter.ui.wine.matcha.data.mapItem
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MatchaRemoteConfigRepository(
    private val remoteConfigContract: RemoteConfigContract,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val scope: CoroutineScope = ProcessLifecycleOwner.get().lifecycle.coroutineScope,
) {
    companion object {
        private const val MATCHA_REMOTE_CONFIG_KEY = "matcha"
    }

    var matchaSelfConfiguration: MatchaShelfConfiguration = MatchaShelfConfiguration()

    init {
        scope.launch(backgroundDispatcher) {
            readRemoteConfig()
            remoteConfigContract.onFetchFinished.filter { it.isSuccess }.onEach {
                readRemoteConfig()
            }.flowOn(backgroundDispatcher).launchIn(scope)
        }
    }

    private suspend fun readRemoteConfig() = withContext(backgroundDispatcher) {
        val shelfList = remoteConfigContract.getRemoteConfigStringSuspend(MATCHA_REMOTE_CONFIG_KEY)
            .mapCatching { jsonString ->
                GsonBuilder().create().fromJson<List<MatchaShelfItemJson>>(
                    jsonString,
                    object : TypeToken<List<MatchaShelfItemJson>>() {}.type,
                ).mapNotNull { it.mapItem() }
            }.getOrDefault(emptyList())
        matchaSelfConfiguration = MatchaShelfConfiguration(shelfList)
    }
}
