package com.intermarche.moninter.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.intermarche.moninter.domain.SecuredSharedPref
import com.intermarche.moninter.tools.log.ExceptionReporter
import java.util.concurrent.locks.ReentrantReadWriteLock
import kotlin.concurrent.read
import kotlin.concurrent.write

class AndroidEncryptedSharedPreferences(
    context: Context,
    exceptionReporter: ExceptionReporter
) : SecuredSharedPref {

    companion object {
        private const val FILENAME = "itm_shared_prefs"
    }

    private val lock = ReentrantReadWriteLock()

    private val sharedPref: SharedPreferences by lazy {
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
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }.getOrElse {
            exceptionReporter.reportException(EncryptedSharedPrefException(it))
            context.getSharedPreferences(FILENAME, Context.MODE_PRIVATE)
        }
    }

    override fun get(key: String): String? {
        lock.read {
            return sharedPref.getString(key, null)
        }
    }

    override fun getLong(key: String): Long {
        lock.read {
            return sharedPref.getLong(key, 0)
        }
    }

    override fun save(key: String, value: String) {
        lock.write {
            sharedPref.edit {
                putString(key, value)
            }
        }
    }

    override fun save(key: String, value: Long) {
        lock.write {
            sharedPref.edit {
                putLong(key, value)
            }
        }
    }

    override fun contains(key: String): Boolean {
        lock.read {
            return sharedPref.contains(key)
        }
    }

    override fun remove(key: String) {
        lock.write {
            sharedPref.edit {
                remove(key)
            }
        }
    }

    override fun getSet(key: String): Set<String> = lock.read {
        sharedPref.getStringSet(key, emptySet()) as Set<String>
    }

    override fun addToSet(key: String, value: String) {
        lock.write {
            val newSet = getSet(key) + value
            sharedPref.edit {
                putStringSet(key, newSet)
            }
        }
    }

    override fun save(key: String, value: Set<String>) {
        lock.write {
            sharedPref.edit {
                putStringSet(key, value)
            }
        }
    }

    override fun clear() {
        lock.write {
            sharedPref.edit {
                clear()
            }
        }
    }

    override fun save(key: String, value: Boolean) {
        lock.write {
            sharedPref.edit {
                putBoolean(key, value)
            }
        }
    }

    override fun getBoolean(key: String, default: Boolean): Boolean {
        lock.read {
            return sharedPref.getBoolean(key, default)
        }
    }

    private class EncryptedSharedPrefException(throwable: Throwable) : Throwable(throwable)
}
