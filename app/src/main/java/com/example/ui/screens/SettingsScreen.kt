package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.V2RayViewModel
import com.example.ui.theme.NeonCyan

@Composable
fun SettingsScreen(
    viewModel: V2RayViewModel,
    onNavigateToProfile: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onBackPress: () -> Unit
) {
    val settings by viewModel.userSettings.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    var showLanguageDialog by remember { mutableStateOf(false) }
    val languages = listOf("English", "Japanese", "Spanish", "German", "Bahasa Indonesia", "Chinese")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            IconButton(onClick = onBackPress) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Text(
                text = "Settings & Preferences",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Section: General
        SettingsSectionHeader("GENERAL")

        SettingsSwitchRow(
            title = "Dark Theme Mode",
            subtitle = "Enable sleek high-contrast dark UI",
            icon = Icons.Default.DarkMode,
            checked = settings.isDarkMode,
            onCheckedChange = { viewModel.settingsRepository.updateDarkMode(it) }
        )

        SettingsSwitchRow(
            title = "Auto-Connect on Launch",
            subtitle = "Automatically establish VPN when app opens",
            icon = Icons.Default.Power,
            checked = settings.autoConnect,
            onCheckedChange = { viewModel.settingsRepository.updateAutoConnect(it) }
        )

        SettingsSwitchRow(
            title = "System Kill Switch",
            subtitle = "Block all internet traffic if VPN connection drops",
            icon = Icons.Default.Shield,
            checked = settings.killSwitchEnabled,
            onCheckedChange = { viewModel.settingsRepository.updateKillSwitch(it) }
        )

        SettingsSwitchRow(
            title = "Split Tunneling (App Bypass)",
            subtitle = "Exclude selected local apps from VPN tunnel",
            icon = Icons.Default.AltRoute,
            checked = settings.splitTunnelingEnabled,
            onCheckedChange = { viewModel.settingsRepository.updateSplitTunneling(it) }
        )

        SettingsClickRow(
            title = "Language",
            subtitle = "Current: ${settings.language}",
            icon = Icons.Default.Language,
            onClick = { showLanguageDialog = true }
        )

        SettingsSwitchRow(
            title = "Status Notifications",
            subtitle = "Show live traffic statistics in notification shade",
            icon = Icons.Default.Notifications,
            checked = settings.notificationsEnabled,
            onCheckedChange = { viewModel.settingsRepository.updateNotifications(it) }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Section: Account & Info
        SettingsSectionHeader("ACCOUNT & INFORMATION")

        SettingsClickRow(
            title = "User Profile & VIP Tier",
            subtitle = "Manage account credentials and subscription status",
            icon = Icons.Default.AccountCircle,
            onClick = onNavigateToProfile
        )

        SettingsClickRow(
            title = "About V2Ray VPN",
            subtitle = "Version, Core engine, GitHub repository",
            icon = Icons.Default.Info,
            onClick = onNavigateToAbout
        )

        SettingsClickRow(
            title = "Privacy Policy",
            subtitle = "Strict zero-logs policy details",
            icon = Icons.Default.PrivacyTip,
            onClick = onNavigateToPrivacy
        )

        SettingsClickRow(
            title = "Terms of Service",
            subtitle = "Service conditions and usage rules",
            icon = Icons.Default.Gavel,
            onClick = onNavigateToTerms
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Select Language", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    languages.forEach { lang ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.settingsRepository.updateLanguage(lang)
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = settings.language == lang,
                                onClick = {
                                    viewModel.settingsRepository.updateLanguage(lang)
                                    showLanguageDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = NeonCyan)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = lang, fontSize = 16.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text("Close", color = NeonCyan)
                }
            }
        )
    }
}

@Composable
fun SettingsSectionHeader(text: String) {
    Text(
        text = text,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = NeonCyan,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@Composable
fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = NeonCyan)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF0D1117), checkedTrackColor = NeonCyan)
            )
        }
    }
}

@Composable
fun SettingsClickRow(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = NeonCyan)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    Text(text = subtitle, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
