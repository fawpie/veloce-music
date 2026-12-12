package com.metrolist.android.veloce

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.android.LocalMiniPlayerBottomInset
import com.metrolist.android.listentogether.AndroidListenTogetherManager
import com.metrolist.android.playback.LocalPlayerConnection
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.cancel
import com.metrolist.shared.generated.resources.veloce_collab_join_action
import com.metrolist.shared.generated.resources.veloce_jam_approve
import com.metrolist.shared.generated.resources.veloce_jam_auto_approve_joins
import com.metrolist.shared.generated.resources.veloce_jam_auto_approve_songs
import com.metrolist.shared.generated.resources.veloce_jam_auto_approve_songs_desc
import com.metrolist.shared.generated.resources.veloce_jam_connecting
import com.metrolist.shared.generated.resources.veloce_jam_copy_code
import com.metrolist.shared.generated.resources.veloce_jam_create_room
import com.metrolist.shared.generated.resources.veloce_jam_host_badge
import com.metrolist.shared.generated.resources.veloce_jam_join_room
import com.metrolist.shared.generated.resources.veloce_jam_leave
import com.metrolist.shared.generated.resources.veloce_jam_participants
import com.metrolist.shared.generated.resources.veloce_jam_pending_joins
import com.metrolist.shared.generated.resources.veloce_jam_pending_songs
import com.metrolist.shared.generated.resources.veloce_jam_reject
import com.metrolist.shared.generated.resources.veloce_jam_room_code_hint
import com.metrolist.shared.generated.resources.veloce_jam_share_invite
import com.metrolist.shared.generated.resources.veloce_jam_subtitle
import com.metrolist.shared.generated.resources.veloce_jam_sync_now
import com.metrolist.shared.generated.resources.veloce_jam_title
import com.metrolist.shared.generated.resources.veloce_jam_username_hint
import com.metrolist.shared.generated.resources.veloce_jam_waiting_approval
import com.metrolist.shared.generated.resources.veloce_link_copied
import com.metrolist.shared.listentogether.ListenTogetherConnectionState
import com.metrolist.shared.listentogether.ListenTogetherRoomRole
import com.metrolist.shared.ui.theme.LocalVeloceThemeState
import com.metrolist.shared.ui.theme.veloceSurface
import org.jetbrains.compose.resources.stringResource

/**
 * Extracts a clean Listen Together room code from either a raw code or a full invite URL.
 */
internal fun extractVeloceJamRoomCode(rawInput: String): String {
    val trimmed = rawInput.trim()
    if (trimmed.isBlank()) return ""
    if (trimmed.contains("://")) {
        val uri = runCatching { Uri.parse(trimmed) }.getOrNull()
        val qp =
            uri?.getQueryParameter("code")
                ?: uri?.getQueryParameter("room")
                ?: uri?.getQueryParameter("id")
        if (!qp.isNullOrBlank()) return qp.trim().uppercase()
        val seg = uri?.lastPathSegment?.trim()
        if (!seg.isNullOrBlank() && seg.length in 4..16) return seg.uppercase()
    }
    return trimmed.uppercase()
}

@Composable
fun VeloceListenTogetherScreen(
    onBackClick: () -> Unit,
    initialJoinCode: String? = null,
) {
    val context = LocalContext.current
    val themeState = LocalVeloceThemeState.current
    val playerConnection = LocalPlayerConnection.current
    val bottomInset = LocalMiniPlayerBottomInset.current

    val manager =
        remember(playerConnection) {
            playerConnection?.let { AndroidListenTogetherManager.initialize(context, it) }
                ?: AndroidListenTogetherManager.currentManager
        }

    DisposableEffect(Unit) {
        AndroidListenTogetherManager.setScreenVisible(true)
        onDispose { AndroidListenTogetherManager.setScreenVisible(false) }
    }

    val connectionState = manager?.connectionState?.collectAsState()?.value ?: ListenTogetherConnectionState.DISCONNECTED
    val roomState = manager?.roomState?.collectAsState()?.value
    val role = manager?.role?.collectAsState()?.value ?: ListenTogetherRoomRole.NONE
    val isInRoom = manager?.isInRoom?.collectAsState()?.value == true
    val storedUsername = manager?.username?.collectAsState()?.value.orEmpty()
    val roomRequestPending = manager?.roomRequestPending?.collectAsState()?.value == true
    val joinRequestPending = manager?.joinRequestPending?.collectAsState()?.value == true
    val pendingJoins = manager?.pendingJoinRequests?.collectAsState()?.value.orEmpty()
    val pendingSongs = manager?.pendingSuggestions?.collectAsState()?.value.orEmpty()
    val autoApproveJoins = manager?.autoApproveJoinRequests?.collectAsState()?.value == true
    val autoApproveSongs = manager?.autoApproveSongSuggestions?.collectAsState()?.value == true

    var displayName by remember(storedUsername) { mutableStateOf(storedUsername) }
    var joinCodeInput by remember(initialJoinCode) { mutableStateOf(initialJoinCode.orEmpty()) }
    val codeCopiedMsg = stringResource(Res.string.veloce_link_copied)
    val cardShape = RoundedCornerShape(themeState.cornerStyle.cardDp.dp)

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding(),
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBackClick) {
                Icon(VeloceIcons.ChevronLeft, contentDescription = null, tint = Color.White)
            }
            Text(
                text = stringResource(Res.string.veloce_jam_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
            if (isInRoom && roomState != null) {
                Box(
                    modifier =
                        Modifier
                            .padding(end = 10.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF4ADE80).copy(alpha = 0.22f))
                            .border(1.dp, Color(0xFF4ADE80).copy(alpha = 0.55f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                ) {
                    Text(
                        text = "LIVE · ${roomState.users.size}",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4ADE80),
                    )
                }
            }
        }

        Box(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
        ) {
            LazyColumn(
                modifier = Modifier.widthIn(max = 680.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomInset + 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (!isInRoom) {
                    // Hero Banner
                    item(key = "jam_hero") {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .veloceSurface(shape = cardShape, elevated = true, state = themeState)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                themeState.accentColor.copy(alpha = 0.24f),
                                                Color.Transparent,
                                            ),
                                        ),
                                    ).padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(themeState.accentColor.copy(alpha = 0.22f))
                                        .border(1.5.dp, themeState.accentColor.copy(alpha = 0.6f), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = VeloceIcons.Group,
                                    contentDescription = null,
                                    tint = themeState.accentColor,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Text(
                                text = stringResource(Res.string.veloce_jam_title),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = stringResource(Res.string.veloce_jam_subtitle),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.74f),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    // Connecting / Waiting state
                    if (roomRequestPending || joinRequestPending || connectionState == ListenTogetherConnectionState.CONNECTING) {
                        item(key = "jam_pending") {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .veloceSurface(shape = cardShape, elevated = false, state = themeState)
                                        .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                CircularProgressIndicator(color = themeState.accentColor, strokeWidth = 2.6.dp)
                                Text(
                                    text =
                                        stringResource(
                                            if (joinRequestPending) {
                                                Res.string.veloce_jam_waiting_approval
                                            } else {
                                                Res.string.veloce_jam_connecting
                                            },
                                        ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                )
                                OutlinedButton(
                                    onClick = {
                                        manager?.cancelJoinRequest()
                                        manager?.leaveRoom()
                                    },
                                ) {
                                    Text(stringResource(Res.string.cancel), color = Color.White)
                                }
                            }
                        }
                    } else {
                        // Display Name + Start Jam
                        item(key = "jam_start") {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .veloceSurface(shape = cardShape, elevated = false, state = themeState)
                                        .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                OutlinedTextField(
                                    value = displayName,
                                    onValueChange = {
                                        displayName = it
                                        manager?.setUsername(it)
                                    },
                                    label = { Text(stringResource(Res.string.veloce_jam_username_hint)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    enabled = manager != null && displayName.trim().isNotEmpty(),
                                    colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                                    onClick = {
                                        val cleanName = displayName.trim()
                                        manager?.setEnabled(true)
                                        manager?.setUsername(cleanName)
                                        manager?.createRoom(cleanName)
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    Icon(VeloceIcons.Play, contentDescription = null, tint = themeState.onAccentColor, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = stringResource(Res.string.veloce_jam_create_room),
                                        color = themeState.onAccentColor,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }

                        // Join Existing Jam Room
                        item(key = "jam_join") {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .veloceSurface(shape = cardShape, elevated = false, state = themeState)
                                        .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.veloce_jam_join_room),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                )
                                OutlinedTextField(
                                    value = joinCodeInput,
                                    onValueChange = { joinCodeInput = it },
                                    placeholder = { Text(stringResource(Res.string.veloce_jam_room_code_hint)) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                val extractedCode = extractVeloceJamRoomCode(joinCodeInput)
                                OutlinedButton(
                                    enabled = manager != null && extractedCode.length >= 4 && displayName.trim().isNotEmpty(),
                                    onClick = {
                                        val cleanName = displayName.trim()
                                        manager?.setEnabled(true)
                                        manager?.setUsername(cleanName)
                                        manager?.joinRoom(extractedCode, cleanName)
                                    },
                                    modifier = Modifier.fillMaxWidth().height(46.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.veloce_collab_join_action),
                                        color = themeState.accentColor,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }
                } else if (roomState != null) {
                    // Active Room Code & Share Actions
                    item(key = "jam_room_card") {
                        val inviteUrl = manager?.roomLink() ?: roomState.roomCode
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .veloceSurface(shape = cardShape, elevated = true, state = themeState)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                themeState.accentColor.copy(alpha = 0.22f),
                                                Color.Transparent,
                                            ),
                                        ),
                                    ).padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column {
                                    Text(
                                        text = stringResource(Res.string.veloce_jam_title),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.72f),
                                    )
                                    Text(
                                        text = roomState.roomCode,
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 2.5.sp,
                                        color = Color.White,
                                    )
                                }
                                if (role == ListenTogetherRoomRole.HOST) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .clip(CircleShape)
                                                .background(themeState.accentColor.copy(alpha = 0.24f))
                                                .padding(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.veloce_jam_host_badge),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = themeState.accentColor,
                                        )
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        cm?.setPrimaryClip(ClipData.newPlainText("Veloce", roomState.roomCode))
                                        Toast.makeText(context, codeCopiedMsg, Toast.LENGTH_SHORT).show()
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(VeloceIcons.Link, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(Res.string.veloce_jam_copy_code), color = Color.White, maxLines = 1)
                                }
                                Button(
                                    colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                                    onClick = {
                                        val shareText = "Veloce · ${roomState.roomCode}\n$inviteUrl"
                                        val intent =
                                            Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                            }
                                        context.startActivity(Intent.createChooser(intent, roomState.roomCode))
                                    },
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(VeloceIcons.Share, contentDescription = null, tint = themeState.onAccentColor, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(Res.string.veloce_jam_share_invite),
                                        color = themeState.onAccentColor,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }

                    // Current Synced Track + Resync Button
                    roomState.currentTrack?.let { track ->
                        item(key = "jam_track") {
                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .veloceSurface(shape = cardShape, elevated = false, state = themeState)
                                        .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                AsyncImage(
                                    model = track.thumbnail,
                                    contentDescription = track.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = track.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = track.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                Row(
                                    modifier =
                                        Modifier
                                            .clip(CircleShape)
                                            .background(themeState.accentColor.copy(alpha = 0.2f))
                                            .clickable { manager?.requestSync() }
                                            .padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(VeloceIcons.Refresh, contentDescription = null, tint = themeState.accentColor, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = stringResource(Res.string.veloce_jam_sync_now),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                }
                            }
                        }
                    }

                    // Pending Join Requests (Host)
                    if (role == ListenTogetherRoomRole.HOST && pendingJoins.isNotEmpty()) {
                        item(key = "jam_pending_joins") {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .veloceSurface(shape = cardShape, elevated = false, state = themeState)
                                        .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.veloce_jam_pending_joins),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = themeState.accentColor,
                                )
                                pendingJoins.forEach { req ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = req.username,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            modifier = Modifier.weight(1f),
                                        )
                                        OutlinedButton(onClick = { manager?.rejectJoin(req.userId) }) {
                                            Text(stringResource(Res.string.veloce_jam_reject), color = Color(0xFFEF4444))
                                        }
                                        Button(
                                            colors = ButtonDefaults.buttonColors(containerColor = themeState.accentColor),
                                            onClick = { manager?.approveJoin(req.userId) },
                                        ) {
                                            Text(stringResource(Res.string.veloce_jam_approve), color = themeState.onAccentColor)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Pending Song Suggestions (Host)
                    if (role == ListenTogetherRoomRole.HOST && pendingSongs.isNotEmpty()) {
                        item(key = "jam_pending_songs") {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .veloceSurface(shape = cardShape, elevated = false, state = themeState)
                                        .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.veloce_jam_pending_songs),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = themeState.accentColor,
                                )
                                pendingSongs.forEach { sug ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        AsyncImage(
                                            model = sug.trackInfo.thumbnail,
                                            contentDescription = sug.trackInfo.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(42.dp).clip(RoundedCornerShape(8.dp)),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = sug.trackInfo.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "${sug.trackInfo.artist} · ${sug.fromUsername}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.68f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        IconButton(onClick = { manager?.rejectSuggestion(sug.id) }) {
                                            Icon(VeloceIcons.Close, contentDescription = null, tint = Color(0xFFEF4444))
                                        }
                                        IconButton(onClick = { manager?.approveSuggestion(sug.id) }) {
                                            Icon(VeloceIcons.Check, contentDescription = null, tint = Color(0xFF4ADE80))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Listeners List
                    item(key = "jam_listeners") {
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .veloceSurface(shape = cardShape, elevated = false, state = themeState)
                                    .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.veloce_jam_participants, roomState.users.size),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                            roomState.users.forEach { user ->
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.05f))
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (user.isHost) themeState.accentColor.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.14f),
                                                ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = user.username.take(1).uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            color = if (user.isHost) themeState.accentColor else Color.White,
                                        )
                                    }
                                    Text(
                                        text = user.username,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (user.isHost) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .clip(CircleShape)
                                                    .background(themeState.accentColor.copy(alpha = 0.22f))
                                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.veloce_jam_host_badge),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = themeState.accentColor,
                                            )
                                        }
                                    } else if (role == ListenTogetherRoomRole.HOST) {
                                        IconButton(
                                            onClick = { manager?.kickUser(user.userId) },
                                            modifier = Modifier.size(30.dp),
                                        ) {
                                            Icon(VeloceIcons.Close, contentDescription = null, tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Host Permissions Card (Spotify Jam style: direct queue add + auto-approve joins)
                    if (role == ListenTogetherRoomRole.HOST) {
                        item(key = "jam_host_controls") {
                            Column(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .veloceSurface(shape = cardShape, elevated = false, state = themeState)
                                        .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                        Text(
                                            text = stringResource(Res.string.veloce_jam_auto_approve_songs),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                        )
                                        Text(
                                            text = stringResource(Res.string.veloce_jam_auto_approve_songs_desc),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.68f),
                                        )
                                    }
                                    Switch(
                                        checked = autoApproveSongs,
                                        onCheckedChange = { manager?.setAutoApproveSongSuggestions(it) },
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stringResource(Res.string.veloce_jam_auto_approve_joins),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f).padding(end = 12.dp),
                                    )
                                    Switch(
                                        checked = autoApproveJoins,
                                        onCheckedChange = { manager?.setAutoApproveJoinRequests(it) },
                                    )
                                }
                            }
                        }
                    }

                    // Leave Jam Room
                    item(key = "jam_leave") {
                        OutlinedButton(
                            onClick = { manager?.leaveRoom() },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                        ) {
                            Text(
                                text = stringResource(Res.string.veloce_jam_leave),
                                color = Color(0xFFEF4444),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}
