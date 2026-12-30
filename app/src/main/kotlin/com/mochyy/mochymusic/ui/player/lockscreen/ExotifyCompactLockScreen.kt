package com.mochyy.mochymusic.ui.player.lockscreen

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.extensions.togglePlayPause
import com.mochyy.mochymusic.ui.player.styles.ExotifyArtwork
import com.mochyy.mochymusic.ui.player.styles.ExotifySeekBar
import com.mochyy.mochymusic.ui.player.styles.rememberExotifySeek
import com.mochyy.mochymusic.ui.player.styles.rememberStyleLyrics
import kotlinx.coroutines.delay
import java.util.Date

private val ExotifyCardSurface = Color(0xFF171719)
private val ExotifyCardInk = Color(0xFFF7F2EC)
private val ExotifyCardMuted = Color(0xFFB9B4B1)
private val ExotifyCardAccent = Color(0xFFFF512F)

/**
 * Optional compact Exotify lock-screen card. Hosted by the existing guarded,
 * user-enabled lock-screen activity; it never dismisses the system keyguard.
 * The native media-session notification is still the default and fallback.
 */
@Composable
internal fun ExotifyCompactLockScreen(preview: Boolean = false, modifier: Modifier = Modifier) {
    val connection = LocalPlayerConnection.current ?: return
    val track by connection.uiState.trackInfo.collectAsState()
    val transport by connection.uiState.transportState.collectAsState()
    val progress = connection.uiState.progressState.collectAsState()
    val seek = rememberExotifySeek(track.mediaId, progress)
    val lyrics = rememberStyleLyrics(readings = !preview)
    val lines = if (lyrics.mediaId == track.mediaId) lyrics.lines else emptyList()
    val offset = connection.lyricsOffsetMs.collectAsState()
    // Only a line change invalidates the lyric composable, not every position tick.
    val activeLine by remember(lines, progress, offset) {
        derivedStateOf {
            val pos = progress.value.position + offset.value
            val found = lines.binarySearch { it.time.compareTo(pos) }
            val index = if (found >= 0) found else -found - 2
            lines.getOrNull(index)?.text.orEmpty()
        }
    }
    val context = LocalContext.current
    val formatter = remember(context) { android.text.format.DateFormat.getTimeFormat(context) }
    var clock by remember(formatter) { mutableStateOf(formatter.format(Date())) }
    LaunchedEffect(preview, formatter) {
        if (!preview) while (true) {
            clock = formatter.format(Date())
            delay(30_000L)
        }
    }

    Box(
        modifier.fillMaxSize().background(Color.Black).statusBarsPadding().navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.widthIn(max = 354.dp).fillMaxWidth()
                .clip(RoundedCornerShape(30.dp)).background(ExotifyCardSurface)
                .verticalScroll(rememberScrollState()).padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.exotify_icon), "Exotify", Modifier.size(27.dp).clip(CircleShape))
                Spacer(Modifier.width(8.dp))
                Text("EXOTIFY", color = ExotifyCardInk, fontSize = 15.sp, letterSpacing = 1.5.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Box(Modifier.clip(RoundedCornerShape(16.dp)).background(ExotifyCardAccent).padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text(clock, color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color(0xFF242426)).padding(11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ExotifyArtwork(track.thumbnailUrl, "Exotify", Modifier.size(62.dp).clip(RoundedCornerShape(12.dp)), fallbackSize = 22)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("NOW PLAYING LYRICS", color = ExotifyCardMuted, fontSize = 10.sp, letterSpacing = .9.sp)
                    Spacer(Modifier.height(4.dp))
                    Crossfade(activeLine, animationSpec = tween(180), label = "Lock screen lyric") { line ->
                        Text(
                            line.ifBlank { if (lines.isEmpty()) "Synced lyrics unavailable" else "Waiting for the next line" },
                            color = if (line.isBlank()) ExotifyCardMuted else ExotifyCardAccent,
                            fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 2,
                            minLines = 2, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(track.title.ifBlank { "Nothing playing" }, color = ExotifyCardInk, fontSize = 18.sp,
                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(track.artist.ifBlank { "Choose a track in Exotify" }, color = ExotifyCardMuted, fontSize = 13.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            ExotifySeekBar(seek, preview, ExotifyCardAccent, Color(0xFF49464A), ExotifyCardMuted) {
                if (!preview) connection.seekTo(it)
            }
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly) {
                IconButton(enabled = !preview && transport.canSkipPrevious, onClick = { connection.seekToPrevious() }, modifier = Modifier.size(48.dp)) {
                    Icon(painterResource(R.drawable.skip_previous), "Previous track", tint = ExotifyCardInk)
                }
                IconButton(enabled = !preview, onClick = {
                    if (transport.playbackState == Player.STATE_ENDED) {
                        connection.seekTo(0)
                        connection.player.playWhenReady = true
                    } else connection.togglePlayPause()
                }, modifier = Modifier.size(58.dp).clip(CircleShape).background(ExotifyCardAccent)) {
                    Icon(painterResource(if (transport.isPlaying) R.drawable.pause else R.drawable.play),
                        if (transport.isPlaying) "Pause" else "Play", tint = Color.Black, modifier = Modifier.size(30.dp))
                }
                IconButton(enabled = !preview && transport.canSkipNext, onClick = { connection.seekToNext() }, modifier = Modifier.size(48.dp)) {
                    Icon(painterResource(R.drawable.skip_next), "Next track", tint = ExotifyCardInk)
                }
            }
        }
    }
}