package com.intermarche.moninter.data.network.account.sav

import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.sav.SavRepository
import com.intermarche.moninter.domain.sav.SavTheme
import com.intermarche.moninter.domain.sav.SendMessageRequest
import io.reactivex.Single

class NetworkSavRepository(val savApi: SavApi, val cache: Cache<Array<SavTheme>>) : SavRepository {

    companion object {
        const val SAV_THEMES_CACHE_KEY = "SAV_THEMES_CACHE_KEY"
    }

    override fun sendMessageToSav(clientId: String, sendMessageRequest: SendMessageRequest) =
            savApi.sendMessageToSav(clientId = clientId, sendMessageRequestJson = sendMessageRequest.toSendMessageRequestJson())

    override fun getThemesForSav(): Single<List<SavTheme>> {
        val savThemes = cache.get(SAV_THEMES_CACHE_KEY)
        return if (savThemes != null) {
            Single.just(savThemes.toList())
        } else savApi.getThemesForSav()
                .map {
                    it.listSavThemeJson.map { savTheme ->
                        savTheme.toSavTheme()
                    }
                }.doOnSubscribe {
                    cache.drop(SAV_THEMES_CACHE_KEY)
                }.doOnSuccess { cache.put(SAV_THEMES_CACHE_KEY, it.toTypedArray()) }
    }
}