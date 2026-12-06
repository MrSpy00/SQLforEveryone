package com.aegissoft.sqlforeveryone.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aegissoft.sqlforeveryone.data.local.ThemeMode
import com.aegissoft.sqlforeveryone.data.local.UserSettings
import com.aegissoft.sqlforeveryone.engine.SqlSecurityGuard
import com.aegissoft.sqlforeveryone.ui.components.AppMotion
import com.aegissoft.sqlforeveryone.ui.components.CustomBrandIcons
import com.aegissoft.sqlforeveryone.ui.components.PrecisionSurfaceCard
import com.aegissoft.sqlforeveryone.ui.components.PressScaleCard
import com.aegissoft.sqlforeveryone.ui.components.StaggeredEntrance
import com.aegissoft.sqlforeveryone.ui.components.StatusPill
import com.aegissoft.sqlforeveryone.ui.components.highlightSql
import com.aegissoft.sqlforeveryone.ui.theme.JetBrainsMonoFamily
import com.aegissoft.sqlforeveryone.ui.theme.LocalSqlColors

private const val AEGISSOFT_URL = "https://aegissoft.com.tr/"
private const val GITHUB_URL = "https://github.com/MrSpy00"
private val ROW_CAP_OPTIONS = listOf(50, 100, 200, 500)

@Composable
fun SettingsScreen(
    settings: UserSettings,
    completedLessonsCount: Int,
    totalLessonsCount: Int,
    solvedChallengesCount: Int,
    totalChallengesCount: Int,
    generatedTablesCount: Int,
    onThemeModeChange: (ThemeMode) -> Unit,
    onEditorFontSizeChange: (Int) -> Unit,
    onSyntaxHighlightChange: (Boolean) -> Unit,
    onLineNumbersChange: (Boolean) -> Unit,
    onReducedMotionChange: (Boolean) -> Unit,
    onHapticFeedbackChange: (Boolean) -> Unit,
    onMaxResultRowsChange: (Int) -> Unit,
    onSafeQueryGuardChange: (Boolean) -> Unit,
    onResetSandbox: () -> Unit,
    onResetProgress: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sqlColors = LocalSqlColors.current
    var showResetSandboxDialog by remember { mutableStateOf(false) }
    var showResetProgressDialog by remember { mutableStateOf(false) }

    if (showResetSandboxDialog) {
        AlertDialog(
            onDismissRequest = { showResetSandboxDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.RestartAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("SQLite Çalışma Alanını Sıfırla") },
            text = {
                Text("Otomatik oluşturduğunuz tüm özel tablolar ve sorgu geçmişi silinecek; yerleşik eğitim tabloları başlangıç durumuna döndürülecektir.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetSandboxDialog = false
                        onResetSandbox()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Sıfırla", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetSandboxDialog = false }) {
                    Text("İptal", maxLines = 1, softWrap = false)
                }
            }
        )
    }

    if (showResetProgressDialog) {
        AlertDialog(
            onDismissRequest = { showResetProgressDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.DeleteForever,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Öğrenme İlerlemesini Sıfırla") },
            text = {
                Text("Tamamlanan tüm ders işaretleri, konu sınavı skorları ve çözülen SQL görev kayıtları kalıcı olarak temizlenecektir.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetProgressDialog = false
                        onResetProgress()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("İlerlemeyi Sil", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetProgressDialog = false }) {
                    Text("İptal", maxLines = 1, softWrap = false)
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item(key = "settings_header") {
            StaggeredEntrance(index = 0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = CustomBrandIcons.DockSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Stüdyo Yapılandırması",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Text(
                        text = "Ayarlar ve Hakkında",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }
        }

        // Theme & Visual Atmosphere
        item(key = "theme_section") {
            StaggeredEntrance(index = 1) {
                SettingsCard(
                    title = "Görünüm ve Tema",
                    icon = Icons.Filled.Palette
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            val selected = settings.themeMode == mode
                            val borderColor by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else sqlColors.hairlineBorder,
                                animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                                label = "theme_border"
                            )
                            val bg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                animationSpec = tween(200, easing = AppMotion.SmoothEaseOut),
                                label = "theme_bg"
                            )
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bg,
                                border = BorderStroke(1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onThemeModeChange(mode) }
                                    .testTag("theme_option_${mode.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                                        Text(
                                            text = mode.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = mode.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (selected) {
                                        StatusPill(
                                            text = "Aktif",
                                            containerColor = MaterialTheme.colorScheme.primary,
                                            contentColor = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // SQL Editor Customization
        item(key = "editor_section") {
            StaggeredEntrance(index = 2) {
                SettingsCard(
                    title = "SQL Editörü ve Konsol",
                    icon = Icons.Filled.Code
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Editör Yazı Boyutu",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                StatusPill(
                                    text = "${settings.editorFontSizeSp} sp",
                                    containerColor = sqlColors.warningContainer,
                                    contentColor = sqlColors.warning
                                )
                            }
                            Slider(
                                value = settings.editorFontSizeSp.toFloat(),
                                onValueChange = { onEditorFontSizeChange(it.toInt()) },
                                valueRange = 12f..20f,
                                steps = 7,
                                colors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = sqlColors.codeBackground,
                                border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = highlightSql(
                                        "SELECT ad_soyad, not_ortalamasi FROM ogrenciler WHERE sinif >= 2;",
                                        sqlColors,
                                        settings.syntaxHighlighting
                                    ),
                                    fontFamily = JetBrainsMonoFamily,
                                    fontSize = settings.editorFontSizeSp.sp,
                                    lineHeight = (settings.editorFontSizeSp + 6).sp,
                                    color = sqlColors.syntaxDefault,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = sqlColors.hairlineBorder)

                        SettingToggleRow(
                            title = "Sözdizimi Renklendirme",
                            subtitle = "SQL anahtar kelimelerini, fonksiyonları ve metinleri renklendir",
                            checked = settings.syntaxHighlighting,
                            onCheckedChange = onSyntaxHighlightChange,
                            testTag = "toggle_syntax_highlight"
                        )

                        HorizontalDivider(color = sqlColors.hairlineBorder)

                        SettingToggleRow(
                            title = "Satır Numaraları",
                            subtitle = "SQL editöründe ve örnek kod bloklarında satır sayacı göster",
                            checked = settings.showLineNumbers,
                            onCheckedChange = onLineNumbersChange,
                            testTag = "toggle_line_numbers"
                        )

                        HorizontalDivider(color = sqlColors.hairlineBorder)

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Maksimum Sonuç Satırı Sınırı",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Büyük sorgularda bellek ve arayüz akıcılığını korumak için üst sınır",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ROW_CAP_OPTIONS.forEach { cap ->
                                    val selected = settings.maxResultRows == cap
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) MaterialTheme.colorScheme.primary else sqlColors.hairlineBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onMaxResultRowsChange(cap) }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "$cap",
                                                fontFamily = JetBrainsMonoFamily,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Motion & Interaction
        item(key = "motion_section") {
            StaggeredEntrance(index = 3) {
                SettingsCard(
                    title = "Hareket ve Etkileşim",
                    icon = Icons.Filled.Animation
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingToggleRow(
                            title = "Azaltılmış Hareket Modu",
                            subtitle = "Geçiş ve yay animasyonlarını hafif solma moduna alır",
                            checked = settings.reducedMotion,
                            onCheckedChange = onReducedMotionChange,
                            testTag = "toggle_reduced_motion"
                        )
                        HorizontalDivider(color = sqlColors.hairlineBorder)
                        SettingToggleRow(
                            title = "Dokunsal Geri Bildirim",
                            subtitle = "Kart ve sekme etkileşimlerinde hafif titreşim yanıtı ver",
                            checked = settings.hapticFeedback,
                            onCheckedChange = onHapticFeedbackChange,
                            testTag = "toggle_haptics"
                        )
                    }
                }
            }
        }

        // Security & Workspace Management
        item(key = "security_section") {
            StaggeredEntrance(index = 4) {
                SettingsCard(
                    title = "Güvenlik ve Çalışma Alanı",
                    icon = Icons.Filled.Security
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        SettingToggleRow(
                            title = "Güvenli Sorgu Koruması",
                            subtitle = "DROP veya WHERE koşulsuz UPDATE/DELETE öncesi ek onay ister; ATTACH/PRAGMA kaçışları her zaman engellenir",
                            checked = settings.safeQueryGuard,
                            onCheckedChange = onSafeQueryGuardChange,
                            testTag = "toggle_safe_guard"
                        )

                        HorizontalDivider(color = sqlColors.hairlineBorder)

                        // Strictly equal-height single-line action buttons
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = { showResetSandboxDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, sqlColors.strongBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reset_sandbox_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.RestartAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Sandbox Sıfırla",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { showResetProgressDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reset_progress_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteForever,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "İlerlemeyi Sil",
                                    color = MaterialTheme.colorScheme.error,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // About, Academic Identity & Clean External Links (aegisSoft always lowercase aegis!)
        item(key = "about_section") {
            StaggeredEntrance(index = 5) {
                PrecisionSurfaceCard(
                    shape = RoundedCornerShape(20.dp),
                    showDotGrid = true,
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("about_project_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        // Brand header
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                                border = BorderStroke(1.dp, sqlColors.strongBorder),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = CustomBrandIcons.DatabaseLayers,
                                        contentDescription = "SQLforEveryone simgesi",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "SQLforEveryone",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Veri Tabanı Yönetim Sistemleri • v1.0",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Balanced 3-column progress stats (replaces cramped single-line summary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AboutStatBox(
                                value = "$completedLessonsCount/$totalLessonsCount",
                                label = "Dersler",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            AboutStatBox(
                                value = "$solvedChallengesCount/$totalChallengesCount",
                                label = "Görevler",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                            AboutStatBox(
                                value = generatedTablesCount.toString(),
                                label = "Üretilen DB",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }

                        // Project details — deliberately free of any personal identity data
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.School,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "Proje Künyesi",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                            border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                InfoKeyValueRow(label = "Proje Adı", value = "SQLforEveryone")
                                HorizontalDivider(color = sqlColors.hairlineBorder.copy(alpha = 0.6f))
                                InfoKeyValueRow(label = "Sürüm", value = "1.0.0", monospace = true)
                                HorizontalDivider(color = sqlColors.hairlineBorder.copy(alpha = 0.6f))
                                InfoKeyValueRow(label = "Veritabanı", value = "SQLite (çevrimdışı)", monospace = true)
                                HorizontalDivider(color = sqlColors.hairlineBorder.copy(alpha = 0.6f))
                                InfoKeyValueRow(label = "Geliştirici", value = "aegisSoft")
                            }
                        }

                        Text(
                            text = "Geliştirici Bağlantıları",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        // Clean aegisSoft Website Card (lowercase aegis, zero raw URL shown)
                        ExternalLinkCard(
                            title = "aegisSoft",
                            subtitle = "Resmi web sitesi ve yazılım projeleri",
                            icon = CustomBrandIcons.aegisSoftShield,
                            hapticEnabled = settings.hapticFeedback,
                            testTag = "link_aegissoft_card",
                            onClick = {
                                val opened = SqlSecurityGuard.openVerifiedExternalUrl(context, AEGISSOFT_URL)
                                if (!opened) {
                                    onShowMessage("Bağlantıyı açmak için cihazda uygun bir web tarayıcısı bulunamadı.")
                                }
                            }
                        )

                        // Clean GitHub Action Card (zero raw URL shown)
                        ExternalLinkCard(
                            title = "GitHub — MrSpy00",
                            subtitle = "Açık kaynak depolar ve geliştirici profili",
                            icon = CustomBrandIcons.GitHubMark,
                            hapticEnabled = settings.hapticFeedback,
                            testTag = "link_github_card",
                            onClick = {
                                val opened = SqlSecurityGuard.openVerifiedExternalUrl(context, GITHUB_URL)
                                if (!opened) {
                                    onShowMessage("Bağlantıyı açmak için cihazda uygun bir web tarayıcısı bulunamadı.")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AboutStatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val sqlColors = LocalSqlColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, sqlColors.hairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                softWrap = false
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    PrecisionSurfaceCard(shape = RoundedCornerShape(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            content()
        }
    }
}

@Composable
private fun SettingToggleRow(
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
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}

@Composable
private fun InfoKeyValueRow(
    label: String,
    value: String,
    monospace: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = value,
            fontFamily = if (monospace) JetBrainsMonoFamily else MaterialTheme.typography.titleSmall.fontFamily,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ExternalLinkCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    hapticEnabled: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val sqlColors = LocalSqlColors.current
    PressScaleCard(
        onClick = onClick,
        hapticEnabled = hapticEnabled,
        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        borderColor = sqlColors.hairlineBorder,
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(13.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, sqlColors.hairlineBorder),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "$title bağlantısını aç",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
