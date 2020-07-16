package com.intermarche.moninter.data.network.account.sav

import com.google.gson.Gson
import com.intermarche.moninter.data.cache.Cache
import com.intermarche.moninter.domain.sav.ContactFormTheme
import com.intermarche.moninter.domain.sav.SavContactFormRequest
import com.intermarche.moninter.domain.sav.SavRepository
import com.intermarche.moninter.domain.sav.SavTheme
import com.intermarche.moninter.domain.sav.SendMessageRequest
import io.reactivex.Completable
import io.reactivex.Single
import okhttp3.MediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.InputStream

class NetworkSavRepository(val savApi: SavApi, val cache: Cache<Array<SavTheme>>, val contactFormCache: Cache<Array<ContactFormTheme>>) : SavRepository {

    companion object {
        const val SAV_THEMES_CACHE_KEY = "SAV_THEMES_CACHE_KEY"
        const val SAV_CONTACT_FORM_CACHE_KEY = "SAV_CONTACT_FORM_CACHE_KEY"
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

    override fun getContactFormThemes(): Single<List<ContactFormTheme>> {
        val contactFormThemesCache = contactFormCache.get(SAV_CONTACT_FORM_CACHE_KEY)
        return contactFormThemesCache?.let {
            Single.just(it.toList())
        } ?: savApi.getContactFormThemes()
                .map {
                    it.contactFormThemesJson.map { contactThemeJson ->
                        contactThemeJson.toDomain()
                    }
                }.doOnSubscribe {
                    contactFormCache.drop(SAV_CONTACT_FORM_CACHE_KEY)
                }.doOnSuccess { contactFormCache.put(SAV_CONTACT_FORM_CACHE_KEY, it.toTypedArray()) }
    }

    override fun uploadContactForm(contactFormRequest: SavContactFormRequest, inputStream: InputStream?, filename: String?): Completable {
        var fileToSend: MultipartBody.Part? = null
        inputStream?.let {
            val requestFile = RequestBody.create(MediaType.parse("multipart/form-data"), inputStream.readBytes())
            fileToSend = MultipartBody.Part.createFormData("file", filename, requestFile)
        }
        return savApi.uploadContactForm(
                demand = RequestBody.create(
                        MediaType.parse("application/json"),
                        Gson().toJson(contactFormRequest.toJson())),
                file = fileToSend)
    }
}
