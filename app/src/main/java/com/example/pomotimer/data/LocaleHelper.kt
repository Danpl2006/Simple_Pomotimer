package com.example.pomotimer.data

import android.content.Context
import android.content.res.Configuration
import android.content.res.Resources
import java.util.Locale

object LocaleHelper {
    private fun prefs(context: Context) =
        context.getSharedPreferences("language", Context.MODE_PRIVATE)

    fun language(context: Context): String =
        prefs(context).getString("lang", null)
            ?: if (Resources.getSystem().configuration.locales[0].language == "ru") "ru" else "en"

    fun setLanguage(context: Context, lang: String) {
        prefs(context).edit().putString("lang", lang).apply()
    }

    fun wrap(context: Context): Context {
        val config = Configuration(context.resources.configuration)
        config.setLocale(Locale(language(context)))
        return context.createConfigurationContext(config)
    }
}