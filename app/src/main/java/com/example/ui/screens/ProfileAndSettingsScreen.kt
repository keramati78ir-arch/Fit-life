package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.FitLifeCatalog
import com.example.device.HealthConnectBridge
import com.example.device.ReminderNotificationHelper
import com.example.localization.LocalAppStrings
import com.example.model.ReminderConfig
import com.example.model.UserProfile

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileAndSettingsScreen(
    profile: UserProfile,
    language: String,
    themeMode: String,
    voiceCoachEnabled: Boolean,
    isAdmin: Boolean,
    isCloudAccount: Boolean = true,
    reminders: List<ReminderConfig>,
    exportedJson: String?,
    onEditProfile: () -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetThemeMode: (String) -> Unit,
    onToggleVoiceCoach: (Boolean) -> Unit,
    onSaveReminder: (ReminderConfig) -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onExportData: () -> Unit,
    onClearExportedJson: () -> Unit,
    onDeleteAccountData: () -> Unit,
    onSignOut: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val isFa = strings.isPersian
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    var pendingNotificationReminder by remember { mutableStateOf<ReminderConfig?>(null) }
    val notificationPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        val rem = pendingNotificationReminder
        pendingNotificationReminder = null
        if (granted && rem != null) {
            ReminderNotificationHelper.sendReminderNotification(
                context = context,
                title = rem.title,
                body = "${rem.reminderType.uppercase()} · ${String.format("%02d:%02d", rem.hour, rem.minute)}"
            )
            onShowMessage(if (isFa) "اعلان یادآور ارسال شد." else "Reminder notification sent.")
        } else if (!granted) {
            onShowMessage(if (isFa) "دسترسی اعلان رد شد." else "Notification permission denied.")
        }
    }

    LaunchedEffect(exportedJson) {
        if (!exportedJson.isNullOrBlank()) {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_SUBJECT, "FitLife Athlete Data Export")
                putExtra(Intent.EXTRA_TEXT, exportedJson)
            }
            context.startActivity(Intent.createChooser(sendIntent, strings.exportMyData))
            onClearExportedJson()
        }
    }

    val defaultReminderTemplates = remember(isFa) {
        listOf(
            ReminderConfig(id = "rem_workout", reminderType = "workout", title = if (isFa) "زمان تمرین روزانه" else "Daily Workout Time", hour = 17, minute = 30, enabled = true),
            ReminderConfig(id = "rem_meal", reminderType = "meal", title = if (isFa) "ثبت وعده غذایی" else "Log Your Meal", hour = 13, minute = 0, enabled = true),
            ReminderConfig(id = "rem_water", reminderType = "water", title = if (isFa) "نوشیدن آب کافی" else "Hydration Check-In", hour = 11, minute = 0, enabled = true),
            ReminderConfig(id = "rem_weight", reminderType = "weight", title = if (isFa) "ثبت وزن هفتگی" else "Morning Weigh-In", hour = 7, minute = 30, enabled = false),
            ReminderConfig(id = "rem_recovery", reminderType = "recovery", title = if (isFa) "کشش و ریکاوری شبانه" else "Evening Stretch & Recovery", hour = 21, minute = 30, enabled = false)
        )
    }
    val mergedReminders = remember(reminders, defaultReminderTemplates) {
        defaultReminderTemplates.map { tpl ->
            reminders.find { it.id == tpl.id || it.reminderType == tpl.reminderType } ?: tpl
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Athlete Header Card
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(60.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = profile.fullName.firstOrNull()?.uppercase() ?: "F",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.fullName.ifBlank { "Athlete" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            if (profile.email.isNotBlank()) {
                                Text(profile.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(
                                text = if (isCloudAccount) strings.cloudAccountBadge else strings.localAccountBadge,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "${profile.heightCm} cm · ${profile.currentWeightKg} kg · ${profile.trainingDaysPerWeek}d/wk",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        profile.goals.forEach { goalKey ->
                            val label = FitLifeCatalog.allGoalOptions.find { it.first == goalKey }?.second
                            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(10.dp)) {
                                Text(
                                    text = if (isFa) (label?.second ?: goalKey) else (label?.first ?: goalKey),
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }

                    Button(
                        onClick = onEditProfile,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("edit_profile_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.editProfile, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Language, Theme & Voice Coach
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = language == "en",
                            onClick = { onSetLanguage("en") },
                            label = { Text("English (LTR)") },
                            modifier = Modifier.testTag("lang_en_chip")
                        )
                        FilterChip(
                            selected = language == "fa",
                            onClick = { onSetLanguage("fa") },
                            label = { Text("فارسی (RTL)") },
                            modifier = Modifier.testTag("lang_fa_chip")
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.themeLabel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("dark" to strings.darkTheme, "light" to strings.lightTheme, "system" to strings.systemTheme).forEach { (key, label) ->
                            FilterChip(
                                selected = themeMode == key,
                                onClick = { onSetThemeMode(key) },
                                label = { Text(label) },
                                modifier = Modifier.testTag("theme_${key}_chip")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.voiceCoach, style = MaterialTheme.typography.titleMedium)
                        }
                        Switch(checked = voiceCoachEnabled, onCheckedChange = onToggleVoiceCoach)
                    }
                }
            }
        }

        // 3. Smart Reminders
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.smartReminders, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    mergedReminders.forEach { reminder ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(reminder.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    Text(
                                        text = String.format("%02d:%02d", reminder.hour, reminder.minute),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                TextButton(onClick = {
                                    if (ReminderNotificationHelper.hasNotificationPermission(context)) {
                                        ReminderNotificationHelper.sendReminderNotification(
                                            context = context,
                                            title = reminder.title,
                                            body = "${reminder.reminderType.uppercase()} · ${String.format("%02d:%02d", reminder.hour, reminder.minute)}"
                                        )
                                        onShowMessage(if (isFa) "اعلان یادآور ارسال شد." else "Reminder notification sent.")
                                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        pendingNotificationReminder = reminder
                                        notificationPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                }) {
                                    Text(if (isFa) "آزمایش" else "Notify")
                                }
                                Switch(
                                    checked = reminder.enabled,
                                    onCheckedChange = { checked ->
                                        onSaveReminder(reminder.copy(enabled = checked))
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Admin Dashboard (Only visible to Admin)
        if (isAdmin) {
            item {
                Button(
                    onClick = onOpenAdminDashboard,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("open_admin_dashboard_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.AdminPanelSettings, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.adminDashboard, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 5. Health Connect, JSON Export, Sign Out, Delete Data
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        if (!HealthConnectBridge.openHealthConnectSettings(context)) {
                            onShowMessage(if (isFa) "برنامه Health Connect یافت نشد." else "Health Connect app is not installed.")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.HealthAndSafety, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.connectHealthConnect)
                }

                OutlinedButton(
                    onClick = onExportData,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("export_data_button")
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.exportMyData)
                }

                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sign_out_button")
                ) {
                    Icon(Icons.Default.Logout, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.signOut)
                }

                Button(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("delete_account_data_button")
                ) {
                    Icon(Icons.Default.DeleteForever, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.deleteAccountData, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(strings.confirmDeleteTitle) },
            text = { Text(strings.confirmDeleteMessage) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccountData()
                    },
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text(strings.delete, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
