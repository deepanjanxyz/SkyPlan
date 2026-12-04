package com.deepanjanxyz.weather.core.calendar

import android.content.Context
import android.content.Intent

object WidgetRefreshSignals {
  const val ACTION_WIDGET_REFRESH = "com.deepanjanxyz.weather.ACTION_WIDGET_REFRESH"

  fun notify(context: Context) {
    val intent = Intent(ACTION_WIDGET_REFRESH).setPackage(context.packageName)
    context.applicationContext.sendBroadcast(intent)
  }
}
