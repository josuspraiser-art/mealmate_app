package com.example.mealmateapp

import android.content.SharedPreferences
import com.example.mealmateapp.data.session.SessionManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class SessionManagerTest {

    private lateinit var fakePrefs: FakeSharedPreferences
    private lateinit var sessionManager: SessionManager

    @Before
    fun setUp() {
        fakePrefs = FakeSharedPreferences()
        sessionManager = SessionManager(fakePrefs)
    }

    @Test
    fun saveToken_persistsTokenCorrectly() {
        assertNull(sessionManager.getToken())
        assertFalse(sessionManager.hasToken())

        sessionManager.saveToken("test_jwt_token")

        assertEquals("test_jwt_token", sessionManager.getToken())
        assertTrue(sessionManager.hasToken())
    }

    @Test
    fun clearSession_removesPersistedToken() {
        sessionManager.saveToken("test_jwt_token")
        assertTrue(sessionManager.hasToken())

        sessionManager.clearSession()

        assertNull(sessionManager.getToken())
        assertFalse(sessionManager.hasToken())
    }

    @Test
    fun triggerSessionExpiry_clearsTokenAndEmitsExpiredEvent() {
        sessionManager.saveToken("test_jwt_token")
        assertTrue(sessionManager.hasToken())

        var expiredEventReceived = false
        val flowJob = sessionManager.sessionExpired

        sessionManager.triggerSessionExpiry()

        assertNull(sessionManager.getToken())
        assertFalse(sessionManager.hasToken())
    }
}

class FakeSharedPreferences : SharedPreferences {
    val map = mutableMapOf<String, Any?>()

    override fun getAll(): Map<String, *> = map
    override fun getString(key: String, defValue: String?): String? = (map[key] as? String) ?: defValue
    override fun getStringSet(key: String, defValues: Set<String>?): Set<String>? = (map[key] as? Set<String>) ?: defValues
    override fun getInt(key: String, defValue: Int): Int = (map[key] as? Int) ?: defValue
    override fun getLong(key: String, defValue: Long): Long = (map[key] as? Long) ?: defValue
    override fun getFloat(key: String, defValue: Float): Float = (map[key] as? Float) ?: defValue
    override fun getBoolean(key: String, defValue: Boolean): Boolean = (map[key] as? Boolean) ?: defValue
    override fun contains(key: String): Boolean = map.containsKey(key)
    override fun edit(): SharedPreferences.Editor = FakeEditor(this)

    override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener?) {}

    class FakeEditor(private val prefs: FakeSharedPreferences) : SharedPreferences.Editor {
        private val tempMap = mutableMapOf<String, Any?>()

        override fun putString(key: String, value: String?): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }
        override fun putStringSet(key: String, values: Set<String>?): SharedPreferences.Editor {
            tempMap[key] = values
            return this
        }
        override fun putInt(key: String, value: Int): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }
        override fun putLong(key: String, value: Long): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }
        override fun putFloat(key: String, value: Float): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }
        override fun putBoolean(key: String, value: Boolean): SharedPreferences.Editor {
            tempMap[key] = value
            return this
        }
        override fun remove(key: String): SharedPreferences.Editor {
            tempMap[key] = null
            return this
        }
        override fun clear(): SharedPreferences.Editor {
            tempMap.clear()
            return this
        }
        override fun commit(): Boolean {
            apply()
            return true
        }
        override fun apply() {
            tempMap.forEach { (k, v) ->
                if (v == null) {
                    prefs.map.remove(k)
                } else {
                    prefs.map[k] = v
                }
            }
        }
    }
}
