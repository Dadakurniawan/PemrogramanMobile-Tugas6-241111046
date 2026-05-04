package com.utama.tugasmandiri

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME  = "ServiceAppSession"
        private const val KEY_LOGIN  = "isLogin"
        private const val KEY_USER   = "username"
    }

    // Simpan sesi setelah login berhasil
    fun simpanSesiLogin(username: String) {
        prefs.edit().apply {
            putBoolean(KEY_LOGIN, true)
            putString(KEY_USER, username)
            apply()
        }
    }

    // Cek apakah pengguna sudah login
    fun sudahLogin(): Boolean = prefs.getBoolean(KEY_LOGIN, false)

    // Ambil username yang tersimpan
    fun getUsername(): String = prefs.getString(KEY_USER, "Pelanggan") ?: "Pelanggan"

    // Hapus semua sesi (logout)
    fun hapusSesi() {
        prefs.edit().clear().apply()
    }
}
