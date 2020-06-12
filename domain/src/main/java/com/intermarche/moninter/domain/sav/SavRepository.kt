package com.intermarche.moninter.domain.sav

import io.reactivex.Completable
import io.reactivex.Single
import java.io.File

interface SavRepository {
    fun sendMessageToSav(clientId: String, sendMessageRequest: SendMessageRequest): Completable

    fun getThemesForSav(): Single<List<SavTheme>>

    fun getContactFormThemes(): Single<List<ContactFormTheme>>

    fun uploadContactForm(file: File): Completable
}
