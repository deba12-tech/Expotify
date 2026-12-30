package com.mochyy.mochymusic.ui.player.styles

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.C
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.extensions.togglePlayPause
import com.mochyy.mochymusic.modules.skin.SheetKind
import com.mochyy.mochymusic.ui.player.rememberMusicVolume
import com.mochyy.mochymusic.utils.makeTimeString
import com.mochyy.mochymusic.utils.rememberPreference
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val DeckPaper = Color(0xFFF1F0EE)
private val DeckInk = Color(0xFF222222)
private val DeckMuted = Color(0xFF62615F)
private val DeckRed = Color(0xFFA41D2C)
private val DeckLine = Color(0xFFD4D2CE)

/** An original porcelain-and-red-vinyl interface over Mochy's existing PlayerConnection. */
@Composable
internal fun VinylStudioPlayer(actions: StyleActions, modifier: Modifier = Modifier, preview: Boolean = false) {
    val (storedTheme, saveTheme) = rememberPreference(ExotifyThemeKey, defaultValue = ExotifyTheme.PORCELAIN.name)
    val chosenTheme = ExotifyTheme.read(storedTheme)
    var choosingTheme by remember { mutableStateOf(false) }
    if (choosingTheme && !preview) ExotifyThemePicker(chosenTheme,
        onPick = { saveTheme(it.name); choosingTheme = false },
        onDismiss = { choosingTheme = false })
    if (chosenTheme != ExotifyTheme.PORCELAIN) {
        ExotifyVariant(chosenTheme, actions, onThemes = { choosingTheme = true }, modifier = modifier, preview = preview)
        return
    }
    val connection = LocalPlayerConnection.current ?: return
    val track by connection.uiState.trackInfo.collectAsState()
    val transport by connection.uiState.transportState.collectAsState()
    val progress = connection.uiState.progressState.collectAsState()
    val seek = rememberExotifySeek(track.mediaId, progress)
    val motion = rememberExotifyTrackMotion(track.mediaId, ExotifyTheme.PORCELAIN, preview)
    val fraction = remember(seek) { { seek.fraction } }
    val volume = rememberMusicVolume(!preview)
    val interactive = LocalStyleInteractive.current
    fun toggle() {
        if (!preview && interactive()) {
            if (transport.playbackState == Player.STATE_ENDED) {
                connection.seekTo(0)
                connection.player.playWhenReady = true
            } else connection.togglePlayPause()
        }
    }
    BoxWithConstraints(modifier.background(DeckPaper)) {
        val recordSize = minOf(maxWidth - 32.dp, (maxHeight * 0.39f).coerceAtLeast(200.dp), 340.dp).coerceAtLeast(160.dp)
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                DeckIcon(R.drawable.expand_more, "Close player", onClick = actions.onClose)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("EXOTIFY  /  NOW PLAYING", color = DeckMuted, fontSize = 10.sp, letterSpacing = 2.3.sp, fontWeight = FontWeight.Medium)
                    Text("The listening room", color = DeckInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
                DeckIcon(R.drawable.more_horiz, "More options", onClick = actions.onOtherMenu)
            }
            Spacer(Modifier.height(6.dp))
            VinylRecord(track.thumbnailUrl, transport.isPlaying && !preview, fraction, motion, Modifier.size(recordSize))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                ExotifyTrackTitle(track.title, track.artist, DeckInk, DeckMuted, 23, "Your music library", Modifier.weight(1f))
                DeckIcon(if (track.liked) R.drawable.ic_untitled_heart else R.drawable.ic_untitled_heart_unfill,
                    if (track.liked) "Remove from favourites" else "Add to favourites", tint = if (track.liked) DeckRed else DeckInk,
                    onClick = { if (!preview && interactive()) connection.toggleLike() })
            }
            Spacer(Modifier.height(12.dp))
            // Real controls: audio equalizer, device music volume, and playback speed.
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                KnobButton("Equalizer", R.drawable.equalizer, onClick = { actions.onEqualizer?.invoke() })
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(76.dp).shadow(7.dp, CircleShape).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF434343), Color(0xFF151515)))),
                        contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize()) {
                            val radius = size.minDimension / 2f
                            for (i in 0..24) {
                                val radians = (135.0 + i * 11.25) * PI / 180.0
                                val u = Offset(cos(radians).toFloat(), sin(radians).toFloat())
                                drawLine(if (i / 24f <= volume.shown) Color(0xFFE3B8B9) else Color(0xFF757575),
                                    center + u * (radius * .73f), center + u * (radius * .88f), strokeWidth = 1.5.dp.toPx(), cap = StrokeCap.Round)
                            }
                        }
                        Text("${(volume.shown * 100).toInt()}%", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Text("Volume", color = DeckMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
                }
                KnobButton("Speed", R.drawable.speed, onClick = { actions.onOpenSheet?.invoke(SheetKind.Speed) })
            }
            Slider(value = volume.shown.coerceIn(0f, 1f), onValueChange = { if (!preview) volume.drag(it) },
                onValueChangeFinished = { volume.release() }, enabled = !preview, modifier = Modifier.fillMaxWidth().height(30.dp),
                colors = SliderDefaults.colors(thumbColor = DeckInk, activeTrackColor = DeckInk, inactiveTrackColor = DeckLine))
            ExotifySeekBar(seek, preview, DeckRed, DeckLine, DeckMuted, Modifier.height(40.dp)) {
                if (!preview && interactive()) connection.seekTo(it)
            }
            Row(Modifier.fillMaxWidth().padding(top = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                DeckIcon(R.drawable.skip_previous, "Previous", enabled = transport.canSkipPrevious, onClick = { if (!preview && interactive()) connection.seekToPrevious() })
                Spacer(Modifier.width(26.dp))
                Box(Modifier.size(60.dp).shadow(7.dp, CircleShape).clip(CircleShape).background(DeckInk)
                    .clickable(enabled = !preview, onClick = ::toggle), contentAlignment = Alignment.Center) {
                    Icon(painterResource(if (transport.isPlaying) R.drawable.pause else R.drawable.play),
                        contentDescription = if (transport.isPlaying) "Pause" else "Play", tint = Color.White, modifier = Modifier.size(27.dp))
                }
                Spacer(Modifier.width(26.dp))
                DeckIcon(R.drawable.skip_next, "Next", enabled = transport.canSkipNext, onClick = { if (!preview && interactive()) connection.seekToNext() })
            }
            Spacer(Modifier.height(15.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(15.dp)).border(1.dp, DeckLine, RoundedCornerShape(15.dp)),
                horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { actions.onLyrics?.invoke() }, colors = ButtonDefaults.textButtonColors(contentColor = DeckInk)) { Text("Lyrics") }
                Box(Modifier.width(1.dp).height(22.dp).background(DeckLine))
                TextButton(onClick = { actions.onQueue?.invoke() }, colors = ButtonDefaults.textButtonColors(contentColor = DeckInk)) { Text("Up next") }
                Box(Modifier.width(1.dp).height(22.dp).background(DeckLine))
                TextButton(onClick = { choosingTheme = true }, colors = ButtonDefaults.textButtonColors(contentColor = DeckInk)) { Text("Themes") }
            }
        }
    }
}

@Composable
private fun DeckIcon(icon: Int, label: String, tint: Color = DeckInk, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Icon(painterResource(icon), contentDescription = label, tint = if (enabled) tint else tint.copy(alpha = .35f), modifier = Modifier.size(23.dp))
    }
}

@Composable
private fun KnobButton(label: String, icon: Int, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(52.dp).shadow(4.dp, CircleShape).clip(CircleShape)
            .background(Brush.linearGradient(listOf(Color.White, Color(0xFFD6D5D2))))
            .border(1.dp, Color.White, CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), contentDescription = label, tint = DeckInk, modifier = Modifier.size(21.dp))
        }
        Text(label, color = DeckMuted, fontSize = 11.sp, modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable
private fun VinylRecord(artwork: String?, spinning: Boolean, fraction: () -> Float, motion: State<Float>, modifier: Modifier) {
    val rotation = rememberExotifyRotation(spinning, 180f)
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val side = maxWidth * .87f
        Canvas(Modifier.align(Alignment.Center).size(side).shadow(13.dp, CircleShape).clip(CircleShape)) {
            val r = size.minDimension / 2f
            drawCircle(Brush.sweepGradient(listOf(Color(0xFF781421), Color(0xFFC92A3D), Color(0xFF8F1423),
                Color(0xFFCD3447), Color(0xFF781421)), center = center), r)
            for (i in 0..79) {
                val radius = r * (.33f + i / 80f * .64f)
                drawCircle(Color.Black.copy(alpha = if (i % 5 == 0) .18f else .07f), radius, center, style = Stroke(.7.dp.toPx()))
            }
            drawCircle(Brush.sweepGradient(listOf(Color.Transparent, Color.White.copy(alpha = .26f),
                Color.Transparent, Color.Transparent, Color.White.copy(alpha = .13f), Color.Transparent), center = center),
                r * .79f, center, style = Stroke(r * .38f))
            drawCircle(Color(0xFF230D10), r * .328f)
        }
        Box(Modifier.size(side * .30f).clip(CircleShape).background(Color(0xFF242122))
            .graphicsLayer {
                // A new red vinyl label eases into place without disrupting continuous rotation.
                rotationZ = rotation.value + 18f * (1f - motion.value)
                scaleX = .92f + .08f * motion.value
                scaleY = scaleX
            }, contentAlignment = Alignment.Center) {
            ExotifyArtwork(artwork, "E", Modifier.fillMaxSize(), fallbackSize = 16, background = Color(0xFF242122))
            Box(Modifier.size(5.dp).clip(CircleShape).background(DeckPaper))
        }
        Canvas(Modifier.fillMaxSize()) {
            val played = fraction()
            val w = size.width
            val pivot = Offset(w * .93f, w * .13f)
            val elbow = Offset(w * .83f, w * .47f)
            val lift = 1f - motion.value
            val head = Offset(w * (.76f - .16f * played + .10f * lift), w * (.56f - .03f * played - .08f * lift))
            val shadow = Offset(3.dp.toPx(), 4.dp.toPx())
            drawLine(Color.Black.copy(alpha = .15f), pivot + shadow, elbow + shadow, 10.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color.Black.copy(alpha = .15f), elbow + shadow, head + shadow, 10.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(Color(0xFF353535), 9.dp.toPx(), pivot)
            drawCircle(Color(0xFFB7B8B9), 6.dp.toPx(), pivot)
            drawLine(Color(0xFF777A7D), pivot, elbow, 6.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color(0xFF777A7D), elbow, head, 6.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color(0xFFE0E1E2), pivot, elbow, 2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color(0xFFE0E1E2), elbow, head, 2.dp.toPx(), cap = StrokeCap.Round)
            drawLine(Color(0xFF252525), head, head + Offset(-w * .038f, w * .022f), 10.dp.toPx(), cap = StrokeCap.Round)
        }
    }
}
