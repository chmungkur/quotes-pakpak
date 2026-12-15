package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.BuildConfig
import com.example.data.local.DeduplicationAuditReport
import com.example.data.preferences.AppPreferences
import com.example.ui.components.AnimatedActionIconButton
import com.example.ui.components.PakpakOlesBorder
import com.example.ui.components.rememberReduceMotion
import com.example.ui.theme.QuotesPakpakThemeTokens
import com.example.ui.theme.ThemeMode
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
  preferences: AppPreferences,
  totalQuotesCount: Int,
  quotesPakpakCount: Int,
  umpamaPakpakCount: Int,
  pantunPakpakCount: Int,
  dedupReport: DeduplicationAuditReport?,
  isAdPrivacyOptionsRequired: Boolean = false,
  onOpenAdPrivacyOptions: () -> Unit = {},
  onSetDailyNotificationEnabled: (Boolean) -> Unit,
  onSetDailyNotificationTime: (Int, Int) -> Unit,
  onSetThemeMode: (ThemeMode) -> Unit = {},
  onBack: () -> Unit,
  onShowMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  val reduceMotion = rememberReduceMotion()
  var showTimePicker by remember { mutableStateOf(false) }
  var showPrivacyDialog by remember { mutableStateOf(false) }
  var showAboutDialog by remember { mutableStateOf(false) }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        onSetDailyNotificationEnabled(true)
      } else {
        onSetDailyNotificationEnabled(false)
        onShowMessage("Izin notifikasi ditolak. Aktifkan di Pengaturan perangkat bila ingin menerima kutipan harian.")
      }
    }

  fun handleNotificationSwitch(enable: Boolean) {
    if (!enable) {
      onSetDailyNotificationEnabled(false)
      return
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      val granted =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
          PackageManager.PERMISSION_GRANTED
      if (granted) {
        onSetDailyNotificationEnabled(true)
      } else {
        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    } else {
      onSetDailyNotificationEnabled(true)
    }
  }

  Scaffold(
    topBar = {
      Column {
        TopAppBar(
          title = {
            Text(
              text = "Pengaturan & Informasi",
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          },
          navigationIcon = {
            AnimatedActionIconButton(
              onClick = onBack,
              reduceMotion = reduceMotion,
              modifier = Modifier.testTag("settings_back_btn"),
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
            }
          },
        )
        PakpakOlesBorder(modifier = Modifier.fillMaxWidth().height(6.dp))
      }
    }
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(16.dp)
          .testTag("settings_screen"),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // 0. Tampilan Aplikasi (Mode Tema)
      Text(
        text = "Tampilan Aplikasi",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Filled.Palette,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            Column {
              Text(
                text = "Tema Warna",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
              )
              Text(
                text = "Pilih tampilan terang, gelap, atau ikuti pengaturan sistem.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            val options =
              listOf(
                Triple(ThemeMode.SYSTEM, "Sistem", Icons.Filled.BrightnessAuto),
                Triple(ThemeMode.LIGHT, "Terang", Icons.Filled.LightMode),
                Triple(ThemeMode.DARK, "Gelap", Icons.Filled.DarkMode),
              )
            options.forEachIndexed { idx, (modeOption, label, icon) ->
              SegmentedButton(
                selected = preferences.themeMode == modeOption,
                onClick = { onSetThemeMode(modeOption) },
                shape = SegmentedButtonDefaults.itemShape(index = idx, count = options.size),
                icon = {
                  Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                  )
                },
                modifier = Modifier.testTag("settings_theme_${modeOption.name.lowercase()}"),
              ) {
                Text(
                  text = label,
                  maxLines = 1,
                  softWrap = false,
                  overflow = TextOverflow.Ellipsis,
                )
              }
            }
          }
        }
      }

      // 1. Notifikasi Kutipan Harian
      Text(
        text = "Pengingat Harian",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 60.dp)
                .clickable { handleNotificationSwitch(!preferences.dailyNotificationEnabled) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.NotificationsActive,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
              Text(
                text = "Notifikasi Kutipan Harian",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
              )
              Text(
                text = "Kirim satu petuah atau umpama Pakpak secara luring setiap hari.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(
              checked = preferences.dailyNotificationEnabled,
              onCheckedChange = { handleNotificationSwitch(it) },
              modifier = Modifier.testTag("settings_daily_notif_switch"),
            )
          }

          if (isAdPrivacyOptionsRequired) {
            if (isAdPrivacyOptionsRequired) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 56.dp)
                  .clickable { onOpenAdPrivacyOptions() }
                  .padding(horizontal = 16.dp, vertical = 12.dp)
                  .testTag("settings_ad_privacy_options_btn"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.PrivacyTip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
              )
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  "Opsi Privasi Iklan",
                  style = MaterialTheme.typography.bodyLarge,
                  fontWeight = FontWeight.Medium,
                )
                Text(
                  "Tinjau atau ubah persetujuan privasi iklan Google AdMob.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Row(
              modifier =
                Modifier.fillMaxWidth()
                  .heightIn(min = 56.dp)
                  .clickable { onOpenAdPrivacyOptions() }
                  .padding(horizontal = 16.dp, vertical = 12.dp)
                  .testTag("settings_ad_privacy_options_btn"),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                imageVector = Icons.Filled.PrivacyTip,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
              )
              Spacer(Modifier.width(12.dp))
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  "Opsi Privasi Iklan",
                  style = MaterialTheme.typography.bodyLarge,
                  fontWeight = FontWeight.Medium,
                )
                Text(
                  "Tinjau atau ubah persetujuan privasi iklan Google AdMob.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable { showTimePicker = true }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("settings_notif_time_btn"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.AccessTime,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Waktu Notifikasi",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
              )
              Text(
                text = "Ketuk untuk mengubah jam pengingat harian",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primaryContainer,
            ) {
              Text(
                text =
                  String.format(
                    Locale.US,
                    "%02d:%02d",
                    preferences.dailyNotificationHour,
                    preferences.dailyNotificationMinute,
                  ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
              )
            }
          }
        }
      }

      // 2. Statistik Koleksi Sastra Lisan
      Text(
        text = "Koleksi Literasi Luring",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.MenuBook,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(10.dp))
            Text(
              text = "$totalQuotesCount Koleksi Bahasa Pakpak Aktif",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            StatBadgeBox("Quotes", quotesPakpakCount, Modifier.weight(1f))
            StatBadgeBox("Umpama", umpamaPakpakCount, Modifier.weight(1f))
            StatBadgeBox("Pantun", pantunPakpakCount, Modifier.weight(1f))
          }

          if (dedupReport != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                imageVector = Icons.Filled.Verified,
                contentDescription = null,
                tint = QuotesPakpakThemeTokens.semanticColors.verified,
                modifier = Modifier.size(16.dp),
              )
              Spacer(Modifier.width(6.dp))
              val filteredCount = dedupReport.rejectedExactCount + dedupReport.rejectedNearTextCount
              Text(
                text = "Integritas data: ${dedupReport.acceptedCount} unik, $filteredCount duplikat disaring.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }

      // 3. Privasi & Tentang Aplikasi
      Text(
        text = "Privasi & Aplikasi",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.fillMaxWidth()) {
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable { showPrivacyDialog = true }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("settings_privacy_btn"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.PrivacyTip,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("Kebijakan Privasi", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
              Text(
                "Tanpa akun, tanpa pelacakan pribadi, editor 100% luring.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
          Row(
            modifier =
              Modifier.fillMaxWidth()
                .heightIn(min = 56.dp)
                .clickable { showAboutDialog = true }
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .testTag("settings_about_btn"),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = Icons.Filled.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.secondary,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text("Tentang QUOTES PAKPAK", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
              Text(
                "Versi ${BuildConfig.VERSION_NAME} • Warisan Sastra Pakpak",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }

  if (showTimePicker) {
    val timeState =
      rememberTimePickerState(
        initialHour = preferences.dailyNotificationHour,
        initialMinute = preferences.dailyNotificationMinute,
        is24Hour = true,
      )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      title = { Text("Pilih Jam Pengingat") },
      text = { TimePicker(state = timeState) },
      confirmButton = {
        Button(
          onClick = {
            onSetDailyNotificationTime(timeState.hour, timeState.minute)
            showTimePicker = false
          },
          modifier = Modifier.testTag("settings_time_confirm_btn"),
        ) {
          Text("Simpan")
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) { Text("Batal") }
      },
    )
  }

  if (showPrivacyDialog) {
    AlertDialog(
      onDismissRequest = { showPrivacyDialog = false },
      title = { Text("Kebijakan Privasi") },
      text = {
        Column(
          modifier = Modifier.verticalScroll(rememberScrollState()),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Text(
            "1. Tanpa Akun & Tanpa Unggahan Data",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            "QUOTES PAKPAK tidak mewajibkan pendaftaran atau login. Favorit, folder koleksi, karya grafis, dan foto yang Anda sunting tersimpan sepenuhnya secara luring di memori internal perangkat Anda.",
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            "2. Pemilih Foto Resmi Android",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            "Aplikasi memakai Android Photo Picker sehingga Anda hanya memberi akses pada foto spesifik yang Anda pilih untuk diedit, tanpa meminta izin akses seluruh galeri.",
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            "3. Layanan Iklan (AdMob)",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            "Iklan dikelola oleh Google Mobile Ads (AdMob) untuk mendukung pemeliharaan aplikasi gratis tanpa mengganggu fungsi editor maupun membaca luring.",
            style = MaterialTheme.typography.bodySmall,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { showPrivacyDialog = false }) { Text("Mengerti") }
      },
    )
  }

  if (showAboutDialog) {
    AlertDialog(
      onDismissRequest = { showAboutDialog = false },
      title = { Text("Tentang QUOTES PAKPAK") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            "QUOTES PAKPAK (v${BuildConfig.VERSION_NAME})",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
          Text(
            "Aplikasi pelestarian sastra lisan, petuah bijak, umpama, dan pantun masyarakat Pakpak Dairi yang dipadukan dengan Studio Karya grafis profesional secara luring.",
            style = MaterialTheme.typography.bodySmall,
          )
          Text(
            "Njuah-njuah mo kita karina!",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      },
      confirmButton = {
        TextButton(onClick = { showAboutDialog = false }) { Text("Tutup") }
      },
    )
  }
}

@Composable
private fun StatBadgeBox(
  label: String,
  count: Int,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = "$count",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
