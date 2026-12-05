package com.salih.iptv.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.salih.iptv.data.model.XtreamCredentials
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Abonelik bilgilerini SharedPreferences üzerinde saklar.
 * (İleride DataStore'a taşınabilir; istek SharedPreferences.)
 */
class CredentialsStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun read(): XtreamCredentials? {
        val server = prefs.getString(KEY_SERVER, null) ?: return null
        val user = prefs.getString(KEY_USERNAME, null) ?: return null
        val pass = prefs.getString(KEY_PASSWORD, null) ?: return null
        val credentials = XtreamCredentials(server, user, pass)
        return credentials.takeIf { it.isComplete }
    }

    suspend fun save(credentials: XtreamCredentials) = withContext(Dispatchers.IO) {
        prefs.edit()
            .putString(KEY_SERVER, credentials.serverUrl.trim())
            .putString(KEY_USERNAME, credentials.username.trim())
            .putString(KEY_PASSWORD, credentials.password)
            .apply()
    }

    suspend fun clear() = withContext(Dispatchers.IO) {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "xtream_iptv_credentials"
        private const val KEY_SERVER = "server_url"
        private const val KEY_USERNAME = "username"
        private const val KEY_PASSWORD = "password"
    }
}
