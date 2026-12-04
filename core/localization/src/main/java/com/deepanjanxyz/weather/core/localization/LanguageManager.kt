package com.deepanjanxyz.weather.core.localization

import android.content.Context
import android.content.ContextWrapper
import android.content.res.AssetManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object LanguageStore {
  private const val PREFS_NAME = "bangadin_language_prefs"
  private const val KEY_LANGUAGE_TAG = "language_tag"

  private val _languageFlow = MutableStateFlow(AppLanguage.DEFAULT)
  val languageFlow: StateFlow<AppLanguage> = _languageFlow.asStateFlow()

  @Volatile
  private var initialized = false

  fun getLanguage(context: Context): AppLanguage {
    if (!initialized) {
      synchronized(this) {
        if (!initialized) {
          val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
          val tag = prefs.getString(KEY_LANGUAGE_TAG, AppLanguage.DEFAULT.tag)
          _languageFlow.value = AppLanguage.fromTag(tag)
          initialized = true
        }
      }
    }
    return _languageFlow.value
  }

  fun setLanguage(context: Context, language: AppLanguage) {
    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    prefs.edit().putString(KEY_LANGUAGE_TAG, language.tag).apply()
    initialized = true
    _languageFlow.value = language
    Locale.setDefault(language.toLocale())
  }
}

fun Context.withLanguage(language: AppLanguage): Context {
  val locale = language.toLocale()
  Locale.setDefault(locale)
  val config = Configuration(resources.configuration)
  config.setLocale(locale)
  config.setLocales(LocaleList(locale))
  return createConfigurationContext(config)
}

fun Context.wrapWithLanguage(language: AppLanguage): Context {
  val configContext = withLanguage(language)
  return object : ContextWrapper(this) {
    override fun getResources(): Resources = configContext.resources

    override fun getAssets(): AssetManager = configContext.assets
  }
}

fun Context.localized(): Context = withLanguage(LanguageStore.getLanguage(this))
