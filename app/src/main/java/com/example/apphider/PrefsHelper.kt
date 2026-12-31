package com.example.apphider

import android.content.Context
import android.content.SharedPreferences

class PrefsHelper(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("app_hider_prefs", Context.MODE_PRIVATE)

    fun getHiddenPackages(): MutableSet<String> {
        return prefs.getStringSet("hidden_packages", mutableSetOf())?.toMutableSet()
            ?: mutableSetOf()
    }

    fun setHiddenPackages(packages: Set<String>) {
        prefs.edit().putStringSet("hidden_packages", packages).apply()
    }

    fun addHiddenPackage(packageName: String) {
        val set = getHiddenPackages()
        set.add(packageName)
        setHiddenPackages(set)
    }

    fun removeHiddenPackage(packageName: String) {
        val set = getHiddenPackages()
        set.remove(packageName)
        setHiddenPackages(set)
    }

    fun isHidden(packageName: String): Boolean {
        return getHiddenPackages().contains(packageName)
    }

    fun getPin(): String? {
        return prefs.getString("pin", null)
    }

    fun setPin(pin: String) {
        prefs.edit().putString("pin", pin).apply()
    }

    fun hasPin(): Boolean {
        return !getPin().isNullOrEmpty()
    }

    /** Returns null if user has not set any secret code yet */
    fun getSecretCode(): String? {
        return prefs.getString("secret_code", null)
    }

    fun setSecretCode(code: String) {
        prefs.edit().putString("secret_code", code).apply()
    }

    fun hasSecretCode(): Boolean {
        return !getSecretCode().isNullOrEmpty()
    }

    fun isBiometricEnabled(): Boolean {
        return prefs.getBoolean("biometric_enabled", true)
    }

    fun setBiometricEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("biometric_enabled", enabled).apply()
    }

    fun isAccessibilityPromptShown(): Boolean {
        return prefs.getBoolean("accessibility_prompt_shown", false)
    }

    fun setAccessibilityPromptShown(shown: Boolean) {
        prefs.edit().putBoolean("accessibility_prompt_shown", shown).apply()
    }

    fun isFirstSetupDone(): Boolean {
        return prefs.getBoolean("first_setup_done", false)
    }

    fun setFirstSetupDone(done: Boolean) {
        prefs.edit().putBoolean("first_setup_done", done).apply()
    }
}
