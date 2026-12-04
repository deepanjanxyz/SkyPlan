package com.bangadin.core.calendar

import android.content.Context
import android.content.Intent

object WidgetRefreshSignals {
  const val ACTION_WIDGET_REFRESH = "com.bangadin.ACTION_WIDGET_REFRESH"

  fun notify(context: Context) {
    val intent = Intent(ACTION_WIDGET_REFRESH).setPackage(context.packageName)
    context.applicationContext.sendBroadcast(intent)
  }
}
