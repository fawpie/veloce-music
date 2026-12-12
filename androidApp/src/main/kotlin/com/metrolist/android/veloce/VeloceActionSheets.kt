@file:OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)

package com.metrolist.android.veloce

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.metrolist.android.LocalPlaylistAdder
import com.metrolist.android.listentogether.AndroidListenTogetherManager
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.android.viewmodels.PlaylistViewModel
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.db.entities.PlaylistEntity
import com.metrolist.shared.db.entities.PlaylistSongMap
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.veloce_add_done
import com.metrolist.shared.generated.resources.veloce_add_to_playlist
import com.metrolist.shared.generated.resources.veloce_add_to_playlist_title
import com.metrolist.shared.generated.resources.veloce_add_to_queue
import com.metrolist.shared.generated.resources.veloce_added_to_playlists
import com.metrolist.shared.generated.resources.veloce_card_style_blur
import com.metrolist.shared.generated.resources.veloce_card_style_cassette
import com.metrolist.shared.generated.resources.veloce_card_style_classic
import com.metrolist.shared.generated.resources.veloce_card_style_editorial
import com.metrolist.shared.generated.resources.veloce_card_style_minimal_center
import com.metrolist.shared.generated.resources.veloce_card_style_neon_glass
import com.metrolist.shared.generated.resources.veloce_card_style_polaroid
import com.metrolist.shared.generated.resources.veloce_card_style_vinyl
import com.metrolist.shared.generated.resources.veloce_card_theme_amoled
import com.metrolist.shared.generated.resources.veloce_card_theme_contrast
import com.metrolist.shared.generated.resources.veloce_card_theme_light
import com.metrolist.shared.generated.resources.veloce_card_theme_night
import com.metrolist.shared.generated.resources.veloce_card_theme_paper
import com.metrolist.shared.generated.resources.veloce_card_theme_sunset
import com.metrolist.shared.generated.resources.veloce_card_theme_vibrant
import com.metrolist.shared.generated.resources.veloce_account_sign_in_desc
import com.metrolist.shared.generated.resources.veloce_choose_cover
import com.metrolist.shared.generated.resources.veloce_collab_badge
import com.metrolist.shared.generated.resources.veloce_collab_create_desc
import com.metrolist.shared.generated.resources.veloce_collab_create_toggle
import com.metrolist.shared.generated.resources.veloce_collab_disable
import com.metrolist.shared.generated.resources.veloce_collab_disabled_msg
import com.metrolist.shared.generated.resources.veloce_collab_enable
import com.metrolist.shared.generated.resources.veloce_collab_enabled_msg
import com.metrolist.shared.generated.resources.veloce_collab_invalid_link
import com.metrolist.shared.generated.resources.veloce_collab_join_action
import com.metrolist.shared.generated.resources.veloce_collab_join_hint
import com.metrolist.shared.generated.resources.veloce_collab_join_title
import com.metrolist.shared.generated.resources.veloce_collab_joined_msg
import com.metrolist.shared.generated.resources.veloce_collab_refresh_invite
import com.metrolist.shared.generated.resources.veloce_collab_section
import com.metrolist.shared.generated.resources.veloce_collab_share_invite
import com.metrolist.shared.generated.resources.veloce_copy_link
import com.metrolist.shared.generated.resources.veloce_create
import com.metrolist.shared.generated.resources.veloce_create_playlist
import com.metrolist.shared.generated.resources.veloce_delete_playlist
import com.metrolist.shared.generated.resources.veloce_delete_playlist_confirm
import com.metrolist.shared.generated.resources.veloce_driving_mode
import com.metrolist.shared.generated.resources.veloce_edit_playlist
import com.metrolist.shared.generated.resources.veloce_go_to_album
import com.metrolist.shared.generated.resources.veloce_go_to_artist
import com.metrolist.shared.generated.resources.veloce_jam_suggest_current
import com.metrolist.shared.generated.resources.veloce_jam_suggested_toast
import com.metrolist.shared.generated.resources.veloce_link_copied
import com.metrolist.shared.generated.resources.veloce_mix_cinematic
import com.metrolist.shared.generated.resources.veloce_mix_custom
import com.metrolist.shared.generated.resources.veloce_mix_dj
import com.metrolist.shared.generated.resources.veloce_mix_off
import com.metrolist.shared.generated.resources.veloce_mix_radio
import com.metrolist.shared.generated.resources.veloce_mix_section
import com.metrolist.shared.generated.resources.veloce_mix_smooth
import com.metrolist.shared.generated.resources.veloce_mix_vdip
import com.metrolist.shared.generated.resources.veloce_pin_playlist
import com.metrolist.shared.generated.resources.veloce_play_all
import com.metrolist.shared.generated.resources.veloce_play_next
import com.metrolist.shared.generated.resources.veloce_shuffle_all
import com.metrolist.shared.generated.resources.veloce_playlist_description_hint
import com.metrolist.shared.generated.resources.veloce_playlist_name_hint
import com.metrolist.shared.generated.resources.veloce_playlist_pinned
import com.metrolist.shared.generated.resources.veloce_playlist_privacy
import com.metrolist.shared.generated.resources.veloce_playlist_unpinned
import com.metrolist.shared.generated.resources.veloce_playlist_updated
import com.metrolist.shared.generated.resources.veloce_unpin_playlist
import com.metrolist.shared.generated.resources.veloce_pitch_label
import com.metrolist.shared.generated.resources.veloce_preset_nightcore
import com.metrolist.shared.generated.resources.veloce_preset_normal
import com.metrolist.shared.generated.resources.veloce_preset_slowed
import com.metrolist.shared.generated.resources.veloce_preset_sped_up
import com.metrolist.shared.generated.resources.veloce_privacy_private
import com.metrolist.shared.generated.resources.veloce_privacy_public
import com.metrolist.shared.generated.resources.veloce_privacy_unlisted
import com.metrolist.shared.generated.resources.veloce_privacy_updated
import com.metrolist.shared.generated.resources.veloce_remove_cover
import com.metrolist.shared.generated.resources.veloce_remove_from_playlist
import com.metrolist.shared.generated.resources.veloce_reset
import com.metrolist.shared.generated.resources.veloce_save
import com.metrolist.shared.generated.resources.veloce_save_to_gallery
import com.metrolist.shared.generated.resources.veloce_saved_to_gallery
import com.metrolist.shared.generated.resources.veloce_selected_count
import com.metrolist.shared.generated.resources.veloce_share
import com.metrolist.shared.generated.resources.veloce_share_failed
import com.metrolist.shared.generated.resources.veloce_share_lyric_card
import com.metrolist.shared.generated.resources.veloce_sleep_timer
import com.metrolist.shared.generated.resources.veloce_sleep_timer_cancel
import com.metrolist.shared.generated.resources.veloce_sleep_timer_end_track
import com.metrolist.shared.generated.resources.veloce_song_count_short
import com.metrolist.shared.generated.resources.veloce_speed_label
import com.metrolist.shared.generated.resources.veloce_speed_pitch_title
import com.metrolist.shared.generated.resources.veloce_start_radio
import com.metrolist.shared.model.AlbumItem
import com.metrolist.shared.model.ArtistItem
import com.metrolist.shared.model.PlaylistItem
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.YTItem
import com.metrolist.shared.model.displayThumbnailUrl
import com.metrolist.shared.playlist.uploadStoredPlaylistCover
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.state.GlobalYouTubeRepository
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.VeloceMixMode
import com.metrolist.shared.ui.theme.veloceSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

@Composable
fun VeloceSongMenuSheet(
    song: SongItem,
    isFromPlayer: Boolean = false,
    onDismiss: () -> Unit,
    onOpenArtist: ((String) -> Unit)? = null,
    onOpenAlbum: ((String) -> Unit)? = null,
    onRemoveFromPlaylist: (() -> Unit)? = null,
    onOpenSpeedPitch: (() -> Unit)? = null,
    onOpenDrivingMode: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val addToPlaylist = LocalPlaylistAdder.current
    val themeState = LocalVeloceThemeState.current
    val settings = Settings.shared
    val sleepState = playerConnection?.sleepTimerState?.collectAsState()?.value
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showSleepSheet by remember { mutableStateOf(false) }

    val songUrl = "https://music.youtube.com/watch?v=${song.id}"
    val copiedMsg = stringResource(Res.string.veloce_link_copied)

    if (showSleepSheet) {
        VeloceSleepTimerSheet(
            onDismiss = {
                showSleepSheet = false
                onDismiss()
            },
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF12151C),
        contentColor = Color.White,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = song.displayThumbnailUrl,
                    contentDescription = song.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = song.artists.joinToString(", ") { it.name }.ifBlank { "-" },
                        style = MaterialTheme.typography.bodySmall,
                        color = themeState.secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            SheetActionRow(
                icon = VeloceIcons.QueueNext,
                label = stringResource(Res.string.veloce_play_next),
                onClick = {
                    playerConnection?.playNext(song)
                    onDismiss()
                },
            )
            SheetActionRow(
                icon = VeloceIcons.Queue,
                label = stringResource(Res.string.veloce_add_to_queue),
                onClick = {
                    playerConnection?.addToQueue(song)
                    onDismiss()
                },
            )
            SheetActionRow(
                icon = VeloceIcons.PlaylistAdd,
                label = stringResource(Res.string.veloce_add_to_playlist),
                onClick = {
                    onDismiss()
                    addToPlaylist(listOf(song))
                },
            )
            SheetActionRow(
                icon = VeloceIcons.Radio,
                label = stringResource(Res.string.veloce_start_radio),
                onClick = {
                    playerConnection?.startRadio(song)
                    onDismiss()
                },
            )

            val artistId = song.artists.firstOrNull()?.id
            if (!artistId.isNullOrBlank() && onOpenArtist != null) {
                SheetActionRow(
                    icon = VeloceIcons.Person,
                    label = stringResource(Res.string.veloce_go_to_artist),
                    onClick = {
                        onDismiss()
                        onOpenArtist(artistId)
                    },
                )
            }

            val albumId = song.album?.id
            if (!albumId.isNullOrBlank() && onOpenAlbum != null) {
                SheetActionRow(
                    icon = VeloceIcons.MusicNote,
                    label = stringResource(Res.string.veloce_go_to_album),
                    onClick = {
                        onDismiss()
                        onOpenAlbum(albumId)
                    },
                )
            }

            val timerBadge =
                if (sleepState?.isActive == true) {
                    val mins = (((sleepState.remainingMs ?: 0L).coerceAtLeast(0L)) / 60_000L).toInt()
                    if (sleepState.finishCurrentSong) "1" else "${mins.coerceAtLeast(1)}m"
                } else {
                    null
                }
            SheetActionRow(
                icon = VeloceIcons.Timer,
                label = stringResource(Res.string.veloce_sleep_timer),
                trailingBadge = timerBadge,
                accentColor = themeState.accentColor,
                onClick = { showSleepSheet = true },
            )

            if (isFromPlayer && onOpenSpeedPitch != null) {
                val speedNow = playerConnection?.playbackSpeedFlow?.collectAsState()?.value ?: 1f
                val pitchNow = playerConnection?.playbackPitchFlow?.collectAsState()?.value ?: 1f
                val studioBadge =
                    if (kotlin.math.abs(speedNow - 1f) > 0.02f || kotlin.math.abs(pitchNow - 1f) > 0.02f) {
                        String.format(Locale.US, "%.2fx", speedNow)
                    } else {
                        null
                    }
                SheetActionRow(
                    icon = VeloceIcons.Speed,
                    label = stringResource(Res.string.veloce_speed_pitch_title),
                    trailingBadge = studioBadge,
                    accentColor = themeState.accentColor,
                    onClick = {
                        onDismiss()
                        onOpenSpeedPitch()
                    },
                )
            }

            if (isFromPlayer && onOpenDrivingMode != null) {
                SheetActionRow(
                    icon = VeloceIcons.Car,
                    label = stringResource(Res.string.veloce_driving_mode),
                    onClick = {
                        onDismiss()
                        onOpenDrivingMode()
                    },
                )
            }

            val jamManager = AndroidListenTogetherManager.currentManager
            val inJamRoom = jamManager?.isInRoom?.collectAsState()?.value == true
            if (inJamRoom) {
                val suggestedToast = stringResource(Res.string.veloce_jam_suggested_toast)
                SheetActionRow(
                    icon = VeloceIcons.Group,
                    label = stringResource(Res.string.veloce_jam_suggest_current),
                    tint = Color(0xFF4ADE80),
                    onClick = {
                        AndroidListenTogetherManager.suggestTrack(song)
                        Toast.makeText(context, suggestedToast, Toast.LENGTH_SHORT).show()
                        onDismiss()
                    },
                )
            }

            SheetActionRow(
                icon = VeloceIcons.Share,
                label = stringResource(Res.string.veloce_share),
                onClick = {
                    val shareText = "${song.title} - ${song.artists.joinToString(", ") { it.name }}\n$songUrl"
                    val intent =
                        Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                    context.startActivity(Intent.createChooser(intent, song.title))
                    onDismiss()
                },
            )
            SheetActionRow(
                icon = VeloceIcons.Link,
                label = stringResource(Res.string.veloce_copy_link),
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cm?.setPrimaryClip(ClipData.newPlainText("Veloce", songUrl))
                    Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
            )

            if (onRemoveFromPlaylist != null) {
                SheetActionRow(
                    icon = VeloceIcons.Delete,
                    label = stringResource(Res.string.veloce_remove_from_playlist),
                    tint = Color(0xFFEF4444),
                    onClick = {
                        onRemoveFromPlaylist()
                        onDismiss()
                    },
                )
            }

            // Conditional Quick Mix Mode Switcher (only shown in Full Player when Mix/Crossfade is active)
            if (isFromPlayer && settings.crossfadeEnabled) {
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = stringResource(Res.string.veloce_mix_section),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = themeState.accentColor,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    val modes =
                        listOf(
                            VeloceMixMode.SMOOTH to stringResource(Res.string.veloce_mix_smooth),
                            VeloceMixMode.DJ_CLUB to stringResource(Res.string.veloce_mix_dj),
                            VeloceMixMode.RADIO_QUICK to stringResource(Res.string.veloce_mix_radio),
                            VeloceMixMode.V_DIP to stringResource(Res.string.veloce_mix_vdip),
                            VeloceMixMode.CINEMATIC to stringResource(Res.string.veloce_mix_cinematic),
                            VeloceMixMode.CUSTOM to stringResource(Res.string.veloce_mix_custom),
                            VeloceMixMode.OFF to stringResource(Res.string.veloce_mix_off),
                        )
                    modes.forEach { (mode, label) ->
                        FilterChip(
                            selected = settings.veloceMixMode == mode,
                            onClick = { settings.applyVeloceMixMode(mode) },
                            label = { Text(label) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VeloceSleepTimerSheet(
    onDismiss: () -> Unit,
) {
    val playerConnection = LocalPlayerConnection.current
    val themeState = LocalVeloceThemeState.current
    val sleepState = playerConnection?.sleepTimerState?.collectAsState()?.value
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF12151C),
        contentColor = Color.White,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(Res.string.veloce_sleep_timer),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(bottom = 4.dp),
            )
            listOf(15, 30, 45, 60).forEach { mins ->
                SheetActionRow(
                    icon = VeloceIcons.Timer,
                    label = "$mins min",
                    onClick = {
                        playerConnection?.startSleepTimer(mins * 60_000L, fadeOut = true, finishCurrentSong = false)
                        onDismiss()
                    },
                )
            }
            SheetActionRow(
                icon = VeloceIcons.MusicNote,
                label = stringResource(Res.string.veloce_sleep_timer_end_track),
                onClick = {
                    playerConnection?.startSleepTimer(0L, fadeOut = true, finishCurrentSong = true)
                    onDismiss()
                },
            )
            if (sleepState?.isActive == true) {
                SheetActionRow(
                    icon = VeloceIcons.Close,
                    label = stringResource(Res.string.veloce_sleep_timer_cancel),
                    tint = themeState.accentColor,
                    onClick = {
                        playerConnection.cancelSleepTimer()
                        onDismiss()
                    },
                )
            }
        }
    }
}

enum class VelocePlaylistPrivacy(
    val apiValue: String,
) {
    PRIVATE("PRIVATE"),
    UNLISTED("UNLISTED"),
    PUBLIC("PUBLIC"),
}

object VelocePlaylistPrivacyStore {
    private const val PREFS_NAME = "veloce_playlist_privacy"

    fun getPrivacy(
        context: Context,
        playlistId: String,
    ): VelocePlaylistPrivacy {
        val raw =
            context
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(playlistId.removePrefix("VL"), VelocePlaylistPrivacy.PRIVATE.name)
        return VelocePlaylistPrivacy.entries.firstOrNull { it.name == raw } ?: VelocePlaylistPrivacy.PRIVATE
    }

    suspend fun setPrivacy(
        context: Context,
        playlistId: String,
        remoteBrowseId: String?,
        privacy: VelocePlaylistPrivacy,
    ): Boolean {
        context
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(playlistId.removePrefix("VL"), privacy.name)
            .apply()
        remoteBrowseId?.removePrefix("VL")?.takeIf { it.isNotBlank() }?.let { cleanRemote ->
            context
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(cleanRemote, privacy.name)
                .apply()
            val cookie = Settings.shared.innerTubeCookie
            if (cookie.isNotBlank()) {
                return withContext(Dispatchers.IO) {
                    syncRemotePlaylistPrivacy(cleanRemote, privacy, cookie)
                }
            }
        }
        return true
    }

    private fun syncRemotePlaylistPrivacy(
        cleanPlaylistId: String,
        privacy: VelocePlaylistPrivacy,
        cookie: String,
    ): Boolean =
        runCatching {
            val sapisid =
                cookie
                    .split(";")
                    .map { it.trim() }
                    .firstOrNull { it.startsWith("SAPISID=") || it.startsWith("__Secure-3PAPISID=") }
                    ?.substringAfter("=")
                    .orEmpty()
            if (sapisid.isBlank()) return@runCatching false
            val ts = System.currentTimeMillis() / 1000L
            val origin = "https://music.youtube.com"
            val sha1 =
                MessageDigest
                    .getInstance("SHA-1")
                    .digest("$ts $sapisid $origin".toByteArray())
                    .joinToString("") { "%02x".format(it) }
            val conn = (URL("https://music.youtube.com/youtubei/v1/browse/edit_playlist").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Cookie", cookie)
                setRequestProperty("Origin", origin)
                setRequestProperty("X-Origin", origin)
                setRequestProperty("Authorization", "SAPISIDHASH ${ts}_$sha1")
            }
            val payload =
                """{"context":{"client":{"clientName":"WEB_REMIX","clientVersion":"1.20241127.01.00"}},"playlistId":"$cleanPlaylistId","actions":[{"action":"ACTION_SET_PLAYLIST_PRIVACY","playlistPrivacy":"${privacy.apiValue}"}]}"""
            conn.outputStream.use { it.write(payload.toByteArray()) }
            val code = conn.responseCode
            conn.disconnect()
            code in 200..299
        }.getOrDefault(false)
}

/**
 * YouTube Music-compatible Collaborative Playlist store & InnerTube API helper.
 * Uses SAPISIDHASH authenticated InnerTube endpoints so playlists created or converted in Veloce
 * work seamlessly with both Veloce and the official YouTube Music app via standard `jct=` invite links.
 */
object VelocePlaylistCollaborationStore {
    private const val PREFS_NAME = "veloce_playlist_collab"
    private val jctRegex = Regex("""jct=([A-Za-z0-9_\-]+)""")
    private val inviteUrlRegex = Regex("""https?://(?:music\.)?youtube\.com/playlist\?[^"\\s]+""")
    var version by mutableIntStateOf(0)
        private set

    private fun cleanKey(id: String): String = id.removePrefix("VL").trim()

    fun isCollaborative(
        context: Context,
        playlistId: String,
        remoteBrowseId: String? = null,
    ): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.getBoolean("enabled_${cleanKey(playlistId)}", false)) return true
        val remote = remoteBrowseId?.let(::cleanKey)?.takeIf { it.isNotBlank() }
        return remote != null && prefs.getBoolean("enabled_$remote", false)
    }

    fun getInviteLink(
        context: Context,
        playlistId: String,
        remoteBrowseId: String? = null,
    ): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val remote = remoteBrowseId?.let(::cleanKey)?.takeIf { it.isNotBlank() }
        return (remote?.let { prefs.getString("invite_$it", null) }
            ?: prefs.getString("invite_${cleanKey(playlistId)}", null))
            ?.takeIf { it.isNotBlank() }
    }

    private fun saveState(
        context: Context,
        playlistId: String,
        remoteBrowseId: String?,
        enabled: Boolean,
        inviteUrl: String?,
    ) {
        val editor = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        val localKey = cleanKey(playlistId)
        editor.putBoolean("enabled_$localKey", enabled)
        if (inviteUrl != null) editor.putString("invite_$localKey", inviteUrl) else editor.remove("invite_$localKey")
        remoteBrowseId?.let(::cleanKey)?.takeIf { it.isNotBlank() }?.let { rKey ->
            editor.putBoolean("enabled_$rKey", enabled)
            if (inviteUrl != null) editor.putString("invite_$rKey", inviteUrl) else editor.remove("invite_$rKey")
        }
        editor.apply()
        version++
    }

    suspend fun enableCollaboration(
        context: Context,
        playlistId: String,
        remoteBrowseId: String?,
    ): Result<String> {
        val cookie = Settings.shared.innerTubeCookie
        val cleanRemote = (remoteBrowseId ?: playlistId).let(::cleanKey)
        if (cookie.isBlank() || cleanRemote.isBlank() || cleanRemote.startsWith("LP")) {
            return Result.failure(IllegalStateException("LOGIN_REQUIRED"))
        }
        // YouTube Music requires playlists to be UNLISTED or PUBLIC before collaboration can be turned on
        if (VelocePlaylistPrivacyStore.getPrivacy(context, playlistId) == VelocePlaylistPrivacy.PRIVATE) {
            VelocePlaylistPrivacyStore.setPrivacy(context, playlistId, cleanRemote, VelocePlaylistPrivacy.UNLISTED)
        }
        return withContext(Dispatchers.IO) {
            val enablePayload =
                """{"context":{"client":{"clientName":"WEB_REMIX","clientVersion":"1.20241127.01.00"}},"playlistId":"$cleanRemote","actions":[{"action":"ACTION_SET_PLAYLIST_COLLABORATION","allowCollaboration":true},{"action":"ACTION_CREATE_COLLABORATION_INVITE_LINK"}]}"""
            val enableResp = postInnerTube("https://music.youtube.com/youtubei/v1/browse/edit_playlist", enablePayload, cookie)
            var inviteUrl = extractInviteUrl(enableResp, cleanRemote)
            if (inviteUrl == null) {
                // Fallback: query settings editor to read the active jct collaboration token
                val editorPayload =
                    """{"context":{"client":{"clientName":"WEB_REMIX","clientVersion":"1.20241127.01.00"}},"playlistId":"$cleanRemote"}"""
                val editorResp = postInnerTube("https://music.youtube.com/youtubei/v1/playlist/get_settings_editor", editorPayload, cookie)
                inviteUrl = extractInviteUrl(editorResp, cleanRemote)
            }
            val finalUrl = inviteUrl ?: "https://music.youtube.com/playlist?list=$cleanRemote"
            saveState(context, playlistId, cleanRemote, enabled = true, inviteUrl = finalUrl)
            Result.success(finalUrl)
        }
    }

    suspend fun refreshInviteLink(
        context: Context,
        playlistId: String,
        remoteBrowseId: String?,
    ): Result<String> {
        val cookie = Settings.shared.innerTubeCookie
        val cleanRemote = (remoteBrowseId ?: playlistId).let(::cleanKey)
        if (cookie.isBlank() || cleanRemote.isBlank()) {
            return Result.failure(IllegalStateException("LOGIN_REQUIRED"))
        }
        return withContext(Dispatchers.IO) {
            val revokePayload =
                """{"context":{"client":{"clientName":"WEB_REMIX","clientVersion":"1.20241127.01.00"}},"playlistId":"$cleanRemote","actions":[{"action":"ACTION_REVOKE_COLLABORATION_INVITE_LINK"},{"action":"ACTION_CREATE_COLLABORATION_INVITE_LINK"}]}"""
            val resp = postInnerTube("https://music.youtube.com/youtubei/v1/browse/edit_playlist", revokePayload, cookie)
            var inviteUrl = extractInviteUrl(resp, cleanRemote)
            if (inviteUrl == null) {
                val editorPayload =
                    """{"context":{"client":{"clientName":"WEB_REMIX","clientVersion":"1.20241127.01.00"}},"playlistId":"$cleanRemote"}"""
                val editorResp = postInnerTube("https://music.youtube.com/youtubei/v1/playlist/get_settings_editor", editorPayload, cookie)
                inviteUrl = extractInviteUrl(editorResp, cleanRemote)
            }
            val finalUrl = inviteUrl ?: "https://music.youtube.com/playlist?list=$cleanRemote"
            saveState(context, playlistId, cleanRemote, enabled = true, inviteUrl = finalUrl)
            Result.success(finalUrl)
        }
    }

    suspend fun disableCollaboration(
        context: Context,
        playlistId: String,
        remoteBrowseId: String?,
    ): Boolean {
        val cookie = Settings.shared.innerTubeCookie
        val cleanRemote = (remoteBrowseId ?: playlistId).let(::cleanKey)
        val ok =
            if (cookie.isNotBlank() && cleanRemote.isNotBlank() && !cleanRemote.startsWith("LP")) {
                withContext(Dispatchers.IO) {
                    val payload =
                        """{"context":{"client":{"clientName":"WEB_REMIX","clientVersion":"1.20241127.01.00"}},"playlistId":"$cleanRemote","actions":[{"action":"ACTION_SET_PLAYLIST_COLLABORATION","allowCollaboration":false}]}"""
                    postInnerTube("https://music.youtube.com/youtubei/v1/browse/edit_playlist", payload, cookie) != null
                }
            } else {
                true
            }
        saveState(context, playlistId, cleanRemote, enabled = false, inviteUrl = null)
        return ok
    }

    fun parseInviteUrl(rawInput: String): Pair<String, String?>? {
        val trimmed = rawInput.trim()
        if (trimmed.isBlank()) return null
        val urlToken =
            Regex("""https?://\S+""").find(trimmed)?.value ?: trimmed
        val uri = runCatching { Uri.parse(urlToken) }.getOrNull()
        val listParam = uri?.getQueryParameter("list")?.removePrefix("VL")?.trim()
        val jctParam = uri?.getQueryParameter("jct")?.trim()?.takeIf { it.isNotBlank() }
        if (!listParam.isNullOrBlank()) {
            return listParam to jctParam
        }
        // Fallback: allow pasting a raw YouTube playlist ID directly
        val rawId = trimmed.removePrefix("VL").trim()
        if (rawId.length >= 12 && rawId.all { it.isLetterOrDigit() || it == '_' || it == '-' }) {
            return rawId to null
        }
        return null
    }

    suspend fun joinCollaborativePlaylist(
        context: Context,
        rawUrl: String,
    ): Result<String> {
        val (listId, jct) = parseInviteUrl(rawUrl) ?: return Result.failure(IllegalArgumentException("INVALID_LINK"))
        val cookie = Settings.shared.innerTubeCookie
        return withContext(Dispatchers.IO) {
            // If an official jct invite token is present, touch the YouTube Music invite URL with session cookies
            // so YouTube Music registers the user as a collaborator on the playlist.
            if (!jct.isNullOrBlank() && cookie.isNotBlank()) {
                runCatching {
                    val inviteEndpoint = "https://music.youtube.com/playlist?list=$listId&jct=$jct"
                    val conn = (URL(inviteEndpoint).openConnection() as HttpURLConnection).apply {
                        requestMethod = "GET"
                        instanceFollowRedirects = true
                        connectTimeout = 8000
                        readTimeout = 8000
                        setRequestProperty("Cookie", cookie)
                        setRequestProperty(
                            "User-Agent",
                            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36",
                        )
                    }
                    conn.responseCode
                    conn.disconnect()
                }
            }
            // Save the playlist to library so it stays accessible in Library -> Playlists
            runCatching { GlobalYouTubeRepository.instance.setPlaylistSaved(listId, true) }
            val fullUrl =
                if (!jct.isNullOrBlank()) {
                    "https://music.youtube.com/playlist?list=$listId&jct=$jct"
                } else {
                    "https://music.youtube.com/playlist?list=$listId"
                }
            saveState(context, listId, listId, enabled = true, inviteUrl = fullUrl)
            Result.success(listId)
        }
    }

    private fun extractInviteUrl(
        responseBody: String?,
        cleanPlaylistId: String,
    ): String? {
        if (responseBody.isNullOrBlank()) return null
        val unescaped = responseBody.replace("\\u0026", "&").replace("\\/", "/")
        val jctMatch = jctRegex.find(unescaped)?.groupValues?.getOrNull(1)
        if (!jctMatch.isNullOrBlank()) {
            return "https://music.youtube.com/playlist?list=$cleanPlaylistId&jct=$jctMatch"
        }
        val directUrl = inviteUrlRegex.find(unescaped)?.value
        if (!directUrl.isNullOrBlank() && directUrl.contains("list=")) {
            return directUrl.replace("www.youtube.com", "music.youtube.com")
        }
        return null
    }

    private fun postInnerTube(
        url: String,
        payload: String,
        cookie: String,
    ): String? =
        runCatching {
            val sapisid =
                cookie
                    .split(";")
                    .map { it.trim() }
                    .firstOrNull { it.startsWith("SAPISID=") || it.startsWith("__Secure-3PAPISID=") }
                    ?.substringAfter("=")
                    .orEmpty()
            if (sapisid.isBlank()) return@runCatching null
            val ts = System.currentTimeMillis() / 1000L
            val origin = "https://music.youtube.com"
            val sha1 =
                MessageDigest
                    .getInstance("SHA-1")
                    .digest("$ts $sapisid $origin".toByteArray())
                    .joinToString("") { "%02x".format(it) }
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Cookie", cookie)
                setRequestProperty("Origin", origin)
                setRequestProperty("X-Origin", origin)
                setRequestProperty("Authorization", "SAPISIDHASH ${ts}_$sha1")
            }
            conn.outputStream.use { it.write(payload.toByteArray()) }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() }
            conn.disconnect()
            if (code in 200..299) body else null
        }.getOrNull()
}

internal fun decodeAndCompressCoverBytes(
    context: Context,
    uri: Uri,
): ByteArray? =
    runCatching {
        val raw = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return@runCatching null
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(raw, 0, raw.size, opts)
        val maxDim = maxOf(opts.outWidth, opts.outHeight).coerceAtLeast(1)
        val sample = (maxDim / 1024).coerceAtLeast(1)
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = BitmapFactory.decodeByteArray(raw, 0, raw.size, decodeOpts) ?: return@runCatching raw
        val out = ByteArrayOutputStream()
        bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
        out.toByteArray()
    }.getOrNull()

@Composable
fun VeloceCreatePlaylistDialog(
    initialSongs: List<SongItem> = emptyList(),
    onDismiss: () -> Unit,
    onCreated: () -> Unit = {},
) {
    val context = LocalContext.current
    val database: MusicDatabase = koinInject()
    val themeState = LocalVeloceThemeState.current
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var privacy by remember { mutableStateOf(VelocePlaylistPrivacy.PRIVATE) }
    var collaborative by remember { mutableStateOf(false) }
    var pickedCoverUri by remember { mutableStateOf<Uri?>(null) }
    var creating by remember { mutableStateOf(false) }
    val collabCopiedMsg = stringResource(Res.string.veloce_collab_enabled_msg)
    val collabLoginMsg = stringResource(Res.string.veloce_account_sign_in_desc)

    val coverPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) pickedCoverUri = uri
        }

    AlertDialog(
        onDismissRequest = { if (!creating) onDismiss() },
        containerColor = Color(0xFF151922),
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = { Text(stringResource(Res.string.veloce_create_playlist), fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    placeholder = { Text(stringResource(Res.string.veloce_playlist_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text(stringResource(Res.string.veloce_playlist_description_hint)) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(Res.string.veloce_playlist_privacy),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.78f),
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    VelocePlaylistPrivacy.entries.forEach { opt ->
                        val label =
                            when (opt) {
                                VelocePlaylistPrivacy.PRIVATE -> stringResource(Res.string.veloce_privacy_private)
                                VelocePlaylistPrivacy.UNLISTED -> stringResource(Res.string.veloce_privacy_unlisted)
                                VelocePlaylistPrivacy.PUBLIC -> stringResource(Res.string.veloce_privacy_public)
                            }
                        FilterChip(
                            selected = privacy == opt,
                            onClick = {
                                privacy = opt
                                if (opt == VelocePlaylistPrivacy.PRIVATE) collaborative = false
                            },
                            label = { Text(label) },
                        )
                    }
                }
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(VeloceIcons.Group, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(20.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(Res.string.veloce_collab_create_toggle),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        )
                        Text(
                            text = stringResource(Res.string.veloce_collab_create_desc),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.68f),
                        )
                    }
                    Switch(
                        checked = collaborative,
                        onCheckedChange = { want ->
                            collaborative = want
                            if (want && privacy == VelocePlaylistPrivacy.PRIVATE) {
                                privacy = VelocePlaylistPrivacy.UNLISTED
                            }
                        },
                    )
                }
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .clickable {
                                coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (pickedCoverUri != null) {
                        AsyncImage(
                            model = pickedCoverUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(6.dp)),
                        )
                    } else {
                        Icon(VeloceIcons.Image, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(22.dp))
                    }
                    Text(
                        text = stringResource(Res.string.veloce_choose_cover),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                    )
                    if (pickedCoverUri != null) {
                        IconButton(onClick = { pickedCoverUri = null }, modifier = Modifier.size(28.dp)) {
                            Icon(VeloceIcons.Close, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.trim().isNotEmpty() && !creating,
                colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                onClick = {
                    val trimmed = title.trim()
                    val desc = description.trim()
                    creating = true
                    scope.launch {
                        var collabInviteUrl: String? = null
                        var collabNeedsLogin = false
                        withContext(Dispatchers.IO) {
                            val remoteId =
                                if (Settings.shared.innerTubeCookie.isNotBlank()) {
                                    GlobalYouTubeRepository.instance.createPlaylist(trimmed).getOrNull()
                                } else {
                                    null
                                }
                            val localId = PlaylistEntity.generatePlaylistId()
                            val entity =
                                PlaylistEntity(
                                    id = localId,
                                    name = trimmed,
                                    description = desc.ifBlank { null },
                                    browseId = remoteId,
                                    isLocal = remoteId == null,
                                )
                            database.dao().insert(entity)
                            val effectivePrivacy =
                                if (collaborative && privacy == VelocePlaylistPrivacy.PRIVATE) {
                                    VelocePlaylistPrivacy.UNLISTED
                                } else {
                                    privacy
                                }
                            VelocePlaylistPrivacyStore.setPrivacy(context, localId, remoteId, effectivePrivacy)
                            if (remoteId != null && desc.isNotBlank()) {
                                GlobalYouTubeRepository.instance.setPlaylistDescription(remoteId, desc)
                            }
                            pickedCoverUri?.let { uri ->
                                decodeAndCompressCoverBytes(context, uri)?.let { bytes ->
                                    uploadStoredPlaylistCover(
                                        database = database,
                                        repository = GlobalYouTubeRepository.instance,
                                        id = localId,
                                        image = bytes,
                                    )
                                }
                            }
                            initialSongs.forEachIndexed { idx, s ->
                                if (remoteId != null) {
                                    GlobalYouTubeRepository.instance.addToPlaylist(remoteId, s.id)
                                }
                                database.dao().insert(
                                    PlaylistSongMap(
                                        songId = s.id,
                                        playlistId = localId,
                                        position = idx,
                                    ),
                                )
                            }
                            if (collaborative) {
                                if (remoteId != null) {
                                    collabInviteUrl =
                                        VelocePlaylistCollaborationStore
                                            .enableCollaboration(context, localId, remoteId)
                                            .getOrNull()
                                } else {
                                    collabNeedsLogin = true
                                }
                            }
                        }
                        if (collabInviteUrl != null) {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("Veloce Collab", collabInviteUrl))
                            Toast.makeText(context, collabCopiedMsg, Toast.LENGTH_LONG).show()
                        } else if (collabNeedsLogin) {
                            Toast.makeText(context, collabLoginMsg, Toast.LENGTH_SHORT).show()
                        }
                        creating = false
                        onCreated()
                        onDismiss()
                    }
                },
            ) {
                Text(stringResource(Res.string.veloce_create), color = themeState.onAccentColor, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !creating) {
                Text(stringResource(Res.string.cancel), color = Color.White.copy(alpha = 0.78f))
            }
        },
    )
}

@Composable
fun VeloceJoinCollaborativePlaylistDialog(
    onDismiss: () -> Unit,
    onJoined: (String) -> Unit,
) {
    val context = LocalContext.current
    val themeState = LocalVeloceThemeState.current
    val scope = rememberCoroutineScope()
    var linkText by remember { mutableStateOf("") }
    var joining by remember { mutableStateOf(false) }
    val successMsg = stringResource(Res.string.veloce_collab_joined_msg)
    val failedMsg = stringResource(Res.string.veloce_collab_invalid_link)

    AlertDialog(
        onDismissRequest = { if (!joining) onDismiss() },
        containerColor = Color(0xFF151922),
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(VeloceIcons.Group, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(22.dp))
                Text(stringResource(Res.string.veloce_collab_join_title), fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = linkText,
                    onValueChange = { linkText = it },
                    placeholder = { Text(stringResource(Res.string.veloce_collab_join_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = linkText.isNotBlank() && !joining,
                colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                onClick = {
                    joining = true
                    scope.launch {
                        val res = VelocePlaylistCollaborationStore.joinCollaborativePlaylist(context, linkText)
                        joining = false
                        res.onSuccess { joinedId ->
                            Toast.makeText(context, successMsg, Toast.LENGTH_SHORT).show()
                            onDismiss()
                            onJoined(joinedId)
                        }.onFailure {
                            Toast.makeText(context, failedMsg, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
            ) {
                if (joining) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = themeState.onAccentColor,
                    )
                } else {
                    Text(stringResource(Res.string.veloce_collab_join_action), color = themeState.onAccentColor, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !joining) {
                Text(stringResource(Res.string.cancel), color = Color.White.copy(alpha = 0.78f))
            }
        },
    )
}

@Composable
fun VelocePlaylistMenuSheet(
    playlistId: String,
    playlistInfo: PlaylistItem?,
    songs: List<SongItem>,
    viewModel: PlaylistViewModel,
    onDismiss: () -> Unit,
    onDeleted: () -> Unit,
) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val themeState = LocalVeloceThemeState.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var currentPrivacy by remember(playlistId) {
        mutableStateOf(VelocePlaylistPrivacyStore.getPrivacy(context, playlistId))
    }
    val collabVersion = VelocePlaylistCollaborationStore.version
    var isCollaborative by remember(playlistId, playlistInfo?.id, collabVersion) {
        mutableStateOf(VelocePlaylistCollaborationStore.isCollaborative(context, playlistId, playlistInfo?.id))
    }
    var collabBusy by remember { mutableStateOf(false) }

    val updatedMsg = stringResource(Res.string.veloce_playlist_updated)
    val privacyUpdatedMsg = stringResource(Res.string.veloce_privacy_updated)
    val copiedMsg = stringResource(Res.string.veloce_link_copied)
    val collabEnabledMsg = stringResource(Res.string.veloce_collab_enabled_msg)
    val collabDisabledMsg = stringResource(Res.string.veloce_collab_disabled_msg)
    val collabInviteCopiedMsg = stringResource(Res.string.veloce_link_copied)
    val collabLoginMsg = stringResource(Res.string.veloce_account_sign_in_desc)

    val coverPicker =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                scope.launch {
                    val bytes = withContext(Dispatchers.IO) { decodeAndCompressCoverBytes(context, uri) }
                    if (bytes != null) {
                        viewModel.uploadPlaylistCover(bytes) { res ->
                            if (res.isSuccess) {
                                Toast.makeText(context, updatedMsg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    onDismiss()
                }
            }
        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF12151C),
        contentColor = Color.White,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = playlistInfo?.thumbnail ?: songs.firstOrNull()?.displayThumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(8.dp)),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = playlistInfo?.title ?: "Playlist",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${songs.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.65f),
                    )
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))

            val isPinned = Settings.shared.isVelocePlaylistPinned(playlistInfo?.id ?: playlistId)
            val pinnedToastMsg = stringResource(Res.string.veloce_playlist_pinned)
            val unpinnedToastMsg = stringResource(Res.string.veloce_playlist_unpinned)
            SheetActionRow(
                icon = VeloceIcons.Pin,
                label = stringResource(if (isPinned) Res.string.veloce_unpin_playlist else Res.string.veloce_pin_playlist),
                tint = if (isPinned) themeState.accentColor else Color.White,
                onClick = {
                    val nowPinned = Settings.shared.toggleVelocePlaylistPin(playlistInfo?.id ?: playlistId)
                    Toast.makeText(context, if (nowPinned) pinnedToastMsg else unpinnedToastMsg, Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
            )
            SheetActionRow(
                icon = VeloceIcons.Edit,
                label = stringResource(Res.string.veloce_edit_playlist),
                onClick = { showEditDialog = true },
            )
            SheetActionRow(
                icon = VeloceIcons.Image,
                label = stringResource(Res.string.veloce_choose_cover),
                onClick = {
                    coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
            )
            if (!playlistInfo?.customThumbnail.isNullOrBlank()) {
                SheetActionRow(
                    icon = VeloceIcons.Close,
                    label = stringResource(Res.string.veloce_remove_cover),
                    onClick = {
                        viewModel.removePlaylistCover(removeFromYouTube = true) {
                            Toast.makeText(context, updatedMsg, Toast.LENGTH_SHORT).show()
                        }
                        onDismiss()
                    },
                )
            }

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(VeloceIcons.Lock, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(Res.string.veloce_playlist_privacy),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VelocePlaylistPrivacy.entries.forEach { opt ->
                        val label =
                            when (opt) {
                                VelocePlaylistPrivacy.PRIVATE -> stringResource(Res.string.veloce_privacy_private)
                                VelocePlaylistPrivacy.UNLISTED -> stringResource(Res.string.veloce_privacy_unlisted)
                                VelocePlaylistPrivacy.PUBLIC -> stringResource(Res.string.veloce_privacy_public)
                            }
                        FilterChip(
                            selected = currentPrivacy == opt,
                            onClick = {
                                currentPrivacy = opt
                                scope.launch {
                                    VelocePlaylistPrivacyStore.setPrivacy(
                                        context = context,
                                        playlistId = playlistId,
                                        remoteBrowseId = playlistInfo?.id,
                                        privacy = opt,
                                    )
                                    Toast.makeText(context, privacyUpdatedMsg, Toast.LENGTH_SHORT).show()
                                }
                            },
                            label = { Text(label) },
                        )
                    }
                }
            }

            if (playlistInfo?.isEditable != false && playlistId != "liked") {
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(VeloceIcons.Group, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(18.dp))
                        Text(
                            text = stringResource(Res.string.veloce_collab_section),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.weight(1f),
                        )
                        if (isCollaborative) {
                            Box(
                                modifier =
                                    Modifier
                                        .clip(CircleShape)
                                        .background(Color(0xFF4ADE80).copy(alpha = 0.2f))
                                        .padding(horizontal = 8.dp, vertical = 3.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.veloce_collab_badge),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF4ADE80),
                                )
                            }
                        }
                    }

                    if (!isCollaborative) {
                        Text(
                            text = stringResource(Res.string.veloce_collab_create_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.68f),
                        )
                        Button(
                            enabled = !collabBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                            onClick = {
                                collabBusy = true
                                scope.launch {
                                    val res =
                                        VelocePlaylistCollaborationStore.enableCollaboration(
                                            context = context,
                                            playlistId = playlistId,
                                            remoteBrowseId = playlistInfo?.id,
                                        )
                                    collabBusy = false
                                    res.onSuccess { inviteUrl ->
                                        isCollaborative = true
                                        if (currentPrivacy == VelocePlaylistPrivacy.PRIVATE) {
                                            currentPrivacy = VelocePlaylistPrivacy.UNLISTED
                                        }
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("Veloce Collab", inviteUrl))
                                        Toast.makeText(context, collabEnabledMsg, Toast.LENGTH_SHORT).show()
                                        val intent =
                                            Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, playlistInfo?.title ?: "Playlist")
                                                putExtra(Intent.EXTRA_TEXT, "${playlistInfo?.title ?: "Playlist"}\n$inviteUrl")
                                            }
                                        context.startActivity(Intent.createChooser(intent, playlistInfo?.title))
                                    }.onFailure {
                                        Toast.makeText(context, collabLoginMsg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            if (collabBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = themeState.onAccentColor,
                                )
                            } else {
                                Text(
                                    text = stringResource(Res.string.veloce_collab_enable),
                                    color = themeState.onAccentColor,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    } else {
                        val cachedInvite =
                            VelocePlaylistCollaborationStore.getInviteLink(context, playlistId, playlistInfo?.id)
                                ?: "https://music.youtube.com/playlist?list=${(playlistInfo?.id ?: playlistId).removePrefix("VL")}"
                        SheetActionRow(
                            icon = VeloceIcons.Share,
                            label = stringResource(Res.string.veloce_collab_share_invite),
                            tint = themeState.accentColor,
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("Veloce Collab", cachedInvite))
                                Toast.makeText(context, collabInviteCopiedMsg, Toast.LENGTH_SHORT).show()
                                val intent =
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, playlistInfo?.title ?: "Playlist")
                                        putExtra(Intent.EXTRA_TEXT, "${playlistInfo?.title ?: "Playlist"}\n$cachedInvite")
                                    }
                                context.startActivity(Intent.createChooser(intent, playlistInfo?.title))
                                onDismiss()
                            },
                        )
                        SheetActionRow(
                            icon = VeloceIcons.Refresh,
                            label = stringResource(Res.string.veloce_collab_refresh_invite),
                            onClick = {
                                if (collabBusy) return@SheetActionRow
                                collabBusy = true
                                scope.launch {
                                    val res =
                                        VelocePlaylistCollaborationStore.refreshInviteLink(
                                            context = context,
                                            playlistId = playlistId,
                                            remoteBrowseId = playlistInfo?.id,
                                        )
                                    collabBusy = false
                                    res.onSuccess { newUrl ->
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("Veloce Collab", newUrl))
                                        Toast.makeText(context, collabInviteCopiedMsg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                        )
                        SheetActionRow(
                            icon = VeloceIcons.Close,
                            label = stringResource(Res.string.veloce_collab_disable),
                            tint = Color(0xFFEF4444),
                            onClick = {
                                if (collabBusy) return@SheetActionRow
                                collabBusy = true
                                scope.launch {
                                    VelocePlaylistCollaborationStore.disableCollaboration(
                                        context = context,
                                        playlistId = playlistId,
                                        remoteBrowseId = playlistInfo?.id,
                                    )
                                    collabBusy = false
                                    isCollaborative = false
                                    Toast.makeText(context, collabDisabledMsg, Toast.LENGTH_SHORT).show()
                                }
                            },
                        )
                    }
                }
            }

            if (songs.isNotEmpty()) {
                SheetActionRow(
                    icon = VeloceIcons.Add,
                    label = stringResource(Res.string.veloce_add_to_queue),
                    onClick = {
                        playerConnection?.addToQueue(songs)
                        onDismiss()
                    },
                )
            }
            val cleanId = (playlistInfo?.id ?: playlistId).removePrefix("VL")
            val shareUrl = "https://music.youtube.com/playlist?list=$cleanId"
            SheetActionRow(
                icon = VeloceIcons.Share,
                label = stringResource(Res.string.veloce_share),
                onClick = {
                    val intent =
                        Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, playlistInfo?.title ?: "Playlist")
                            putExtra(Intent.EXTRA_TEXT, "${playlistInfo?.title ?: "Playlist"}\n$shareUrl")
                        }
                    context.startActivity(Intent.createChooser(intent, playlistInfo?.title))
                    onDismiss()
                },
            )
            SheetActionRow(
                icon = VeloceIcons.Link,
                label = stringResource(Res.string.veloce_copy_link),
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("url", shareUrl))
                    Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
            )
            if (playlistInfo?.isEditable != false && playlistId != "liked") {
                SheetActionRow(
                    icon = VeloceIcons.Delete,
                    label = stringResource(Res.string.veloce_delete_playlist),
                    tint = Color(0xFFEF4444),
                    onClick = { showDeleteConfirm = true },
                )
            }
        }
    }

    if (showEditDialog) {
        VeloceEditPlaylistDialog(
            initialName = playlistInfo?.title.orEmpty(),
            initialDescription = playlistInfo?.description.orEmpty(),
            onDismiss = { showEditDialog = false },
            onSave = { newName, newDesc ->
                viewModel.updatePlaylist(newName, newDesc) { res ->
                    if (res.isSuccess) {
                        Toast.makeText(context, updatedMsg, Toast.LENGTH_SHORT).show()
                    }
                }
                showEditDialog = false
                onDismiss()
            },
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Color(0xFF151922),
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = { Text(stringResource(Res.string.veloce_delete_playlist), fontWeight = FontWeight.Bold) },
            text = { Text(stringResource(Res.string.veloce_delete_playlist_confirm)) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    onClick = {
                        viewModel.deletePlaylist { res ->
                            if (res.isSuccess) {
                                showDeleteConfirm = false
                                onDismiss()
                                onDeleted()
                            }
                        }
                    },
                ) {
                    Text(stringResource(Res.string.veloce_delete_playlist), color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(Res.string.cancel), color = Color.White.copy(alpha = 0.78f))
                }
            },
        )
    }
}

@Composable
private fun VeloceEditPlaylistDialog(
    initialName: String,
    initialDescription: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    val themeState = LocalVeloceThemeState.current
    var name by remember(initialName) { mutableStateOf(initialName) }
    var description by remember(initialDescription) { mutableStateOf(initialDescription) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF151922),
        titleContentColor = Color.White,
        textContentColor = Color.White,
        title = { Text(stringResource(Res.string.veloce_edit_playlist), fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text(stringResource(Res.string.veloce_playlist_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    placeholder = { Text(stringResource(Res.string.veloce_playlist_description_hint)) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                enabled = name.trim().isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                onClick = { onSave(name.trim(), description.trim()) },
            ) {
                Text(stringResource(Res.string.veloce_save), color = themeState.onAccentColor, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(Res.string.cancel), color = Color.White.copy(alpha = 0.78f))
            }
        },
    )
}

@Composable
fun VeloceMultiSelectBar(
    selectedCount: Int,
    onSelectAll: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onCreatePlaylist: () -> Unit,
    onPlayNext: () -> Unit,
    onRemoveFromPlaylist: (() -> Unit)? = null,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val themeState = LocalVeloceThemeState.current
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .veloceSurface(shape = RoundedCornerShape(16.dp), elevated = true, state = themeState)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
            Icon(VeloceIcons.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Text(
            text = stringResource(Res.string.veloce_selected_count, selectedCount),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onSelectAll, modifier = Modifier.size(36.dp)) {
            Icon(VeloceIcons.SelectAll, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onPlayNext, modifier = Modifier.size(36.dp)) {
            Icon(VeloceIcons.QueueNext, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onAddToPlaylist, modifier = Modifier.size(36.dp)) {
            Icon(VeloceIcons.PlaylistAdd, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(20.dp))
        }
        IconButton(onClick = onCreatePlaylist, modifier = Modifier.size(36.dp)) {
            Icon(VeloceIcons.Add, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(20.dp))
        }
        if (onRemoveFromPlaylist != null) {
            IconButton(onClick = onRemoveFromPlaylist, modifier = Modifier.size(36.dp)) {
                Icon(VeloceIcons.Delete, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp))
            }
        }
    }
}

private enum class VeloceLyricCardStyle {
    CLASSIC,
    CINEMATIC_BLUR,
    EDITORIAL,
    POLAROID,
    VINYL_DISC,
    NEON_GLASS,
    RETRO_CASSETTE,
    MINIMAL_CENTER,
}

private enum class VeloceLyricCardTheme {
    VIBRANT,
    NIGHT,
    LIGHT,
    AMOLED,
    ALBUM_CONTRAST,
    SUNSET_WARM,
    VINTAGE_PAPER,
}

private data class LyricCardPalette(
    val startBg: Color,
    val endBg: Color,
    val textColor: Color,
    val subTextColor: Color,
    val badgeColor: Color,
)

private fun resolveLyricCardPalette(
    accentColor: Color,
    theme: VeloceLyricCardTheme,
): LyricCardPalette =
    when (theme) {
        VeloceLyricCardTheme.VIBRANT ->
            LyricCardPalette(
                startBg = lerp(accentColor, Color(0xFF151922), 0.16f),
                endBg = lerp(accentColor, Color(0xFF0A0D12), 0.82f),
                textColor = Color.White,
                subTextColor = Color.White.copy(alpha = 0.78f),
                badgeColor = Color.White.copy(alpha = 0.7f),
            )
        VeloceLyricCardTheme.NIGHT ->
            LyricCardPalette(
                startBg = lerp(accentColor, Color(0xFF0F172A), 0.74f),
                endBg = Color(0xFF090C12),
                textColor = Color.White,
                subTextColor = Color.White.copy(alpha = 0.74f),
                badgeColor = accentColor,
            )
        VeloceLyricCardTheme.LIGHT ->
            LyricCardPalette(
                startBg = lerp(accentColor, Color(0xFFF8FAFC), 0.72f),
                endBg = lerp(accentColor, Color(0xFFE2E8F0), 0.86f),
                textColor = Color(0xFF0F172A),
                subTextColor = Color(0xFF334155),
                badgeColor = lerp(accentColor, Color(0xFF0F172A), 0.45f),
            )
        VeloceLyricCardTheme.AMOLED ->
            LyricCardPalette(
                startBg = Color(0xFF040507),
                endBg = Color.Black,
                textColor = Color.White,
                subTextColor = Color.White.copy(alpha = 0.7f),
                badgeColor = accentColor,
            )
        VeloceLyricCardTheme.ALBUM_CONTRAST -> {
            val comp = Color(1f - accentColor.red, 1f - accentColor.green, 1f - accentColor.blue, 1f)
            LyricCardPalette(
                startBg = lerp(accentColor, Color(0xFF10131C), 0.25f),
                endBg = lerp(comp, Color(0xFF0A0D14), 0.55f),
                textColor = Color.White,
                subTextColor = Color.White.copy(alpha = 0.8f),
                badgeColor = lerp(comp, Color.White, 0.35f),
            )
        }
        VeloceLyricCardTheme.SUNSET_WARM ->
            LyricCardPalette(
                startBg = lerp(accentColor, Color(0xFFF97316), 0.45f),
                endBg = Color(0xFF4C0519),
                textColor = Color.White,
                subTextColor = Color(0xFFFED7AA),
                badgeColor = Color(0xFFFDBA74),
            )
        VeloceLyricCardTheme.VINTAGE_PAPER ->
            LyricCardPalette(
                startBg = Color(0xFFF7F1E5),
                endBg = Color(0xFFE9DFCE),
                textColor = Color(0xFF1C1917),
                subTextColor = Color(0xFF57534E),
                badgeColor = lerp(accentColor, Color(0xFF78350F), 0.55f),
            )
    }

@Composable
fun VeloceLyricShareSheet(
    song: SongItem,
    selectedLines: List<String>,
    accentColor: Color,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var busy by remember { mutableStateOf(false) }
    var cardStyle by remember { mutableStateOf(VeloceLyricCardStyle.CLASSIC) }
    var cardTheme by remember { mutableStateOf(VeloceLyricCardTheme.VIBRANT) }
    val palette = remember(accentColor, cardTheme) { resolveLyricCardPalette(accentColor, cardTheme) }
    val savedMsg = stringResource(Res.string.veloce_saved_to_gallery)
    val shareFailedMsg = stringResource(Res.string.veloce_share_failed)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF12151C),
        contentColor = Color.White,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Live Lyric Card Preview
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(Brush.linearGradient(listOf(palette.startBg, palette.endBg)))
                        .then(
                            if (cardTheme == VeloceLyricCardTheme.AMOLED) {
                                Modifier.border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                            } else {
                                Modifier
                            },
                        ),
            ) {
                if (cardStyle == VeloceLyricCardStyle.CINEMATIC_BLUR) {
                    AsyncImage(
                        model = song.displayThumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize().blur(22.dp),
                    )
                    Box(
                        modifier =
                            Modifier
                                .matchParentSize()
                                .background(palette.endBg.copy(alpha = if (cardTheme == VeloceLyricCardTheme.LIGHT) 0.72f else 0.58f)),
                    )
                }

                when (cardStyle) {
                    VeloceLyricCardStyle.POLAROID -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AsyncImage(
                                model = song.displayThumbnailUrl,
                                contentDescription = song.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(156.dp).clip(RoundedCornerShape(14.dp)),
                            )
                            Text(
                                text = selectedLines.joinToString("\n"),
                                fontSize = 18.sp,
                                lineHeight = 25.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textColor,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = song.artists.joinToString(", ") { it.name },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.subTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = "Veloce",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.badgeColor,
                                )
                            }
                        }
                    }

                    VeloceLyricCardStyle.EDITORIAL -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Text(
                                text = "“",
                                fontSize = 44.sp,
                                lineHeight = 36.sp,
                                fontWeight = FontWeight.Black,
                                color = palette.badgeColor,
                            )
                            Text(
                                text = selectedLines.joinToString("\n"),
                                fontSize = 20.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textColor,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AsyncImage(
                                    model = song.displayThumbnailUrl,
                                    contentDescription = song.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = song.artists.joinToString(", ") { it.name },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.subTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Text(
                                    text = "Veloce",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.badgeColor,
                                )
                            }
                        }
                    }

                    VeloceLyricCardStyle.VINYL_DISC -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(104.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF090B0E))
                                        .border(3.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                AsyncImage(
                                    model = song.displayThumbnailUrl,
                                    contentDescription = song.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(54.dp).clip(CircleShape),
                                )
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF090B0E)))
                            }
                            Text(
                                text = selectedLines.joinToString("\n"),
                                fontSize = 19.sp,
                                lineHeight = 27.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textColor,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = "${song.title} • ${song.artists.joinToString(", ") { it.name }}",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.subTextColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    VeloceLyricCardStyle.NEON_GLASS -> {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.Black.copy(alpha = 0.35f))
                                    .border(1.5.dp, accentColor, RoundedCornerShape(18.dp))
                                    .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text(
                                text = selectedLines.joinToString("\n"),
                                fontSize = 20.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textColor,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = song.displayThumbnailUrl,
                                    contentDescription = song.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(38.dp).clip(RoundedCornerShape(8.dp)),
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(song.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(song.artists.joinToString(", ") { it.name }, style = MaterialTheme.typography.labelSmall, color = palette.subTextColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text("Veloce", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = accentColor)
                            }
                        }
                    }

                    VeloceLyricCardStyle.RETRO_CASSETTE -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(Brush.horizontalGradient(listOf(accentColor, palette.badgeColor, Color.White.copy(alpha = 0.7f)))),
                            )
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("SIDE A • 90 MIN", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.badgeColor)
                                Text("VELOCE HI-FI", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.subTextColor)
                            }
                            Text(
                                text = selectedLines.joinToString("\n"),
                                fontSize = 19.sp,
                                lineHeight = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textColor,
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(model = song.displayThumbnailUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(36.dp).clip(RoundedCornerShape(6.dp)))
                                Spacer(Modifier.width(10.dp))
                                Text("${song.title} — ${song.artists.joinToString(", ") { it.name }}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = palette.subTextColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    VeloceLyricCardStyle.MINIMAL_CENTER -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = selectedLines.joinToString("\n"),
                                fontSize = 21.sp,
                                lineHeight = 30.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textColor,
                                textAlign = TextAlign.Center,
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(song.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.textColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(song.artists.joinToString(", ") { it.name }, style = MaterialTheme.typography.labelSmall, color = palette.subTextColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }

                    else -> {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = song.displayThumbnailUrl,
                                    contentDescription = song.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = song.artists.joinToString(", ") { it.name },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.subTextColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            Text(
                                text = selectedLines.joinToString("\n"),
                                fontSize = 20.sp,
                                lineHeight = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textColor,
                            )
                            Text(
                                text = "Veloce",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.badgeColor,
                            )
                        }
                    }
                }
            }

            // Style chips
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VeloceLyricCardStyle.entries.forEach { st ->
                    val label =
                        when (st) {
                            VeloceLyricCardStyle.CLASSIC -> stringResource(Res.string.veloce_card_style_classic)
                            VeloceLyricCardStyle.CINEMATIC_BLUR -> stringResource(Res.string.veloce_card_style_blur)
                            VeloceLyricCardStyle.EDITORIAL -> stringResource(Res.string.veloce_card_style_editorial)
                            VeloceLyricCardStyle.POLAROID -> stringResource(Res.string.veloce_card_style_polaroid)
                            VeloceLyricCardStyle.VINYL_DISC -> stringResource(Res.string.veloce_card_style_vinyl)
                            VeloceLyricCardStyle.NEON_GLASS -> stringResource(Res.string.veloce_card_style_neon_glass)
                            VeloceLyricCardStyle.RETRO_CASSETTE -> stringResource(Res.string.veloce_card_style_cassette)
                            VeloceLyricCardStyle.MINIMAL_CENTER -> stringResource(Res.string.veloce_card_style_minimal_center)
                        }
                    FilterChip(
                        selected = cardStyle == st,
                        onClick = { cardStyle = st },
                        label = { Text(label) },
                    )
                }
            }

            // Album Color Theme chips
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                VeloceLyricCardTheme.entries.forEach { tm ->
                    val label =
                        when (tm) {
                            VeloceLyricCardTheme.VIBRANT -> stringResource(Res.string.veloce_card_theme_vibrant)
                            VeloceLyricCardTheme.NIGHT -> stringResource(Res.string.veloce_card_theme_night)
                            VeloceLyricCardTheme.LIGHT -> stringResource(Res.string.veloce_card_theme_light)
                            VeloceLyricCardTheme.AMOLED -> stringResource(Res.string.veloce_card_theme_amoled)
                            VeloceLyricCardTheme.ALBUM_CONTRAST -> stringResource(Res.string.veloce_card_theme_contrast)
                            VeloceLyricCardTheme.SUNSET_WARM -> stringResource(Res.string.veloce_card_theme_sunset)
                            VeloceLyricCardTheme.VINTAGE_PAPER -> stringResource(Res.string.veloce_card_theme_paper)
                        }
                    FilterChip(
                        selected = cardTheme == tm,
                        onClick = { cardTheme = tm },
                        label = { Text(label) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    enabled = !busy,
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.7f)),
                    modifier = Modifier.weight(1f).height(48.dp),
                    onClick = {
                        busy = true
                        scope.launch {
                            val ok =
                                withContext(Dispatchers.IO) {
                                    val bmp = renderLyricCardBitmap(context, song, selectedLines, accentColor, cardStyle, cardTheme)
                                    bmp != null && saveBitmapToGallery(context, bmp, song.title)
                                }
                            busy = false
                            Toast.makeText(context, if (ok) savedMsg else shareFailedMsg, Toast.LENGTH_SHORT).show()
                        }
                    },
                ) {
                    Icon(VeloceIcons.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(Res.string.veloce_save_to_gallery), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

                Button(
                    enabled = !busy,
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    modifier = Modifier.weight(1f).height(48.dp),
                    onClick = {
                        busy = true
                        scope.launch {
                            val uri =
                                withContext(Dispatchers.IO) {
                                    val bmp = renderLyricCardBitmap(context, song, selectedLines, accentColor, cardStyle, cardTheme)
                                    bmp?.let { writeShareableLyricBitmap(context, it) }
                                }
                            busy = false
                            if (uri != null) {
                                val shareIntent =
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "image/png"
                                        putExtra(Intent.EXTRA_STREAM, uri)
                                        clipData = ClipData.newRawUri("lyric_card", uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                val chooser =
                                    Intent.createChooser(shareIntent, song.title).apply {
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                context.startActivity(chooser)
                                onDismiss()
                            } else {
                                Toast.makeText(context, shareFailedMsg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                ) {
                    val onAcc = if (accentColor.luminance() > 0.48f) Color(0xFF090C10) else Color.White
                    Icon(VeloceIcons.Share, contentDescription = null, tint = onAcc, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(Res.string.veloce_share), color = onAcc, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private suspend fun renderLyricCardBitmap(
    context: Context,
    song: SongItem,
    lines: List<String>,
    accentColor: Color,
    style: VeloceLyricCardStyle,
    theme: VeloceLyricCardTheme,
): Bitmap? =
    runCatching {
        val palette = resolveLyricCardPalette(accentColor, theme)
        val width = 1080
        val padding = 72f
        val textPaint =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.textColor.toArgb()
                textSize = 52f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        val lyricBody = lines.joinToString("\n")
        val textWidth = (width - padding * 2).toInt()
        val staticLayout =
            StaticLayout.Builder
                .obtain(lyricBody, 0, lyricBody.length, textPaint, textWidth)
                .setLineSpacing(14f, 1f)
                .build()

        val topExtra = if (style == VeloceLyricCardStyle.POLAROID) 540 else 280
        val height = (topExtra + staticLayout.height + 170).coerceIn(660, 1900)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val bgPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader =
                    LinearGradient(
                        0f,
                        0f,
                        width.toFloat(),
                        height.toFloat(),
                        palette.startBg.toArgb(),
                        palette.endBg.toArgb(),
                        Shader.TileMode.CLAMP,
                    )
            }
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 48f, 48f, bgPaint)

        val coverBmp =
            song.displayThumbnailUrl?.let { url ->
                val req = ImageRequest.Builder(context).data(url).allowHardware(false).size(512, 512).build()
                (context.imageLoader.execute(req) as? SuccessResult)?.image?.toBitmap()
            }

        if (style == VeloceLyricCardStyle.CINEMATIC_BLUR && coverBmp != null) {
            val tiny = Bitmap.createScaledBitmap(coverBmp, 24, 24, true)
            val blurred = Bitmap.createScaledBitmap(tiny, width, height, true)
            canvas.drawBitmap(blurred, 0f, 0f, Paint(Paint.FILTER_BITMAP_FLAG))
            val overlayAlpha = if (theme == VeloceLyricCardTheme.LIGHT) 190 else 150
            canvas.drawColor(android.graphics.Color.argb(overlayAlpha, (palette.endBg.red * 255).toInt(), (palette.endBg.green * 255).toInt(), (palette.endBg.blue * 255).toInt()))
        }

        val titlePaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.textColor.toArgb()
                textSize = 38f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
        val subPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.subTextColor.toArgb()
                textSize = 30f
            }
        val brandPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.badgeColor.toArgb()
                textSize = 32f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }

        when (style) {
            VeloceLyricCardStyle.POLAROID -> {
                if (coverBmp != null) {
                    canvas.drawBitmap(coverBmp, null, RectF(padding, padding, width - padding, padding + 440f), Paint(Paint.ANTI_ALIAS_FLAG))
                }
                canvas.save()
                canvas.translate(padding, padding + 480f)
                staticLayout.draw(canvas)
                canvas.restore()
                val footerY = height - padding - 40f
                canvas.drawText(song.title.take(30), padding, footerY, titlePaint)
                canvas.drawText(song.artists.joinToString(", ") { it.name }.take(36), padding, footerY + 42f, subPaint)
                canvas.drawText("Veloce", width - padding - 120f, footerY + 24f, brandPaint)
            }

            VeloceLyricCardStyle.EDITORIAL -> {
                val quotePaint =
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = palette.badgeColor.toArgb()
                        textSize = 110f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                canvas.drawText("“", padding, padding + 76f, quotePaint)
                canvas.save()
                canvas.translate(padding, padding + 120f)
                staticLayout.draw(canvas)
                canvas.restore()
                val footTop = height - padding - 92f
                if (coverBmp != null) {
                    canvas.drawBitmap(coverBmp, null, RectF(padding, footTop, padding + 92f, footTop + 92f), Paint(Paint.ANTI_ALIAS_FLAG))
                }
                val sx = padding + 116f
                canvas.drawText(song.title.take(28), sx, footTop + 38f, titlePaint)
                canvas.drawText(song.artists.joinToString(", ") { it.name }.take(34), sx, footTop + 78f, subPaint)
                canvas.drawText("Veloce", width - padding - 120f, footTop + 56f, brandPaint)
            }

            VeloceLyricCardStyle.VINYL_DISC -> {
                val discPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0A0D12.toInt() }
                val groovePaint =
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = 0x28FFFFFF
                        setStyle(Paint.Style.STROKE)
                        strokeWidth = 3f
                    }
                val cx = width / 2f
                val cy = padding + 165f
                canvas.drawCircle(cx, cy, 150f, discPaint)
                canvas.drawCircle(cx, cy, 118f, groovePaint)
                if (coverBmp != null) {
                    canvas.drawBitmap(coverBmp, null, RectF(cx - 64f, cy - 64f, cx + 64f, cy + 64f), Paint(Paint.ANTI_ALIAS_FLAG))
                }
                canvas.drawCircle(cx, cy, 14f, discPaint)
                canvas.save()
                canvas.translate(padding, padding + 350f)
                staticLayout.draw(canvas)
                canvas.restore()
                canvas.drawText("${song.title.take(28)} • ${song.artists.joinToString(", ") { it.name }.take(24)}", padding, height - padding, subPaint)
            }

            VeloceLyricCardStyle.NEON_GLASS -> {
                val framePaint =
                    Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = accentColor.toArgb()
                        setStyle(Paint.Style.STROKE)
                        strokeWidth = 6f
                    }
                canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 36f, 36f, framePaint)
                if (coverBmp != null) {
                    canvas.drawBitmap(coverBmp, null, RectF(padding, padding, padding + 116f, padding + 116f), Paint(Paint.ANTI_ALIAS_FLAG))
                }
                val sx = padding + 144f
                canvas.drawText(song.title.take(30), sx, padding + 50f, titlePaint)
                canvas.drawText(song.artists.joinToString(", ") { it.name }.take(34), sx, padding + 94f, subPaint)
                canvas.save()
                canvas.translate(padding, padding + 170f)
                staticLayout.draw(canvas)
                canvas.restore()
                canvas.drawText("Veloce", padding, height - padding, brandPaint)
            }

            VeloceLyricCardStyle.RETRO_CASSETTE -> {
                val stripePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentColor.toArgb() }
                canvas.drawRoundRect(RectF(padding, padding, width - padding, padding + 14f), 7f, 7f, stripePaint)
                canvas.drawText("SIDE A • VELOCE HI-FI", padding, padding + 58f, brandPaint)
                canvas.save()
                canvas.translate(padding, padding + 112f)
                staticLayout.draw(canvas)
                canvas.restore()
                val footTop = height - padding - 96f
                if (coverBmp != null) {
                    canvas.drawBitmap(coverBmp, null, RectF(padding, footTop, padding + 88f, footTop + 88f), Paint(Paint.ANTI_ALIAS_FLAG))
                }
                canvas.drawText(song.title.take(30), padding + 112f, footTop + 36f, titlePaint)
                canvas.drawText(song.artists.joinToString(", ") { it.name }.take(34), padding + 112f, footTop + 76f, subPaint)
            }

            VeloceLyricCardStyle.MINIMAL_CENTER -> {
                canvas.save()
                canvas.translate(padding, padding + 120f)
                staticLayout.draw(canvas)
                canvas.restore()
                canvas.drawText(song.title.take(34), padding, height - padding - 44f, titlePaint)
                canvas.drawText(song.artists.joinToString(", ") { it.name }.take(40), padding, height - padding, subPaint)
            }

            else -> {
                if (coverBmp != null) {
                    canvas.drawBitmap(coverBmp, null, RectF(padding, padding, padding + 128f, padding + 128f), Paint(Paint.ANTI_ALIAS_FLAG))
                }
                val textStartX = padding + 156f
                canvas.drawText(song.title.take(32), textStartX, padding + 54f, titlePaint)
                canvas.drawText(song.artists.joinToString(", ") { it.name }.take(38), textStartX, padding + 102f, subPaint)
                canvas.save()
                canvas.translate(padding, padding + 190f)
                staticLayout.draw(canvas)
                canvas.restore()
                canvas.drawText("Veloce", padding, height - padding, brandPaint)
            }
        }
        bitmap
    }.getOrNull()

private fun writeShareableLyricBitmap(
    context: Context,
    bitmap: Bitmap,
): Uri? =
    runCatching {
        val dir = File(context.cacheDir, "images").apply { mkdirs() }
        dir.listFiles()?.filter { it.name.startsWith("veloce_lyric_") }?.forEach { it.delete() }
        val file = File(dir, "veloce_lyric_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 96, out) }
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }.getOrNull()

private fun saveBitmapToGallery(
    context: Context,
    bitmap: Bitmap,
    songTitle: String,
): Boolean =
    runCatching {
        val safeName = songTitle.replace(Regex("[^A-Za-z0-9_-]"), "_").take(24).ifBlank { "lyric" }
        val filename = "Veloce_${safeName}_${System.currentTimeMillis()}.png"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values =
                ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Veloce")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return@runCatching false
            resolver.openOutputStream(uri)?.use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 98, out) }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Veloce").apply { mkdirs() }
            val file = File(dir, filename)
            FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 98, out) }
            true
        }
    }.getOrDefault(false)

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    trailingBadge: String? = null,
    accentColor: Color = Color.White,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = tint,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        if (trailingBadge != null) {
            Box(
                modifier =
                    Modifier
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.22f))
                        .padding(horizontal = 10.dp, vertical = 3.dp),
            ) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                )
            }
        }
    }
}

@Composable
fun VeloceAddToPlaylistSheet(
    songs: List<SongItem>,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val database: MusicDatabase = koinInject()
    val themeState = LocalVeloceThemeState.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val playlists by database.dao().playlistsByCreateDateAsc().collectAsState(initial = emptyList())
    val selectedIds = remember { mutableStateOf<Set<String>>(emptySet()) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }

    val sheetBg = if (themeState.isDark) lerp(themeState.cardColor, Color(0xFF0E121A), 0.45f) else Color(0xFFF6F7FB)
    val contentColor = if (themeState.isDark) Color.White else Color(0xFF0F172A)
    val subColor = if (themeState.isDark) Color.White.copy(alpha = 0.65f) else Color(0xFF475569)
    val addedMsg = stringResource(Res.string.veloce_added_to_playlists)

    ModalBottomSheet(
        onDismissRequest = { if (!adding) onDismiss() },
        sheetState = sheetState,
        containerColor = sheetBg,
        contentColor = contentColor,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(Res.string.veloce_add_to_playlist_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                modifier = Modifier.padding(horizontal = 4.dp),
            )

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(themeState.accentColor.copy(alpha = 0.16f))
                        .border(1.dp, themeState.accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .clickable { showCreateDialog = true }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(VeloceIcons.PlaylistAdd, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(22.dp))
                Text(
                    text = stringResource(Res.string.veloce_create_playlist),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = themeState.accentColor,
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(playlists.filter { it.id != "liked" }, key = { it.id }) { pl ->
                    val checked = pl.id in selectedIds.value
                    Row(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (checked) {
                                        themeState.accentColor.copy(alpha = 0.14f)
                                    } else if (themeState.isDark) {
                                        Color.White.copy(alpha = 0.05f)
                                    } else {
                                        Color.Black.copy(alpha = 0.04f)
                                    },
                                ).clickable {
                                    selectedIds.value =
                                        if (checked) selectedIds.value - pl.id else selectedIds.value + pl.id
                                }.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AsyncImage(
                            model = pl.thumbnailUrl,
                            contentDescription = pl.playlist.name,
                            contentScale = ContentScale.Crop,
                            modifier =
                                Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.08f)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pl.playlist.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = stringResource(Res.string.veloce_song_count_short, pl.songCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = subColor,
                            )
                        }
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                selectedIds.value =
                                    if (isChecked) selectedIds.value + pl.id else selectedIds.value - pl.id
                            },
                            colors =
                                CheckboxDefaults.colors(
                                    checkedColor = themeState.accentColor,
                                    checkmarkColor = themeState.onAccentColor,
                                    uncheckedColor = subColor,
                                ),
                        )
                    }
                }
            }

            Button(
                enabled = selectedIds.value.isNotEmpty() && !adding,
                colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                modifier = Modifier.fillMaxWidth().height(48.dp),
                onClick = {
                    val chosen = playlists.filter { it.id in selectedIds.value }
                    adding = true
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            chosen.forEach { pl ->
                                val existingCount = database.dao().playlistSongs(pl.id).first().size
                                songs.forEachIndexed { offset, song ->
                                    pl.playlist.browseId?.let { remoteId ->
                                        GlobalYouTubeRepository.instance.addToPlaylist(remoteId, song.id)
                                    }
                                    database.dao().insert(
                                        PlaylistSongMap(
                                            songId = song.id,
                                            playlistId = pl.id,
                                            position = existingCount + offset,
                                        ),
                                    )
                                }
                            }
                        }
                        adding = false
                        Toast.makeText(context, addedMsg, Toast.LENGTH_SHORT).show()
                        onDismiss()
                    }
                },
            ) {
                Text(
                    text = stringResource(Res.string.veloce_add_done),
                    color = themeState.onAccentColor,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }

    if (showCreateDialog) {
        VeloceCreatePlaylistDialog(
            initialSongs = songs,
            onDismiss = { showCreateDialog = false },
            onCreated = { onDismiss() },
        )
    }
}

@Composable
fun VeloceSpeedPitchSheet(
    onDismiss: () -> Unit,
) {
    val playerConnection = LocalPlayerConnection.current
    val themeState = LocalVeloceThemeState.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentSpeed by playerConnection?.playbackSpeedFlow?.collectAsState() ?: remember { mutableStateOf(1f) }
    val currentPitch by playerConnection?.playbackPitchFlow?.collectAsState() ?: remember { mutableStateOf(1f) }
    val currentSemitones =
        remember(currentPitch) {
            (12.0 * ln(currentPitch.coerceIn(0.5f, 2f).toDouble()) / ln(2.0)).roundToInt().coerceIn(-6, 6)
        }

    fun applyTempo(
        speed: Float,
        semitones: Int,
    ) {
        val clampedSpeed = ((speed * 20f).roundToInt() / 20f).coerceIn(0.5f, 2.0f)
        val pitchFactor = 2.0.pow(semitones.coerceIn(-6, 6) / 12.0).toFloat().coerceIn(0.5f, 2.0f)
        playerConnection?.setPlaybackSpeed(clampedSpeed)
        playerConnection?.setPlaybackPitch(pitchFactor)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF12151C),
        contentColor = Color.White,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(VeloceIcons.Speed, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(22.dp))
                    Text(
                        text = stringResource(Res.string.veloce_speed_pitch_title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
                TextButton(onClick = { applyTempo(1.0f, 0) }) {
                    Text(stringResource(Res.string.veloce_reset), color = themeState.accentColor, fontWeight = FontWeight.SemiBold)
                }
            }

            // Quick Presets Row
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    Triple(stringResource(Res.string.veloce_preset_slowed), 0.85f, -2),
                    Triple(stringResource(Res.string.veloce_preset_normal), 1.00f, 0),
                    Triple(stringResource(Res.string.veloce_preset_sped_up), 1.15f, 1),
                    Triple(stringResource(Res.string.veloce_preset_nightcore), 1.25f, 3),
                ).forEach { (label, pSpeed, pSemi) ->
                    val isMatch = kotlin.math.abs(currentSpeed - pSpeed) < 0.03f && currentSemitones == pSemi
                    FilterChip(
                        selected = isMatch,
                        onClick = { applyTempo(pSpeed, pSemi) },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                    )
                }
            }

            // Playback Speed Slider
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(Res.string.veloce_speed_label), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    Text(
                        text = String.format(Locale.US, "%.2fx", currentSpeed),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = themeState.accentColor,
                    )
                }
                Slider(
                    value = currentSpeed.coerceIn(0.5f, 2.0f),
                    onValueChange = { playerConnection?.setPlaybackSpeed(((it * 20f).roundToInt() / 20f).coerceIn(0.5f, 2.0f)) },
                    valueRange = 0.5f..2.0f,
                    colors =
                        SliderDefaults.colors(
                            thumbColor = themeState.accentColor,
                            activeTrackColor = themeState.accentColor,
                            inactiveTrackColor = Color.White.copy(alpha = 0.16f),
                        ),
                )
            }

            // Pitch Semitones Slider
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(Res.string.veloce_pitch_label), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    val semiText = if (currentSemitones > 0) "+$currentSemitones st" else "$currentSemitones st"
                    Text(
                        text = semiText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = themeState.accentColor,
                    )
                }
                Slider(
                    value = currentSemitones.toFloat(),
                    onValueChange = { v ->
                        val st = v.roundToInt().coerceIn(-6, 6)
                        val factor = 2.0.pow(st / 12.0).toFloat().coerceIn(0.5f, 2.0f)
                        playerConnection?.setPlaybackPitch(factor)
                    },
                    valueRange = -6f..6f,
                    steps = 11,
                    colors =
                        SliderDefaults.colors(
                            thumbColor = themeState.accentColor,
                            activeTrackColor = themeState.accentColor,
                            inactiveTrackColor = Color.White.copy(alpha = 0.16f),
                        ),
                )
            }
        }
    }
}

@Composable
fun VeloceLibraryItemActionSheet(
    item: YTItem,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    onPlay: (() -> Unit)? = null,
    onShuffle: (() -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val themeState = LocalVeloceThemeState.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val copiedMsg = stringResource(Res.string.veloce_link_copied)
    val pinnedMsg = stringResource(Res.string.veloce_playlist_pinned)
    val unpinnedMsg = stringResource(Res.string.veloce_playlist_unpinned)
    val shareUrl =
        when (item) {
            is PlaylistItem -> "https://music.youtube.com/playlist?list=${item.id.removePrefix("VL")}"
            is AlbumItem -> "https://music.youtube.com/browse/${item.id}"
            is ArtistItem -> "https://music.youtube.com/channel/${item.id}"
            else -> "https://music.youtube.com/watch?v=${item.id}"
        }
    val subtitle =
        when (item) {
            is PlaylistItem -> item.author?.takeIf { it.isNotBlank() }.orEmpty()
            is AlbumItem -> item.artists.joinToString(", ") { it.name }
            is ArtistItem -> item.subscribers.orEmpty()
            else -> ""
        }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF12151C),
        contentColor = Color.White,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = item.displayThumbnailUrl,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier =
                        Modifier
                            .size(50.dp)
                            .clip(if (item is ArtistItem) CircleShape else RoundedCornerShape(8.dp))
                            .background(Color.White.copy(alpha = 0.08f)),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = themeState.secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))

            if (onPlay != null) {
                SheetActionRow(
                    icon = VeloceIcons.Play,
                    label = stringResource(Res.string.veloce_play_all),
                    tint = themeState.accentColor,
                    onClick = {
                        onPlay()
                        onDismiss()
                    },
                )
            }
            if (onShuffle != null) {
                SheetActionRow(
                    icon = VeloceIcons.Shuffle,
                    label = stringResource(Res.string.veloce_shuffle_all),
                    onClick = {
                        onShuffle()
                        onDismiss()
                    },
                )
            }
            SheetActionRow(
                icon = VeloceIcons.Pin,
                label = stringResource(if (isPinned) Res.string.veloce_unpin_playlist else Res.string.veloce_pin_playlist),
                tint = if (isPinned) themeState.accentColor else Color.White,
                onClick = {
                    onTogglePin()
                    Toast.makeText(context, if (isPinned) unpinnedMsg else pinnedMsg, Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
            )
            SheetActionRow(
                icon = VeloceIcons.Share,
                label = stringResource(Res.string.veloce_share),
                onClick = {
                    val intent =
                        Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, item.title)
                            putExtra(Intent.EXTRA_TEXT, "${item.title}\n$shareUrl")
                        }
                    context.startActivity(Intent.createChooser(intent, item.title))
                    onDismiss()
                },
            )
            SheetActionRow(
                icon = VeloceIcons.Link,
                label = stringResource(Res.string.veloce_copy_link),
                onClick = {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("url", shareUrl))
                    Toast.makeText(context, copiedMsg, Toast.LENGTH_SHORT).show()
                    onDismiss()
                },
            )
        }
    }
}
