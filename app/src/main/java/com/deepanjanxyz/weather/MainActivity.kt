package com.deepanjanxyz.weather

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.deepanjanxyz.weather.core.calendar.CalendarDisplayFocus
import com.deepanjanxyz.weather.core.calendar.GregorianDate
import com.deepanjanxyz.weather.core.calendar.localizedDesc
import com.deepanjanxyz.weather.core.calendar.localizedLabel
import com.deepanjanxyz.weather.core.localization.LanguageStore
import com.deepanjanxyz.weather.core.localization.R as LocR
import com.deepanjanxyz.weather.core.localization.localized
import com.deepanjanxyz.weather.core.localization.wrapWithLanguage
import com.deepanjanxyz.weather.core.reminders.ReminderNotificationHelper
import com.deepanjanxyz.weather.core.weather.AppPreferences
import com.deepanjanxyz.weather.features.calendar.CalendarScreen
import com.deepanjanxyz.weather.features.calendar.CalendarViewModel
import com.deepanjanxyz.weather.features.reminders.ReminderEditorSheet
import com.deepanjanxyz.weather.features.reminders.RemindersScreen
import com.deepanjanxyz.weather.features.reminders.RemindersViewModel
import com.deepanjanxyz.weather.features.today.TodayScreen
import com.deepanjanxyz.weather.features.today.TodayViewModel
import com.deepanjanxyz.weather.features.weather.WeatherScreen
import com.deepanjanxyz.weather.features.weather.WeatherViewModel
import com.deepanjanxyz.weather.features.widgets.WidgetDeepLinks
import com.deepanjanxyz.weather.features.widgets.WidgetUpdateCoordinator
import com.deepanjanxyz.weather.ui.theme.BangaDinTheme
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable data object TodayRoute
@Serializable data object CalendarRoute
@Serializable data object RemindersRoute
@Serializable data object WeatherRoute

private data class NavTab(
  val route: Any,
  @StringRes val labelRes: Int,
  val testTag: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

private val NAV_TABS =
  listOf(
    NavTab(
      route = TodayRoute,
      labelRes = LocR.string.nav_today,
      testTag = "nav_today",
      selectedIcon = Icons.Rounded.Today,
      unselectedIcon = Icons.Outlined.Today,
    ),
    NavTab(
      route = CalendarRoute,
      labelRes = LocR.string.nav_calendar,
      testTag = "nav_calendar",
      selectedIcon = Icons.Rounded.CalendarMonth,
      unselectedIcon = Icons.Outlined.CalendarMonth,
    ),
    NavTab(
      route = RemindersRoute,
      labelRes = LocR.string.nav_reminders,
      testTag = "nav_reminders",
      selectedIcon = Icons.Rounded.Alarm,
      unselectedIcon = Icons.Outlined.Alarm,
    ),
    NavTab(
      route = WeatherRoute,
      labelRes = LocR.string.nav_weather,
      testTag = "nav_weather",
      selectedIcon = Icons.Rounded.WbSunny,
      unselectedIcon = Icons.Outlined.WbSunny,
    ),
  )

data class PendingDeepLink(
  val targetTab: String? = null,
  val openQuickAdd: Boolean = false,
  val openCalendarChooser: Boolean = false,
  val prefillHour: Int? = null,
  val prefillMinute: Int? = null,
  val nonce: Int = 0,
)

class MainActivity : ComponentActivity() {
  private var deepLinkState by mutableStateOf(PendingDeepLink())

  override fun attachBaseContext(newBase: Context) {
    super.attachBaseContext(newBase.localized())
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    parseDeepLink(intent)

    val container = (application as BangaDinApplication).container
    setContent {
      val prefs by
        container.preferencesRepository.preferencesFlow.collectAsStateWithLifecycle(
          initialValue = AppPreferences(language = LanguageStore.getLanguage(this))
        )
      val localizedContext =
        remember(prefs.language) {
          this@MainActivity.wrapWithLanguage(prefs.language)
        }

      LaunchedEffect(prefs.language) {
        ReminderNotificationHelper.ensureChannel(localizedContext)
        WidgetUpdateCoordinator.updateAllWidgets(applicationContext)
      }

      CompositionLocalProvider(
        LocalContext provides localizedContext,
        LocalConfiguration provides localizedContext.resources.configuration,
        LocalActivityResultRegistryOwner provides this@MainActivity,
      ) {
        BangaDinTheme(dynamicColor = prefs.useDynamicColor) {
          BangaDinRoot(
            container = container,
            prefs = prefs,
            pendingDeepLink = deepLinkState,
          )
        }
      }
    }
  }

  override fun onResume() {
    super.onResume()
    (application as BangaDinApplication).container.liveWeatherSyncController.startOrRefreshPipeline()
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    parseDeepLink(intent)
  }

  private fun parseDeepLink(intent: Intent?) {
    if (intent == null) return
    val tab = intent.getStringExtra(WidgetDeepLinks.EXTRA_TARGET_TAB)
    val openQuickAdd = intent.getBooleanExtra(WidgetDeepLinks.EXTRA_OPEN_QUICK_ADD, false)
    val openCalendarChooser =
      intent.getBooleanExtra(WidgetDeepLinks.EXTRA_OPEN_CALENDAR_CHOOSER, false)
    val hasHour = intent.hasExtra(WidgetDeepLinks.EXTRA_PREFILL_HOUR)
    val hour = if (hasHour) intent.getIntExtra(WidgetDeepLinks.EXTRA_PREFILL_HOUR, 9) else null
    val minute =
      if (intent.hasExtra(WidgetDeepLinks.EXTRA_PREFILL_MINUTE)) {
        intent.getIntExtra(WidgetDeepLinks.EXTRA_PREFILL_MINUTE, 0)
      } else {
        0
      }

    if (tab != null || openQuickAdd || openCalendarChooser) {
      deepLinkState =
        PendingDeepLink(
          targetTab = tab,
          openQuickAdd = openQuickAdd,
          openCalendarChooser = openCalendarChooser,
          prefillHour = hour,
          prefillMinute = minute,
          nonce = deepLinkState.nonce + 1,
        )
    }
  }
}

private fun exportSuccessText(
  context: Context,
  reminders: Int,
  events: Int,
  places: Int,
): String =
  context.getString(LocR.string.backup_exported_fmt, reminders, events, places)

private fun exportFailureText(context: Context, reason: String): String =
  context.getString(LocR.string.backup_export_failed_fmt, reason)

private fun importSuccessText(
  context: Context,
  reminders: Int,
  events: Int,
  places: Int,
): String =
  context.getString(LocR.string.backup_restored_fmt, reminders, events, places)

private fun importFailureText(context: Context, reason: String): String =
  context.getString(LocR.string.backup_import_failed_fmt, reason)

@Composable
private fun BangaDinRoot(
  container: AppContainer,
  prefs: AppPreferences,
  pendingDeepLink: PendingDeepLink,
) {
  val context = LocalContext.current
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentDestination = backStackEntry?.destination
  val scope = rememberCoroutineScope()

  val todayViewModel: TodayViewModel =
    viewModel(
      factory =
        TodayViewModel.Factory(
          reminderRepository = container.reminderRepository,
          weatherRepository = container.weatherRepository,
          preferencesRepository = container.preferencesRepository,
        )
    )
  val calendarViewModel: CalendarViewModel =
    viewModel(
      factory =
        CalendarViewModel.Factory(
          reminderRepository = container.reminderRepository,
          weatherRepository = container.weatherRepository,
          preferencesRepository = container.preferencesRepository,
        )
    )
  val remindersViewModel: RemindersViewModel =
    viewModel(
      factory =
        RemindersViewModel.Factory(
          reminderRepository = container.reminderRepository,
          weatherRepository = container.weatherRepository,
          preferencesRepository = container.preferencesRepository,
        )
    )
  val weatherViewModel: WeatherViewModel =
    viewModel(
      factory =
        WeatherViewModel.Factory(
          weatherRepository = container.weatherRepository,
          liveWeatherSyncController = container.liveWeatherSyncController,
          preferencesRepository = container.preferencesRepository,
        )
    )

  var openEditorNonce by remember { mutableIntStateOf(0) }
  var prefillDate by remember { mutableStateOf<GregorianDate?>(null) }
  var prefillHour by remember { mutableStateOf<Int?>(null) }
  var prefillMinute by remember { mutableStateOf<Int?>(null) }

  var contextualQuickAddDate by remember { mutableStateOf<GregorianDate?>(null) }
  var showCalendarModeChooser by remember { mutableStateOf(false) }
  val remindersState by remindersViewModel.uiState.collectAsStateWithLifecycle()

  var backupStatusMessage by remember { mutableStateOf<String?>(null) }

  val exportLauncher =
    rememberLauncherForActivityResult(
      ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
      if (uri != null) {
        scope.launch {
          container.backupManager
            .exportToUri(uri)
            .onSuccess { summary ->
              backupStatusMessage =
                exportSuccessText(
                  context,
                  summary.remindersCount,
                  summary.eventsCount,
                  summary.placesCount,
                )
            }
            .onFailure { err ->
              backupStatusMessage = exportFailureText(context, err.localizedMessage.orEmpty())
            }
        }
      }
    }

  val importLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
      if (uri != null) {
        scope.launch {
          container.backupManager
            .importFromUri(uri)
            .onSuccess { summary ->
              backupStatusMessage =
                importSuccessText(
                  context,
                  summary.remindersCount,
                  summary.eventsCount,
                  summary.placesCount,
                )
            }
            .onFailure { err ->
              backupStatusMessage = importFailureText(context, err.localizedMessage.orEmpty())
            }
        }
      }
    }

  fun navigateToTab(route: Any) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  LaunchedEffect(pendingDeepLink.nonce) {
    if (pendingDeepLink.nonce > 0) {
      val target =
        when (pendingDeepLink.targetTab) {
          "calendar" -> CalendarRoute
          "reminders" -> RemindersRoute
          "weather" -> WeatherRoute
          else -> TodayRoute
        }
      navigateToTab(target)
      if (pendingDeepLink.openCalendarChooser) {
        showCalendarModeChooser = true
      }
      if (pendingDeepLink.openQuickAdd) {
        prefillDate = GregorianDate.today()
        prefillHour = pendingDeepLink.prefillHour ?: 9
        prefillMinute = pendingDeepLink.prefillMinute ?: 0
        navigateToTab(RemindersRoute)
        openEditorNonce++
      }
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 720.dp

    Scaffold(
      contentWindowInsets = WindowInsets.safeDrawing,
      bottomBar = {
        if (!useRail) {
          NavigationBar {
            NAV_TABS.forEach { tab ->
              val selected = currentDestination?.hasRoute(tab.route::class) == true
              val tabLabel = stringResource(tab.labelRes)
              NavigationBarItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tabLabel,
                  )
                },
                label = { Text(tabLabel) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }
      },
    ) { innerPadding ->
      Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
        if (useRail) {
          NavigationRail {
            NAV_TABS.forEach { tab ->
              val selected = currentDestination?.hasRoute(tab.route::class) == true
              val tabLabel = stringResource(tab.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { navigateToTab(tab.route) },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tabLabel,
                  )
                },
                label = { Text(tabLabel) },
                modifier = Modifier.testTag(tab.testTag),
              )
            }
          }
        }

        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          NavHost(
            navController = navController,
            startDestination = TodayRoute,
          ) {
            composable<TodayRoute> {
              TodayScreen(
                viewModel = todayViewModel,
                heroBannerResId = R.drawable.img_bengal_horizon,
                onOpenCalendar = { showCalendarModeChooser = true },
                onOpenWeather = { navigateToTab(WeatherRoute) },
                onOpenReminders = { navigateToTab(RemindersRoute) },
                onQuickAddReminder = { date -> contextualQuickAddDate = date },
              )
            }
            composable<CalendarRoute> {
              CalendarScreen(
                viewModel = calendarViewModel,
                onAddReminderForDate = { date -> contextualQuickAddDate = date },
              )
            }
            composable<RemindersRoute> {
              RemindersScreen(
                viewModel = remindersViewModel,
                openEditorNonce = openEditorNonce,
                prefillDate = prefillDate,
                prefillHour = prefillHour,
                prefillMinute = prefillMinute,
              )
            }
            composable<WeatherRoute> {
              WeatherScreen(
                viewModel = weatherViewModel,
                backupStatusMessage = backupStatusMessage,
                onExportBackup = {
                  val filename = "bangadin_backup_${GregorianDate.today().toIsoString()}.json"
                  exportLauncher.launch(filename)
                },
                onImportBackup = { importLauncher.launch(arrayOf("application/json", "*/*")) },
              )
            }
          }
        }
      }
    }
  }

  if (showCalendarModeChooser) {
    CalendarModeChooserDialog(
      currentFocus = prefs.calendarDisplayFocus,
      onConfirm = { chosenFocus ->
        calendarViewModel.setDisplayFocus(chosenFocus)
        showCalendarModeChooser = false
        navigateToTab(CalendarRoute)
      },
      onDismiss = { showCalendarModeChooser = false },
    )
  }

  contextualQuickAddDate?.let { targetDate ->
    ReminderEditorSheet(
      initialReminder = null,
      initialDate = targetDate,
      initialHour = 9,
      initialMinute = 0,
      weatherSnapshot = remindersState.weatherSnapshot,
      calendarMode = remindersState.calendarMode,
      useBengaliNumerals = remindersState.useBengaliNumerals,
      onDismiss = { contextualQuickAddDate = null },
      onSave = remindersViewModel::saveReminder,
    )
  }
}

@Composable
private fun CalendarModeChooserDialog(
  currentFocus: CalendarDisplayFocus,
  onConfirm: (CalendarDisplayFocus) -> Unit,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  var selected by remember(currentFocus) { mutableStateOf(currentFocus) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(LocR.string.cal_chooser_title), fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = stringResource(LocR.string.cal_chooser_subtitle),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        CalendarDisplayFocus.entries.forEach { focus ->
          val isSelected = selected == focus
          Surface(
            color =
              if (isSelected) MaterialTheme.colorScheme.primaryContainer
              else MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.medium,
            modifier =
              Modifier.fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .clickable { selected = focus }
                .testTag("chooser_focus_${focus.name.lowercase()}"),
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              RadioButton(
                selected = isSelected,
                onClick = { selected = focus },
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = focus.localizedLabel(context),
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = focus.localizedDesc(context),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { onConfirm(selected) },
        modifier = Modifier.testTag("chooser_open_calendar_button"),
      ) {
        Text(stringResource(LocR.string.cal_chooser_open_btn))
      }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss) {
        Text(stringResource(LocR.string.btn_cancel))
      }
    },
  )
}
