package com.intermarche.moninter.tools.wording

import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.domain.wording.WordingRepository
import javax.inject.Inject

object WordingServiceImp : WordingService() {

    fun getStringByName(name: String): String {
        return wordingRepository.getStringByName(name) ?: ""

    }


}

abstract class WordingService {
    @Inject lateinit var wordingRepository: WordingRepository
    fun init(injector: DaggerComponentInjector) {
        injector.appComponent().inject(this)
    }

    fun syncWording() {
        wordingRepository.syncWording()
    }
}

