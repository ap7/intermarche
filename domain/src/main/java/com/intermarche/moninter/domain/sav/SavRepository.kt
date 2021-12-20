package com.intermarche.moninter.domain.sav

import com.intermarche.moninter.domain.store.Store
import com.intermarche.moninter.domain.store.StoreAutocomplete
import io.reactivex.Completable
import io.reactivex.Observable
import io.reactivex.Single
import java.io.File
import java.io.InputStream

interface SavRepository {
    fun sendMessageToSav(clientId: String, sendMessageRequest: SendMessageRequest): Completable

    fun getThemesForSav(): Single<List<SavTheme>>

    fun getContactFormThemes(): Single<List<ContactFormTheme>>

    fun uploadContactForm(contactFormRequest: SavContactFormRequest, inputStream: InputStream?, filename: String?): Completable

    fun getPdvForSav(request: String): Single<List<StoreAutocomplete>>
}
