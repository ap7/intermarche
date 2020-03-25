package com.intermarche.moninter.data.wording

import android.annotation.SuppressLint
import com.google.gson.Gson
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.wording.WordingCache
import com.intermarche.moninter.domain.wording.WordingRepository
import io.reactivex.Observable
import timber.log.Timber

class WordingRepositoryImp(private val remoteConfigContract: RemoteConfigContract, val cache: Cache<WordingCache>) : WordingRepository {
    override fun getStringByName(name: String): String? {
        return cache.get(cacheKey)?.map?.get(name)
    }

    companion object {
        const val cacheKey = "wording"
        const val REMOTE_WORDING_KEY = "I18N"
    }

    @SuppressLint("CheckResult")
    override fun syncWording() {
        remoteConfigContract.fetchRemoteString(REMOTE_WORDING_KEY)
                .map {
                    Timber.e("syncWording $it")
                    return@map Gson().fromJson(it, Map::class.java)
                }
                .map {
                    val map: MutableMap<String, String> = mutableMapOf()
                    it.forEach { entry ->
                        val key = entry.key
                        val value = entry.value
                        if (key is String && value is String) map[key] = value
                    }
                    return@map WordingCache(map)
                }
                .map {
                    Timber.e("wording setted")
                    cache.drop(cacheKey)
                    cache.put(cacheKey, it)
                    true
                }
                .subscribe({
                               Timber.e("sync wording $it")
                           },
                           {
                               Timber.e(it)
                           })


    }


}