
package com.arcana.core.data.util

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

/**
 * Persists and applies the in-app display language without extra dependencies.
 * Empty tag means follow the system language.
 */
object AppLanguage {
    const val SYSTEM = ""
    const val ENGLISH = "en"
    const val SIMPLIFIED_CHINESE = "zh-CN"

    private const val PREFS = "arcana_locale"
    private const val KEY_TAG = "language_tag"

    private val _languageVersion = MutableStateFlow(0)

    /** Rises after the in-app language changes, so cached language-specific data reloads. */
    val languageVersion: StateFlow<Int> = _languageVersion.asStateFlow()

    /**
     * Android 13+: LocaleManager is the source of truth.
     * Android 12 and below: use SharedPreferences.
     */
    fun get(context: Context): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val manager = context.getSystemService(LocaleManager::class.java)
            return manager?.applicationLocales?.toLanguageTags()
                ?.takeIf { it.isNotBlank() }
                ?: SYSTEM
        }

        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_TAG, SYSTEM)
            .orEmpty()
            .ifBlank { SYSTEM }
    }

    fun set(context: Context, tag: String) {
        val normalized = tag.trim()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val manager = context.getSystemService(LocaleManager::class.java)
            manager?.applicationLocales = if (normalized.isEmpty()) {
                LocaleList.getEmptyLocaleList()
            } else {
                LocaleList.forLanguageTags(normalized)
            }
        } else {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_TAG, normalized)
                .apply()

            findActivity(context)?.recreate()
        }

        _languageVersion.value += 1
    }

    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return base
        }

        val tag = get(base)
        val config = Configuration(base.resources.configuration)

        val locale = if (tag.isNotEmpty()) {
            Locale.forLanguageTag(tag)
        } else {
            config.locales[0]
        }

        Locale.setDefault(locale)

        if (tag.isNotEmpty()) {
            config.setLocales(LocaleList(locale))
        }

        return base.createConfigurationContext(config)
    }

    fun currentLanguageCode(context: Context): String {
        val tag = get(context)
        if (tag.isNotEmpty()) {
            return Locale.forLanguageTag(tag).language
        }

        return context.resources.configuration.locales[0].language
    }

    private tailrec fun findActivity(context: Context): Activity? = when (context) {
        is Activity -> context
        is ContextWrapper -> findActivity(context.baseContext)
        else -> null
    }
}
