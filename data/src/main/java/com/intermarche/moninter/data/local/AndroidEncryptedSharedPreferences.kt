package com.intermarche.moninter.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.intermarche.moninter.data.local.AndroidSharedPreferencesStorage.Companion.COMMUN_SHAREDPREF_FILENAME
import com.intermarche.moninter.domain.SecuredSharedPref
import com.intermarche.moninter.tools.log.ExceptionReporter
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

@OptIn(DelicateCoroutinesApi::class)
@Suppress("GlobalCoroutineUsage")
class AndroidEncryptedSharedPreferences(
    context: Context,
    exceptionReporter: ExceptionReporter,
    private val authStateKey: String,
) : SecuredSharedPref {

    companion object {
        private const val FILENAME = "itm_shared_prefs"
        private const val MIGRATION_DONE_KEY = "shared_pref_migration"
    }

    private val lock = ReentrantReadWriteLock()

    private val securedSharedPref: SharedPreferences by lazy {
        kotlin.runCatching {
            val masterKey =
                MasterKey
                    .Builder(context)
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build()
            EncryptedSharedPreferences.create(
                context,
                FILENAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
            )
        }.getOrElse {
            exceptionReporter.reportException(EncryptedSharedPrefException(it))
            context.getSharedPreferences(FILENAME, Context.MODE_PRIVATE)
        }
    }

    private val communSharedPref by lazy {
        context.getSharedPreferences(COMMUN_SHAREDPREF_FILENAME, Context.MODE_PRIVATE)
    }

    init {
        GlobalScope.launch(Dispatchers.IO) {
            manageMigration()
        }
    }

    private fun manageMigration() {
        lock.write {
            if (!getBoolean(MIGRATION_DONE_KEY, false)) {
                if (communSharedPref.contains(authStateKey) &&
                    !contains(authStateKey)
                ) {
                    communSharedPref.getString(authStateKey, null)?.let {
                        save(authStateKey, it)
                        communSharedPref.edit {
                            remove(authStateKey)
                        }
                    }
                }
                save(MIGRATION_DONE_KEY, true)
            }
        }
    }

    override fun get(key: String): String? {
        lock.read {
            return securedSharedPref.getString(key, null)
        }
    }

    override fun getLong(key: String): Long {
        lock.read {
            return securedSharedPref.getLong(key, 0)
        }
    }

    override fun save(key: String, value: String) {
        lock.write {
            securedSharedPref.edit {
                putString(key, value)
            }
        }
    }

    override fun save(key: String, value: Long) {
        lock.write {
            securedSharedPref.edit {
                putLong(key, value)
            }
        }
    }

    override fun contains(key: String): Boolean {
        lock.read {
            return securedSharedPref.contains(key)
        }
    }

    override fun remove(key: String) {
        lock.write {
            securedSharedPref.edit {
                remove(key)
            }
        }
    }

    override fun getSet(key: String): Set<String> = lock.read {
        securedSharedPref.getStringSet(key, emptySet()) as Set<String>
    }

    override fun addToSet(key: String, value: String) {
        lock.write {
            val newSet = getSet(key) + value
            securedSharedPref.edit {
                putStringSet(key, newSet)
            }
        }
    }

    override fun save(key: String, value: Set<String>) {
        lock.write {
            securedSharedPref.edit {
                putStringSet(key, value)
            }
        }
    }

    override fun clear() {
        lock.write {
            securedSharedPref.edit {
                clear()
            }
        }
    }

    override fun save(key: String, value: Boolean) {
        lock.write {
            securedSharedPref.edit {
                putBoolean(key, value)
            }
        }
    }

    override fun getBoolean(key: String, default: Boolean): Boolean {
        lock.read {
            return securedSharedPref.getBoolean(key, default)
        }
    }

    private class EncryptedSharedPrefException(throwable: Throwable) : Throwable(throwable)
}
