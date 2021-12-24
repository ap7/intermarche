package com.intermarche.moninter.domain.search

import io.reactivex.Observable

interface SuggestionsConfigRepository {
    fun getSuggestionConfig(): Observable<List<SuggestionConfig>>
}
