package com.intermarche.moninter.tools.wording

import android.content.Context
import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import com.intermarche.moninter.di.DaggerComponentInjector
import com.intermarche.moninter.domain.wording.WordingRepository
import com.jcminarro.philology.PhilologyRepository
import javax.inject.Inject

object WordingServiceImp : WordingService() {
    fun getStringByName(name: String): String? {
        return wordingRepository.getStringByName(name)
    }

    fun getPlurals(key: String, quantityString: String): String? {
        // Try to get remote version with appropriate plural,
        // then fallback on "other" plural value (manage the "zero, two, few, many" cases)
        // and then fallback on non-plural value.
        return wordingRepository.getStringByName("${key}_$quantityString")
            ?: wordingRepository.getStringByName("${key}_other")
            ?: wordingRepository.getStringByName(key)
    }

    fun getStringI18N(resources: Resources, @StringRes stringRes: Int): String {
        return getStringByName(resources.getResourceEntryName(stringRes)) ?: resources.getString(
            stringRes
        )
    }

    fun getStringI18N(
        resources: Resources,
        @StringRes stringRes: Int,
        vararg formatArgs: Any
    ): String {
        return (
            getStringByName(resources.getResourceEntryName(stringRes)) ?: resources.getString(
                stringRes
            )
            ).format(*formatArgs)
    }

    private fun Int.getQuantityString(): String {
        return when (this) {
            0 -> "zero"
            1 -> "one"
            else -> "other"
        }
    }

    fun getQuantityStringI18N(
        resources: Resources,
        @PluralsRes pluralsRes: Int,
        quantity: Int
    ): String {
        val quantityString = quantity.getQuantityString()
        return getPlurals(resources.getResourceEntryName(pluralsRes), quantityString)
            ?: resources.getQuantityString(pluralsRes, quantity)
    }

    fun getQuantityStringI18N(
        resources: Resources,
        @PluralsRes pluralsRes: Int,
        quantity: Int,
        vararg formatArgs: Any
    ): String {
        return getQuantityStringI18N(resources, pluralsRes, quantity).format(*formatArgs)
    }
}

class PhilologyRepositoryImp(private val context: Context) : PhilologyRepository {

    companion object {
        private const val STRING_RES = "string"
        private const val PLURALS_RES = "plurals"
    }

    private val packageName by lazy { context.packageName }
    override fun getText(key: String): CharSequence? {
        if (key.isBlank() || getResId(key).isInvalidAndroidResource()) return null
        return WordingServiceImp.getStringByName(key)
    }

    private fun getResId(key: String): Int {
        return kotlin.runCatching {
            context.resources.getIdentifier(key, STRING_RES, packageName)
        }.getOrElse { -1 }
    }

    override fun getPlural(key: String, quantityString: String): CharSequence? {
        val pluralsId = kotlin.runCatching {
            context.resources.getIdentifier(key, PLURALS_RES, packageName)
        }.getOrElse { -1 }
        if (key.isBlank() || pluralsId.isInvalidAndroidResource()) return null
        return WordingServiceImp.getPlurals(key, quantityString)
    }

    private fun Int.isInvalidAndroidResource() = this <= 0
}

abstract class WordingService {
    @Inject
    lateinit var wordingRepository: WordingRepository
    fun init(injector: DaggerComponentInjector) {
        injector.appComponent().inject(this)
    }

    fun syncWording() {
        wordingRepository.syncWording()
    }
}
