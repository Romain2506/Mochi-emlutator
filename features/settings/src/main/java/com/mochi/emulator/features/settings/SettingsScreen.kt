package com.mochi.emulator.features.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mochi.emulator.R
import com.mochi.emulator.designsystem.theme.MochiColors
import com.mochi.emulator.designsystem.theme.mochiColors
import com.mochi.emulator.features.settings.ui.SettingsCategory
import com.mochi.emulator.features.settings.ui.SettingsSection

@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
) {
    val colors = mochiColors()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = colors.background,
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top App Bar
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.settings_title),
                        fontWeight = FontWeight.W700,
                        fontSize = 22.sp,
                    )
                },
                navigationIcon = {
                    androidx.compose.material3.IconButton(onClick = { /* Navigate back */ }) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = colors.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.surfaceContainer.copy(alpha = 0.9f),
                    titleContentColor = colors.onSurface,
                )
            )

            // Settings list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = androidx.compose.foundation.lazy.layout.ContentPadding(vertical = 0.dp),
            ) {
                // General section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_general),
                        icon = androidx.compose.material.icons.Icons.Default.Settings,
                        color = colors.primary,
                        items = listOf(
                            SettingsItem(
                                title = stringResource(R.string.settings_language),
                                subtitle = "English (US)",
                                icon = androidx.compose.material.icons.Icons.Default.Language,
                                onClick = { /* Language picker */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_theme),
                                subtitle = "Mochi Dark",
                                icon = androidx.compose.material.icons.Icons.Default.Palette,
                                onClick = { /* Navigate to themes */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_startup),
                                subtitle = "Home screen",
                                icon = androidx.compose.material.icons.Icons.Default.Home,
                                onClick = { /* Startup behavior */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_navigation),
                                subtitle = "Bottom navigation",
                                icon = androidx.compose.material.icons.Icons.Default.Menu,
                                onClick = { /* Navigation style */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_confirm_exit),
                                subtitle = "Ask before exiting",
                                icon = androidx.compose.material.icons.Icons.Default.HelpOutline,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_keep_screen_on),
                                subtitle = "Keep screen on while playing",
                                icon = androidx.compose.material.icons.Icons.Default.ScreenLockLandscape,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_show_clock),
                                subtitle = "Show clock in status bar",
                                icon = androidx.compose.material.icons.Icons.Default.AccessTime,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_animations),
                                subtitle = "Enable UI animations",
                                icon = androidx.compose.material.icons.Icons.Default.Animation,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_reduce_motion),
                                subtitle = "Minimize animations",
                                icon = androidx.compose.material.icons.Icons.Default.Speed,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = false,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                        ),
                        colors = colors
                    )
                }

                // Emulation section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_emulation),
                        icon = androidx.compose.material.icons.Icons.Default.Speed,
                        color = colors.secondary,
                        items = listOf(
                            SettingsItem(
                                title = stringResource(R.string.settings_emulation_speed),
                                subtitle = "100%",
                                icon = androidx.compose.material.icons.Icons.Default.Speed,
                                onClick = { /* Speed slider */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_fast_forward),
                                subtitle = "2x speed",
                                icon = androidx.compose.material.icons.Icons.Default.FastForward,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_fast_forward_speed),
                                subtitle = "2x - 64x",
                                icon = androidx.compose.material.icons.Icons.Default.FastForward,
                                onClick = { /* Speed selector */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_rewind),
                                subtitle = "Enable rewind feature",
                                icon = androidx.compose.material.icons.Icons.Default.Replay,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_rewind_buffer),
                                subtitle = "30 seconds",
                                icon = androidx.compose.material.icons.Icons.Default.Memory,
                                onClick = { /* Buffer size */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_auto_save),
                                subtitle = "Auto save states",
                                icon = androidx.compose.material.icons.Icons.Default.Save,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_auto_save_interval),
                                subtitle = "Every 5 minutes",
                                icon = androidx.compose.material.icons.Icons.Default.Timer,
                                onClick = { /* Interval picker */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_core_options),
                                subtitle = "Per-core advanced options",
                                icon = androidx.compose.material.icons.Icons.Default.Tune,
                                onClick = { /* Core options */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_per_console),
                                subtitle = "Settings per console",
                                icon = androidx.compose.material.icons.Icons.Default.Devices,
                                onClick = { /* Per-console settings */ },
                            ),
                        ),
                        colors = colors
                    )
                }

                // Graphics section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_graphics),
                        icon = androidx.compose.material.icons.Icons.Default.DisplaySettings,
                        color = colors.tertiary,
                        items = listOf(
                            SettingsItem(
                                title = stringResource(R.string.settings_resolution),
                                subtitle = "Native (1x)",
                                icon = androidx.compose.material.icons.Icons.Default.HighQuality,
                                onClick = { /* Resolution picker */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_aspect_ratio),
                                subtitle = "Original",
                                icon = androidx.compose.material.icons.Icons.Default.AspectRatio,
                                onClick = { /* Aspect ratio picker */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_filter),
                                subtitle = "Bilinear",
                                icon = androidx.compose.material.icons.Icons.Default.FilterFrames,
                                onClick = { /* Filter picker */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_shader),
                                subtitle = "None",
                                icon = androidx.compose.material.icons.Icons.Default.Layers,
                                onClick = { /* Shader picker */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_vsync),
                                subtitle = "Enabled",
                                icon = androidx.compose.material.icons.Icons.Default.Sync,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_fullscreen),
                                subtitle = "Enabled",
                                icon = androidx.compose.material.icons.Icons.Default.Fullscreen,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_screen_layout),
                                subtitle = "Auto",
                                icon = androidx.compose.material.icons.Icons.Default.ViewComfy,
                                onClick = { /* Screen layout picker */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_swap_screens),
                                subtitle = "Disabled",
                                icon = androidx.compose.material.icons.Icons.Default.SwapVert,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = false,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_gap_size),
                                subtitle = "0px",
                                icon = androidx.compose.material.icons.Icons.Default.SpaceBar,
                                onClick = { /* Gap size picker */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_show_fps),
                                subtitle = "Show FPS counter",
                                icon = androidx.compose.material.icons.Icons.Default.Speed,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = false,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_show_battery),
                                subtitle = "Show battery in game",
                                icon = androidx.compose.material.icons.Icons.Default.BatteryFull,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                        ),
                        colors = colors
                    )
                }

                // Audio section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_audio),
                        icon = androidx.compose.material.icons.Icons.Default.VolumeUp,
                        color = Color(0xFFF5D58A), // Warning yellow
                        items = listOf(
                            SettingsItem(
                                title = stringResource(R.string.settings_volume),
                                subtitle = "100%",
                                icon = androidx.compose.material.icons.Icons.Default.VolumeUp,
                                onClick = { /* Volume slider */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_audio_latency),
                                subtitle = "100ms",
                                icon = androidx.compose.material.icons.Icons.Default.Timer,
                                onClick = { /* Latency picker */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_audio_interpolation),
                                subtitle = "Enabled",
                                icon = androidx.compose.material.icons.Icons.Default.GraphicEq,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_audio_high_quality),
                                subtitle = "Enabled",
                                icon = androidx.compose.material.icons.Icons.Default.HighQuality,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                        ),
                        colors = colors
                    )
                }

                // Controls section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_controls),
                        icon = androidx.compose.material.icons.Icons.Default.Gamepad,
                        color = colors.gameBoyGreen,
                        items = listOf(
                            SettingsItem(
                                title = stringResource(R.string.settings_controllers),
                                subtitle = "Manage controllers",
                                icon = androidx.compose.material.icons.Icons.Default.Bluetooth,
                                onClick = { /* Controllers */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_touch_controls),
                                subtitle = "Customize touch controls",
                                icon = androidx.compose.material.icons.Icons.Default.TouchApp,
                                onClick = { /* Touch controls */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_controller_profiles),
                                subtitle = "Create and manage profiles",
                                icon = androidx.compose.material.icons.Icons.Default.Person,
                                onClick = { /* Profiles */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_button_mapping),
                                subtitle = "Remap buttons",
                                icon = androidx.compose.material.icons.Icons.Default.KeyboardArrowRight,
                                onClick = { /* Button mapping */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_haptic_feedback),
                                subtitle = "Vibrate on button press",
                                icon = androidx.compose.material.icons.Icons.Default.Vibration,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_analog_deadzone),
                                subtitle = "15%",
                                icon = androidx.compose.material.icons.Icons.Default.Tune,
                                onClick = { /* Deadzone slider */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_trigger_deadzone),
                                subtitle = "10%",
                                icon = androidx.compose.material.icons.Icons.Default.Tune,
                                onClick = { /* Trigger deadzone */ },
                            ),
                        ),
                        colors = colors
                    )
                }

                // Saves section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_saves),
                        icon = androidx.compose.material.icons.Icons.Default.Save,
                        color = colors.gbaPurple,
                        items = listOf(
                            SettingsItem(
                                title = stringResource(R.string.settings_save_states),
                                subtitle = "Manage save states",
                                icon = androidx.compose.material.icons.Icons.Default.ContentSave,
                                onClick = { /* Save states */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_save_ram),
                                subtitle = "Manage battery saves",
                                icon = androidx.compose.material.icons.Icons.Default.BatteryChargingFull,
                                onClick = { /* Save RAM */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_auto_save_states),
                                subtitle = "Enabled",
                                icon = androidx.compose.material.icons.Icons.Default.Autorenew,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_quick_save_slot),
                                subtitle = "Slot 1",
                                icon = androidx.compose.material.icons.Icons.Default.FlashOn,
                                onClick = { /* Quick save slot */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_max_save_states),
                                subtitle = "10 per game",
                                icon = androidx.compose.material.icons.Icons.Default.Numbers,
                                onClick = { /* Max states */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_import_saves),
                                subtitle = "Import from files",
                                icon = androidx.compose.material.icons.Icons.Default.FileDownload,
                                onClick = { /* Import */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_export_saves),
                                subtitle = "Export to files",
                                icon = androidx.compose.material.icons.Icons.Default.FileUpload,
                                onClick = { /* Export */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_cloud_sync),
                                subtitle = "Not configured",
                                icon = androidx.compose.material.icons.Icons.Default.CloudSync,
                                onClick = { /* Cloud sync */ },
                            ),
                        ),
                        colors = colors
                    )
                }

                // Multiplayer section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_multiplayer),
                        icon = androidx.compose.material.icons.Icons.Default.Group,
                        color = colors.dsBlue,
                        items = listOf(
                            SettingsItem(
                                title = stringResource(R.string.settings_local_multiplayer),
                                subtitle = "Link cable / local wireless",
                                icon = androidx.compose.material.icons.Icons.Default.Usb,
                                onClick = { /* Local multiplayer */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_link_cable),
                                subtitle = "Enabled",
                                icon = androidx.compose.material.icons.Icons.Default.Link,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_online_multiplayer),
                                subtitle = "Netplay via server",
                                icon = androidx.compose.material.icons.Icons.Default.Wifi,
                                onClick = { /* Online multiplayer */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_multiplayer_port),
                                subtitle = "Default (6502)",
                                icon = androidx.compose.material.icons.Icons.Default.Router,
                                onClick = { /* Port */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_multiplayer_discovery),
                                subtitle = "Auto-discover peers",
                                icon = androidx.compose.material.icons.Icons.Default.Search,
                                trailing = {
                                    androidx.compose.material3.Switch(
                                        checked = true,
                                        onCheckedChange = { /* Toggle */ },
                                        colors = androidx.compose.material3.SwitchDefaults.colors(
                                            thumbColor = colors.primary,
                                            trackColor = colors.outlineVariant,
                                            checkedThumbColor = colors.primary,
                                            checkedTrackColor = colors.primaryContainer,
                                        ),
                                    )
                                },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_create_session),
                                subtitle = "Host a game",
                                icon = androidx.compose.material.icons.Icons.Default.Add,
                                onClick = { /* Create session */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_join_session),
                                subtitle = "Join a game",
                                icon = androidx.compose.material.icons.Icons.Default.Login,
                                onClick = { /* Join session */ },
                            ),
                        ),
                        colors = colors
                    )
                }

                // Storage section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_storage),
                        icon = androidx.compose.material.icons.Icons.Default.Storage,
                        color = colors.ndsRed,
                        items = listOf(
                            SettingsItem(
                                title = stringResource(R.string.settings_rom_folders),
                                subtitle = "2 folders configured",
                                icon = androidx.compose.material.icons.Icons.Default.Folder,
                                onClick = { /* ROM folders */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_save_location),
                                subtitle = "Internal storage / Mochi",
                                icon = androidx.compose.material.icons.Icons.Default.FolderOpen,
                                onClick = { /* Save location */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_cache_size),
                                subtitle = "45 MB",
                                icon = androidx.compose.material.icons.Icons.Default.DataUsage,
                                onClick = { /* Cache size */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_clear_cache),
                                subtitle = "Free up space",
                                icon = androidx.compose.material.icons.Icons.Default.DeleteSweep,
                                onClick = { /* Clear cache */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_backup),
                                subtitle = "Backup all data",
                                icon = androidx.compose.material.icons.Icons.Default.Backup,
                                onClick = { /* Backup */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_restore),
                                subtitle = "Restore from backup",
                                icon = androidx.compose.material.icons.Icons.Default.Restore,
                                onClick = { /* Restore */ },
                            ),
                        ),
                        colors = colors
                    )
                }

                // About section
                item {
                    SettingsSection(
                        title = stringResource(R.string.settings_about),
                        icon = androidx.compose.material.icons.Icons.Default.Info,
                        color = colors.outline,
                        items = listOf(
                            SettingsItem(
                                title = stringResource(R.string.settings_version),
                                subtitle = "1.0.0 (build 1)",
                                icon = androidx.compose.material.icons.Icons.Default.Tag,
                                onClick = null,
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_licenses),
                                subtitle = "Open source licenses",
                                icon = androidx.compose.material.icons.Icons.Default.Description,
                                onClick = { /* Licenses */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_credits),
                                subtitle = "Contributors and thanks",
                                icon = androidx.compose.material.icons.Icons.Default.People,
                                onClick = { /* Credits */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_privacy_policy),
                                subtitle = "Read privacy policy",
                                icon = androidx.compose.material.icons.Icons.Default.PrivacyTip,
                                onClick = { /* Privacy */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_github),
                                subtitle = "View on GitHub",
                                icon = androidx.compose.material.icons.Icons.Default.Code,
                                onClick = { /* GitHub */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_report_issue),
                                subtitle = "Report a bug",
                                icon = androidx.compose.material.icons.Icons.Default.BugReport,
                                onClick = { /* Report issue */ },
                            ),
                            SettingsItem(
                                title = stringResource(R.string.settings_check_updates),
                                subtitle = "Check for updates",
                                icon = androidx.compose.material.icons.Icons.Default.SystemUpdate,
                                onClick = { /* Check updates */ },
                            ),
                        ),
                        colors = colors
                    )
                }
            }

            // Bottom padding for navigation bar
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(80.dp))
        }
    }
}