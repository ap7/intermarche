package com.intermarche.moninter.data.search

import com.google.gson.Gson
import com.intermarche.moninter.domain.remoteconfig.RemoteConfigContract
import com.intermarche.moninter.domain.search.SuggestionConfig
import com.intermarche.moninter.domain.search.SuggestionsConfigRepository
import com.intermarche.moninter.ext.rx.ItmSchedulers
import io.reactivex.Observable

class SuggestionsConfigRepositoryImpl(private val remoteConfigContract: RemoteConfigContract) :
    SuggestionsConfigRepository {

    companion object {
        const val REMOTE_SEARCH_SUGGESTIONS_KEY = "searchCompletion"
    }

    override fun getSuggestionConfig(): Observable<List<SuggestionConfig>> {
        return remoteConfigContract.getRemoteConfigString(REMOTE_SEARCH_SUGGESTIONS_KEY)
            .subscribeOn(ItmSchedulers.io())
            .map {
                val suggestionRemoteConfig =
                    Gson().fromJson(it, SuggestionsRemoteConfig::class.java)
                suggestionRemoteConfig.toSuggestionConfig()
            }
    }
}
