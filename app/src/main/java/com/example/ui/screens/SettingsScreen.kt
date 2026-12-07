package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.ui.components.AppleSegmentedPillRow
import com.example.ui.theme.AppleBlue
import com.example.ui.theme.AppleElevatedDark
import com.example.ui.theme.AppleGlassStroke
import com.example.ui.theme.AppleGreen
import com.example.ui.theme.ApplePureBlack
import com.example.ui.theme.AppleRed
import com.example.ui.theme.AppleTextPrimary
import com.example.ui.theme.AppleTextSecondary

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onLanguageChange: (String) -> Unit,
    onQualityChange: (String) -> Unit,
    onWifiOnlyChange: (Boolean) -> Unit,
    onAutoNextChange: (Boolean) -> Unit,
    onClearCache: () -> Unit,
    onClearDownloads: () -> Unit,
    bottomContentPadding: Dp
) {
    val isArabic = preferences.isArabic

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ApplePureBlack)
            .statusBarsPadding(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 12.dp,
            bottom = bottomContentPadding + 28.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Text(
                text = if (isArabic) "الإعدادات" else "Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = AppleTextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        // Language Section
        item {
            SettingsGroupCard(
                title = if (isArabic) "اللغة والمظهر" else "Language"
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingsIconBadge(Icons.Rounded.Language, AppleBlue)
                    Text(
                        text = if (isArabic) "لغة التطبيق" else "App Language",
                        style = MaterialTheme.typography.titleMedium,
                        color = AppleTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
                AppleSegmentedPillRow(
                    options = listOf("العربية", "English"),
                    selectedIndex = if (isArabic) 0 else 1,
                    onSelect = { idx -> onLanguageChange(if (idx == 0) "ar" else "en") },
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                )
            }
        }

        // Playback & Downloads Section
        item {
            SettingsGroupCard(
                title = if (isArabic) "التشغيل والتحميل بدون نت" else "Playback & Offline"
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SettingsIconBadge(Icons.Rounded.HighQuality, AppleBlue)
                        Text(
                            text = if (isArabic) "جودة التحميل المفضلة" else "Download Quality",
                            style = MaterialTheme.typography.titleMedium,
                            color = AppleTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val qualities = listOf("1080p", "720p", "480p")
                    AppleSegmentedPillRow(
                        options = qualities,
                        selectedIndex = qualities.indexOf(preferences.preferredQuality).coerceAtLeast(0),
                        onSelect = { idx -> onQualityChange(qualities[idx]) }
                    )
                }

                HorizontalDivider(color = AppleGlassStroke, thickness = 0.5.dp)

                SettingsSwitchRow(
                    icon = Icons.Rounded.Wifi,
                    iconTint = AppleGreen,
                    title = if (isArabic) "التحميل عبر Wi-Fi فقط" else "Download on Wi-Fi Only",
                    subtitle = if (isArabic) "توفير بيانات الهاتف أثناء التحميل" else "Save cellular data while downloading",
                    checked = preferences.wifiOnlyDownloads,
                    onCheckedChange = onWifiOnlyChange,
                    testTag = "wifi_only_switch"
                )

                HorizontalDivider(color = AppleGlassStroke, thickness = 0.5.dp)

                SettingsSwitchRow(
                    icon = Icons.Rounded.SkipNext,
                    iconTint = AppleBlue,
                    title = if (isArabic) "تشغيل الحلقة التالية تلقائياً" else "Auto-Play Next Episode",
                    subtitle = if (isArabic) "انتقال سريع للحلقة التالية في المسلسلات والأنمي" else "Seamlessly advance episodes",
                    checked = preferences.autoNextEpisode,
                    onCheckedChange = onAutoNextChange,
                    testTag = "auto_next_switch"
                )
            }
        }

        // Storage & Cache Section
        item {
            SettingsGroupCard(
                title = if (isArabic) "التخزين والأداء" else "Storage & Speed"
            ) {
                SettingsActionRow(
                    icon = Icons.Rounded.CleaningServices,
                    iconTint = AppleBlue,
                    title = if (isArabic) "مسح ذاكرة الصور المؤقتة" else "Clear Image & App Cache",
                    onClick = onClearCache
                )
                HorizontalDivider(color = AppleGlassStroke, thickness = 0.5.dp)
                SettingsActionRow(
                    icon = Icons.Rounded.DeleteSweep,
                    iconTint = AppleRed,
                    title = if (isArabic) "حذف جميع التحميلات" else "Delete All Offline Downloads",
                    onClick = onClearDownloads
                )
            }
        }

        // Clean Privacy & Ad-Free Guarantee Card (NO technical server info)
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = AppleElevatedDark,
                border = BorderStroke(0.6.dp, AppleGlassStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SettingsIconBadge(Icons.Rounded.VerifiedUser, AppleGreen)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cinnmx",
                            style = MaterialTheme.typography.titleMedium,
                            color = AppleTextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isArabic) {
                                "تجربة مشاهدة فائقة السرعة، محمية وبدون إعلانات مزعجة، مع دعم المشاهدة بدون إنترنت."
                            } else {
                                "Ultra-fast, ad-free cinema experience with seamless offline playback."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = AppleTextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = AppleTextSecondary,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = AppleElevatedDark,
            border = BorderStroke(0.6.dp, AppleGlassStroke),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column { content() }
        }
    }
}

@Composable
private fun SettingsIconBadge(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon, iconTint)
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = AppleTextPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = AppleTextSecondary
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AppleBlue
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SettingsIconBadge(icon, iconTint)
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = AppleTextPrimary
        )
    }
}
