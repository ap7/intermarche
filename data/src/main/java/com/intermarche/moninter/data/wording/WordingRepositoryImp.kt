package com.intermarche.moninter.data.wording

import android.annotation.SuppressLint
import com.google.gson.Gson
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.featureflipping.LocalFeatureFlipping
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.wording.WordingCache
import com.intermarche.moninter.domain.wording.WordingRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import timber.log.Timber

class WordingRepositoryImp(private val remoteConfigContract: RemoteConfigContract, val cache: Cache<WordingCache>) : WordingRepository {

    companion object {
        const val cacheKey = "wording"
        const val REMOTE_WORDING_KEY = "I18N"
        const val RESID_PREFIX = "#"
    }

    override fun getStringByName(name: String): String? {
        return if (LocalFeatureFlipping.isDisplayWordingIdEnabled()) {
            "$RESID_PREFIX$name"
        } else {
            cache.get(cacheKey)?.map?.get(name)
        }
    }

    @SuppressLint("CheckResult")
    override fun syncWording() {
        remoteConfigContract.getRemoteConfigString(REMOTE_WORDING_KEY)
                .subscribeOn(ItmSchedulers.io())
                .map {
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
                    cache.drop(cacheKey)
                    cache.put(cacheKey, it)
                    true
                }
                .observeOn(ItmSchedulers.mainThread())
                .subscribe({
                               Timber.d("sync wording $it")
                           },
                           {
                               Timber.e(it)
                           })


    }


}
