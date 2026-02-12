package com.example.elddriver.session

import android.content.Context
import androidx.core.content.edit
import com.google.gson.Gson

object SessionManager {

    private const val PREFS = "eld_session"
    private const val KEY_TOKEN = "token"
    private const val KEY_SESSION = "driver_session"

    private val gson = Gson()

    fun saveSession(
        context: Context,
        token: String,
        session: DriverSession
    ) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            putString(KEY_TOKEN, token)
            putString(KEY_SESSION, gson.toJson(session))
        }
    }

    fun getSession(context: Context): DriverSession? {
        val json = context
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_SESSION, null)
        return json?.let { gson.fromJson(it, DriverSession::class.java) }
    }

    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            clear()
        }
    }
}
