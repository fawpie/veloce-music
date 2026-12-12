@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class,
)
@file:Suppress("FunctionName", "ktlint:standard:no-wildcard-imports")

package com.metrolist.shared.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.*
import com.metrolist.shared.playback.QualityGuard
import com.metrolist.shared.playback.QualityGuardReason
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.icons.MetrolistIcons
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt

private val ViewPresets = listOf(1_000L, 5_000L, 10_000L, 50_000L, 100_000L, 500_000L, 1_000_000L)
private val LikePresets = listOf(50L, 100L, 250L, 500L, 1_000L, 5_000L)

@Composable
internal fun SettingsUiRegistryBuilder.registerQualityGuardSettings(
    @Suppress("UNUSED_PARAMETER") host: SharedSettingsHost,
) {
    val settings = Settings.shared
    val blockedLog by QualityGuard.blockedLog.collectAsState()

    page(
        id = SettingsPageId.QUALITY_GUARD,
        title = stringResource(Res.string.quality_guard_title),
        subtitle = stringResource(Res.string.quality_guard_subtitle),
        icon = MetrolistIcons.Outlined.Shield,
        tone = SettingsTone.CYAN,
    ) {
        group("general", stringResource(Res.string.general)) {
            switch(
                id = "qualityGuardEnabled",
                title = stringResource(Res.string.quality_guard_enabled),
                description = stringResource(Res.string.quality_guard_enabled_desc),
                checked = settings.qualityGuardEnabled,
            ) { settings.qualityGuardEnabled = it }
        }

        group("source", stringResource(Res.string.quality_guard_group_source)) {
            switch(
                id = "qualityGuardOfficialAtvOnly",
                title = stringResource(Res.string.quality_guard_official_atv_only),
                description = stringResource(Res.string.quality_guard_official_atv_only_desc),
                checked = settings.qualityGuardOfficialAtvOnly,
                enabled = settings.qualityGuardEnabled,
            ) { settings.qualityGuardOfficialAtvOnly = it }
            switch(
                id = "qualityGuardAllowOfficialVideos",
                title = stringResource(Res.string.quality_guard_allow_omv),
                description = stringResource(Res.string.quality_guard_allow_omv_desc),
                checked = settings.qualityGuardAllowOfficialVideos,
                enabled = settings.qualityGuardEnabled && settings.qualityGuardOfficialAtvOnly,
            ) { settings.qualityGuardAllowOfficialVideos = it }
        }

        group("popularity", stringResource(Res.string.quality_guard_group_popularity)) {
            switch(
                id = "qualityGuardMinViewsEnabled",
                title = stringResource(Res.string.quality_guard_min_views),
                description = stringResource(Res.string.quality_guard_min_views_desc),
                checked = settings.qualityGuardMinViewsEnabled,
                enabled = settings.qualityGuardEnabled,
            ) { settings.qualityGuardMinViewsEnabled = it }

            if (settings.qualityGuardEnabled && settings.qualityGuardMinViewsEnabled) {
                custom(
                    id = "qualityGuardMinViewsPicker",
                    title = stringResource(Res.string.quality_guard_min_views),
                ) {
                    ThresholdPicker(
                        currentValue = settings.qualityGuardMinViews,
                        presets = ViewPresets,
                        onValueSelected = { settings.qualityGuardMinViews = it },
                    )
                }
            }

            switch(
                id = "qualityGuardMinLikesEnabled",
                title = stringResource(Res.string.quality_guard_min_likes),
                description = stringResource(Res.string.quality_guard_min_likes_desc),
                checked = settings.qualityGuardMinLikesEnabled,
                enabled = settings.qualityGuardEnabled,
            ) { settings.qualityGuardMinLikesEnabled = it }

            if (settings.qualityGuardEnabled && settings.qualityGuardMinLikesEnabled) {
                custom(
                    id = "qualityGuardMinLikesPicker",
                    title = stringResource(Res.string.quality_guard_min_likes),
                ) {
                    ThresholdPicker(
                        currentValue = settings.qualityGuardMinLikes,
                        presets = LikePresets,
                        onValueSelected = { settings.qualityGuardMinLikes = it },
                    )
                }
            }
        }

        group("duration", stringResource(Res.string.quality_guard_group_duration)) {
            switch(
                id = "qualityGuardDurationEnabled",
                title = stringResource(Res.string.quality_guard_duration_enabled),
                description = stringResource(Res.string.quality_guard_duration_enabled_desc),
                checked = settings.qualityGuardDurationEnabled,
                enabled = settings.qualityGuardEnabled,
            ) { settings.qualityGuardDurationEnabled = it }

            inlineSlider(
                id = "qualityGuardMinDurationSec",
                title = stringResource(Res.string.quality_guard_min_duration),
                valueLabel = formatDurationSec(settings.qualityGuardMinDurationSec),
                value = settings.qualityGuardMinDurationSec.toFloat(),
                defaultValue = settings.defaultValue(settings::qualityGuardMinDurationSec).toFloat(),
                range = 0f..300f,
                steps = 59,
                enabled = settings.qualityGuardEnabled && settings.qualityGuardDurationEnabled,
            ) {
                val next = (it / 5f).roundToInt() * 5
                settings.qualityGuardMinDurationSec = next.coerceAtMost(settings.qualityGuardMaxDurationSec)
            }

            inlineSlider(
                id = "qualityGuardMaxDurationSec",
                title = stringResource(Res.string.quality_guard_max_duration),
                valueLabel = formatDurationSec(settings.qualityGuardMaxDurationSec),
                value = settings.qualityGuardMaxDurationSec.toFloat(),
                defaultValue = settings.defaultValue(settings::qualityGuardMaxDurationSec).toFloat(),
                range = 120f..1800f,
                steps = 55,
                enabled = settings.qualityGuardEnabled && settings.qualityGuardDurationEnabled,
            ) {
                val next = (it / 30f).roundToInt() * 30
                settings.qualityGuardMaxDurationSec = next.coerceAtLeast(settings.qualityGuardMinDurationSec)
            }
        }

        group("blacklist", stringResource(Res.string.quality_guard_group_blacklist)) {
            switch(
                id = "qualityGuardBlacklistEnabled",
                title = stringResource(Res.string.quality_guard_blacklist_enabled),
                description = stringResource(Res.string.quality_guard_blacklist_enabled_desc),
                checked = settings.qualityGuardBlacklistEnabled,
                enabled = settings.qualityGuardEnabled,
            ) { settings.qualityGuardBlacklistEnabled = it }

            if (settings.qualityGuardEnabled && settings.qualityGuardBlacklistEnabled) {
                custom(
                    id = "qualityGuardBlacklistEditor",
                    title = stringResource(Res.string.quality_guard_group_blacklist),
                ) {
                    KeywordBlacklistEditor(
                        rawKeywords = settings.qualityGuardBlacklistKeywords,
                        onKeywordsChanged = { settings.qualityGuardBlacklistKeywords = it },
                    )
                }
            }
        }

        group("log", stringResource(Res.string.quality_guard_group_log, blockedLog.size)) {
            custom(
                id = "qualityGuardBlockedLog",
                title = stringResource(Res.string.quality_guard_group_log, blockedLog.size),
            ) {
                BlockedLogPanel(
                    entries = blockedLog,
                    onClear = QualityGuard::clearLog,
                )
            }
        }
    }
}

@Composable
private fun ThresholdPicker(
    currentValue: Long,
    presets: List<Long>,
    onValueSelected: (Long) -> Unit,
) {
    var customInput by remember(currentValue) { mutableStateOf(currentValue.toString()) }
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            presets.forEach { preset ->
                FilterChip(
                    selected = currentValue == preset,
                    onClick = { onValueSelected(preset) },
                    label = { Text(QualityGuard.formatCompactCount(preset)) },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = customInput,
                onValueChange = { next -> customInput = next.filter(Char::isDigit).take(10) },
                label = { Text(stringResource(Res.string.quality_guard_custom_value)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    customInput.toLongOrNull()?.takeIf { it >= 0L }?.let(onValueSelected)
                },
            ) {
                Text(stringResource(Res.string.quality_guard_apply))
            }
        }
    }
}

@Composable
private fun KeywordBlacklistEditor(
    rawKeywords: String,
    onKeywordsChanged: (String) -> Unit,
) {
    val keywords = remember(rawKeywords) { QualityGuard.parsedKeywords(rawKeywords) }
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            keywords.forEach { keyword ->
                InputChip(
                    selected = false,
                    onClick = {
                        onKeywordsChanged(QualityGuard.formatKeywords(keywords.filterNot { it == keyword }))
                    },
                    label = { Text(keyword) },
                    trailingIcon = {
                        Icon(
                            imageVector = MetrolistIcons.Filled.Clear,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    },
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(stringResource(Res.string.quality_guard_blacklist_add_hint)) },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            Button(
                onClick = {
                    val trimmed = draft.trim()
                    if (trimmed.isNotEmpty()) {
                        onKeywordsChanged(QualityGuard.formatKeywords(keywords + trimmed))
                        draft = ""
                    }
                },
            ) {
                Text(stringResource(Res.string.quality_guard_blacklist_add))
            }
        }
        OutlinedButton(
            onClick = { onKeywordsChanged(QualityGuard.DEFAULT_BLACKLIST_KEYWORDS) },
        ) {
            Text(stringResource(Res.string.quality_guard_blacklist_reset))
        }
    }
}

@Composable
private fun BlockedLogPanel(
    entries: List<com.metrolist.shared.playback.QualityGuardLogEntry>,
    onClear: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (entries.isEmpty()) {
            Text(
                text = stringResource(Res.string.quality_guard_log_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onClear) {
                    Text(stringResource(Res.string.quality_guard_log_clear))
                }
            }
            entries.take(20).forEach { entry ->
                val reasonText =
                    when (entry.reason) {
                        QualityGuardReason.UNOFFICIAL_UGC -> stringResource(Res.string.quality_guard_reason_ugc)
                        QualityGuardReason.TOO_SHORT -> stringResource(Res.string.quality_guard_reason_short)
                        QualityGuardReason.TOO_LONG -> stringResource(Res.string.quality_guard_reason_long)
                        QualityGuardReason.BLACKLISTED_KEYWORD -> stringResource(Res.string.quality_guard_reason_keyword)
                        QualityGuardReason.LOW_VIEWS -> stringResource(Res.string.quality_guard_reason_views)
                        QualityGuardReason.LOW_LIKES -> stringResource(Res.string.quality_guard_reason_likes)
                    }
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = entry.artist,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = reasonText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Medium,
                            )
                            if (entry.detail.isNotBlank()) {
                                Text(
                                    text = entry.detail,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
    }
}

private fun formatDurationSec(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "$mins:${secs.toString().padStart(2, '0')}"
}
