package com.danp.shop_app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.danp.shop_app.data.model.User
import com.google.gson.Gson

class SessionManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, 
        Context.MODE_PRIVATE
    )
    private val gson = Gson()

    companion object {
        private const val PREFS_NAME = "shop_app_prefs"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_USER_PROFILE = "user_profile"
    }

    /**
     * Save the JWT authentication token.
     */
    fun saveAuthToken(token: String) {
        prefs.edit().putString(KEY_AUTH_TOKEN, token).apply()
    }

    /**
     * Retrieve the JWT authentication token.
     */
    fun getAuthToken(): String? {
        return prefs.getString(KEY_AUTH_TOKEN, null)
    }

    /**
     * Save the authenticated user's profile details.
     */
    fun saveUserProfile(user: User) {
        val userJson = gson.toJson(user)
        prefs.edit().putString(KEY_USER_PROFILE, userJson).apply()
    }

    /**
     * Retrieve the authenticated user's profile details.
     */
    fun getUserProfile(): User? {
        val userJson = prefs.getString(KEY_USER_PROFILE, null) ?: return null
        return try {
            gson.fromJson(userJson, User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Clear all session tokens and profile caches from storage.
     */
    fun clearSession() {
        prefs.edit()
            .remove(KEY_AUTH_TOKEN)
            .remove(KEY_USER_PROFILE)
            .apply()
    }

    /**
     * Check if a valid session is currently stored on the device.
     */
    fun hasSession(): Boolean {
        return getAuthToken() != null
    }
}
