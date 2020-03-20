package com.intermarche.moninter.domain.wording

import android.content.res.Resources
import timber.log.Timber
import java.lang.Exception

class WordingServiceImp(private val androidResources: Resources?, private val wordingRepository: WordingRepository, private val packageName: String) : WordingService {

    override fun getStringByName(name: String): String {
        return wordingRepository.getStringByName(name) ?: getStringFromResourcesName(name)

    }

    private fun getStringFromResourcesName(name: String): String {
        return try {
            androidResources?.getString(androidResources.getIdentifier(name, "string", packageName))
                    ?: ""
        } catch (e: Exception) {
            Timber.e("getStringFromResourcesName $e")
            ""
        }
    }

}