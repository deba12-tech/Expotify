package com.mochyy.mochymusic.ui.player.styles

import androidx.compose.animation.Crossfade
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.media3.common.C
import androidx.media3.common.Player
import coil3.compose.AsyncImage
import coil3.memory.MemoryCache
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.mochyy.mochymusic.LocalPlayerConnection
import com.mochyy.mochymusic.R
import com.mochyy.mochymusic.extensions.togglePlayPause
import com.mochyy.mochymusic.ui.player.models.ProgressState
import com.mochyy.mochymusic.ui.player.models.QueueState
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import com.mochyy.mochymusic.utils.makeTimeString

internal val ExotifyThemeKey = stringPreferencesKey("exotifyPlayerTheme")
internal enum class ExotifyTheme(val title: String, val subtitle: String, val top: Color, val bottom: Color, val ink: Color, val accent: Color) {
    PORCELAIN("Porcelain", "Red vinyl • tactile knobs", Color(0xFFF1F0EE), Color(0xFFE6E4E1), Color(0xFF222222), Color(0xFFA41D2C)),
    SLEEVE("Sleeve", "Album sleeve • warm paper", Color(0xFFF1C1AB), Color(0xFFF7E9DD), Color(0xFF321C1B), Color(0xFFB82F2B)),
    OBSIDIAN("Obsidian", "Black record • brushed metal", Color(0xFF77623B), Color(0xFF151414), Color(0xFFFFF5E2), Color(0xFFC8AA73)),
    COVERFLOW("Cover Flow", "Layered queue • amber glass", Color(0xFF8B4910), Color(0xFF391B14), Color(0xFFFFF4DB), Color(0xFFF3B552)),
    CASSETTE("Cassette", "Mechanical tape • graphite", Color(0xFF595B5B), Color(0xFF262829), Color(0xFFF3F0E9), Color(0xFFF7A44B)),
    ORBIT("Lyric Orbit", "Synced words • copper circle", Color(0xFF181717), Color(0xFF0E0E10), Color(0xFFF8E9E1), Color(0xFFC75830)),
    PRISM("Prism", "Glass disc • violet light", Color(0xFF694777), Color(0xFF09080E), Color(0xFFF9EDFF), Color(0xFFCFA1F3));
    val muted: Color get() = ink.copy(alpha = .68f)
    companion object { fun read(value: String): ExotifyTheme = entries.firstOrNull { it.name == value } ?: PORCELAIN }
}

@Composable
internal fun ExotifyThemePicker(selected: ExotifyTheme, onPick: (ExotifyTheme) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Player themes", fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                for (theme in ExotifyTheme.entries) {
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable { onPick(theme) }.padding(vertical = 8.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(48.dp).clip(RoundedCornerShape(11.dp)).background(Brush.verticalGradient(listOf(theme.top, theme.bottom))), contentAlignment = Alignment.Center) {
                            Box(Modifier.size(26.dp).clip(CircleShape).background(theme.accent).border(2.dp, theme.ink.copy(alpha = .35f), CircleShape))
                        }
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(theme.title, fontWeight = FontWeight.SemiBold)
                            Text(theme.subtitle, style = MaterialTheme.typography.bodySmall)
                        }
                        RadioButton(selected = selected == theme, onClick = { onPick(theme) })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } }
    )
}

/** Track change motion is independent of the playhead so no heavy layout has to redraw. */
@Composable
internal fun rememberExotifyTrackMotion(mediaId: String, theme: ExotifyTheme, preview: Boolean): State<Float> {
    val motion = remember { Animatable(1f) }
    var previous by remember { mutableStateOf(mediaId) }
    val interactive = LocalStyleInteractive.current
    LaunchedEffect(mediaId, theme, preview) {
        val changed = previous.isNotBlank() && previous != mediaId
        previous = mediaId
        if (!changed || preview || !interactive()) {
            motion.snapTo(1f)
            return@LaunchedEffect
        }
        val duration = when (theme) {
            ExotifyTheme.PORCELAIN -> 430
            ExotifyTheme.SLEEVE -> 340
            ExotifyTheme.OBSIDIAN -> 390
            ExotifyTheme.COVERFLOW -> 320
            ExotifyTheme.CASSETTE -> 280
            ExotifyTheme.ORBIT -> 330
            ExotifyTheme.PRISM -> 400
        }
        motion.snapTo(0f)
        motion.animateTo(1f, tween(duration, easing = FastOutSlowInEasing))
    }
    return motion.asState()
}

@Composable
internal fun ExotifyVariant(theme: ExotifyTheme, actions: StyleActions, onThemes: () -> Unit, modifier: Modifier = Modifier, preview: Boolean = false) {
    val connection = LocalPlayerConnection.current ?: return
    val track by connection.uiState.trackInfo.collectAsState()
    val transport by connection.uiState.transportState.collectAsState()
    val progress = connection.uiState.progressState.collectAsState()
    val seek = rememberExotifySeek(track.mediaId, progress)
    val motion = rememberExotifyTrackMotion(track.mediaId, theme, preview)
    val interactive = LocalStyleInteractive.current
    val canInteract = { !preview && interactive() }
    val fraction = remember(seek) { { seek.fraction } }
    val toggle = {
        if (canInteract()) {
            if (transport.playbackState == Player.STATE_ENDED) {
                connection.seekTo(0)
                connection.player.playWhenReady = true
            } else connection.togglePlayPause()
        }
    }
    val selectQueue: (Int) -> Unit = { if (canInteract()) connection.playQueueItem(it) }
    BoxWithConstraints(modifier.background(Brush.verticalGradient(listOf(theme.top, theme.bottom)))) {
        val artSize = minOf(maxWidth - 32.dp, (maxHeight * .36f).coerceAtLeast(180.dp), 330.dp).coerceAtLeast(150.dp)
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                ThemeIcon(R.drawable.expand_more, "Close player", theme, onClick = actions.onClose)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("EXOTIFY", fontSize = 11.sp, letterSpacing = 2.sp, color = theme.muted, fontWeight = FontWeight.Bold)
                    Text(theme.title, fontSize = 15.sp, color = theme.ink, fontWeight = FontWeight.SemiBold)
                }
                ThemeIcon(R.drawable.more_horiz, "More options", theme, onClick = actions.onOtherMenu)
            }
            Spacer(Modifier.height(12.dp))
            if (theme == ExotifyTheme.ORBIT) {
                OrbitLines(progress, track.mediaId, track.title, track.artist, theme, motion, onLyrics = { actions.onLyrics?.invoke() })
                Spacer(Modifier.height(12.dp))
                ThemeTransport(theme, transport.isPlaying, transport.canSkipPrevious, transport.canSkipNext, toggle,
                    { if (canInteract()) connection.seekToPrevious() }, { if (canInteract()) connection.seekToNext() })
                Spacer(Modifier.height(8.dp))
            }
            if (theme == ExotifyTheme.PRISM) ThemeTitle(track.title, track.artist, track.liked, theme) { if (canInteract()) connection.toggleLike() }
            when (theme) {
                ExotifyTheme.SLEEVE -> SleeveArt(track.thumbnailUrl, track.title, motion, Modifier.size(artSize))
                ExotifyTheme.OBSIDIAN -> RecordArt(track.thumbnailUrl, theme, fraction, spinning = transport.isPlaying && !preview, arm = true, modifier = Modifier.size(artSize), motion = motion)
                ExotifyTheme.COVERFLOW -> {
                    val queue by connection.uiState.queueState.collectAsState()
                    QueueCarousel(queue, track.thumbnailUrl, theme, selectQueue, motion, Modifier.fillMaxWidth().height(artSize))
                }
                ExotifyTheme.CASSETTE -> CassetteArt(track.thumbnailUrl, track.title, track.artist, transport.isPlaying && !preview, theme, motion, Modifier.fillMaxWidth().height(artSize * .82f))
                ExotifyTheme.ORBIT -> RecordArt(track.thumbnailUrl, theme, fraction, false, false, Modifier.size(artSize), fullArt = true, motion = motion)
                ExotifyTheme.PRISM -> RecordArt(track.thumbnailUrl, theme, fraction, transport.isPlaying && !preview, false, Modifier.size(artSize), glass = true, motion = motion)
                ExotifyTheme.PORCELAIN -> Unit
            }
            Spacer(Modifier.height(18.dp))
            if (theme != ExotifyTheme.PRISM && theme != ExotifyTheme.ORBIT) ThemeTitle(track.title, track.artist, track.liked, theme) { if (canInteract()) connection.toggleLike() }
            if (theme == ExotifyTheme.ORBIT) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                ThemeIcon(if (track.liked) R.drawable.ic_untitled_heart else R.drawable.ic_untitled_heart_unfill, "Favourite", theme) { if (canInteract()) connection.toggleLike() }
            }
            ExotifySeekBar(seek, preview, theme.accent, theme.ink.copy(alpha = .2f), theme.muted,
                onSeek = { if (canInteract()) connection.seekTo(it) })
            if (theme != ExotifyTheme.ORBIT) {
                Spacer(Modifier.height(8.dp))
                ThemeTransport(theme, transport.isPlaying, transport.canSkipPrevious, transport.canSkipNext, toggle,
                    { if (canInteract()) connection.seekToPrevious() }, { if (canInteract()) connection.seekToNext() })
            }
            Spacer(Modifier.height(17.dp))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(theme.ink.copy(alpha = .08f)).border(1.dp, theme.ink.copy(alpha = .18f), RoundedCornerShape(50)),
                horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                ThemeIcon(R.drawable.lyrics, "Lyrics", theme) { actions.onLyrics?.invoke() }
                ThemeIcon(R.drawable.queue_music, "Queue", theme) { actions.onQueue?.invoke() }
                ThemeIcon(R.drawable.equalizer, "Equalizer", theme) { actions.onEqualizer?.invoke() }
                TextButton(onClick = onThemes, colors = ButtonDefaults.textButtonColors(contentColor = theme.ink)) { Text("Themes", fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

@Composable
private fun ThemeTitle(title: String, artist: String, liked: Boolean, theme: ExotifyTheme, onLike: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        ExotifyTrackTitle(title, artist, theme.ink, theme.muted, 24, "Your library", Modifier.weight(1f))
        ThemeIcon(if (liked) R.drawable.ic_untitled_heart else R.drawable.ic_untitled_heart_unfill, if (liked) "Remove favourite" else "Favourite", theme, onClick = onLike)
    }
}

@Composable
private fun ThemeIcon(icon: Int, description: String, theme: ExotifyTheme, enabled: Boolean = true, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(48.dp)) {
        Icon(painterResource(icon), description, tint = theme.ink.copy(alpha = if (enabled) 1f else .35f), modifier = Modifier.size(23.dp))
    }
}

@Composable
private fun ThemeTransport(theme: ExotifyTheme, playing: Boolean, prev: Boolean, next: Boolean, toggle: () -> Unit, previous: () -> Unit, following: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        ThemeIcon(R.drawable.skip_previous, "Previous", theme, prev, previous)
        Spacer(Modifier.width(22.dp))
        Box(Modifier.size(63.dp).shadow(6.dp, CircleShape).clip(CircleShape).background(if (theme == ExotifyTheme.SLEEVE) theme.ink else theme.accent).clickable(onClick = toggle), contentAlignment = Alignment.Center) {
            Icon(painterResource(if (playing) R.drawable.pause else R.drawable.play), if (playing) "Pause" else "Play", tint = if (theme == ExotifyTheme.SLEEVE) Color.White else Color(0xFF181217), modifier = Modifier.size(27.dp))
        }
        Spacer(Modifier.width(22.dp))
        ThemeIcon(R.drawable.skip_next, "Next", theme, next, following)
    }
}

// Keep the last successful artwork in memory as the next request's placeholder. Coil
// decodes according to its displayed constraints and crossfades only after loading completes.
@Composable
internal fun ExotifyArtwork(model: Any?, label: String, modifier: Modifier, fallbackSize: Int = 44, background: Color = Color(0xFF282429)) {
    val context = LocalContext.current
    var previousKey by remember { mutableStateOf<MemoryCache.Key?>(null) }
    val request = remember(context, model) {
        ImageRequest.Builder(context)
            .data(model)
            .placeholderMemoryCacheKey(previousKey)
            .crossfade(220)
            .build()
    }
    // Null (or blank) metadata really means there is no artwork; do not keep the last
    // song's cover indefinitely. The initial/error fallback remains available.
    if (model == null || model is String && model.isBlank()) {
        SideEffect { previousKey = null }
    }
    Box(modifier.background(background), contentAlignment = Alignment.Center) {
        Text(label.take(1).ifBlank { "E" }.uppercase(), color = Color.White.copy(alpha = .8f), fontSize = fallbackSize.sp, fontWeight = FontWeight.Bold)
        if (model != null && !(model is String && model.isBlank())) {
            AsyncImage(
                model = request,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                onSuccess = { previousKey = it.result.memoryCacheKey },
            )
        }
    }
}

@Composable
internal fun ExotifyTrackTitle(title: String, artist: String, ink: Color, muted: Color, titleSize: Int, blankArtist: String, modifier: Modifier = Modifier) {
    // Stable, two-line title geometry keeps the transport and sliders from moving
    // up/down whenever the next title wraps differently.
    Crossfade(targetState = title to artist, modifier = modifier, animationSpec = tween(180), label = "track title") { (name, author) ->
        Column(Modifier.fillMaxWidth()) {
            Text(name.ifBlank { "No track selected" }, color = ink, fontSize = titleSize.sp, lineHeight = 27.sp,
                fontWeight = FontWeight.Bold, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(author.ifBlank { blankArtist }, color = muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Stable
internal class ExotifySeekState(private val progress: State<ProgressState>) {
    var scrub by mutableStateOf<Float?>(null)
        private set
    var pending by mutableStateOf<Long?>(null)
        private set

    val duration: Long get() = progress.value.duration.takeIf { it > 0L && it != C.TIME_UNSET } ?: 0L
    val position: Long get() = (scrub?.let { (it * duration).toLong() } ?: pending ?: progress.value.position).coerceAtLeast(0L)
    val fraction: Float get() = if (duration > 0L) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f

    fun drag(value: Float) {
        pending = null
        scrub = value.coerceIn(0f, 1f)
    }

    fun release(onSeek: (Long) -> Unit) {
        val target = scrub?.let { (it * duration).toLong() }
        if (target != null && duration > 0L) {
            pending = target
            onSeek(target)
        }
        scrub = null
    }

    suspend fun settle(target: Long) {
        // The engine publishes position asynchronously. Until it confirms the seek
        // (or times out), hold the requested target instead of snapping back.
        withTimeoutOrNull(900L) {
            snapshotFlow { progress.value.position }.first { abs(it - target) <= 1000L }
        }
        if (pending == target) pending = null
    }
}

@Composable
internal fun rememberExotifySeek(mediaId: String, progress: State<ProgressState>): ExotifySeekState {
    val state = remember(mediaId, progress) { ExotifySeekState(progress) }
    LaunchedEffect(state) {
        snapshotFlow { state.pending }.collectLatest { target -> target?.let { state.settle(it) } }
    }
    return state
}

// Read the 15 Hz engine clock here, not in either player root. Artwork, labels,
// controls, and scroll layout avoid a full player recomposition on every tick.
@Composable
internal fun ExotifySeekBar(seek: ExotifySeekState, preview: Boolean, accent: Color, trackColor: Color, muted: Color, modifier: Modifier = Modifier, onSeek: (Long) -> Unit) {
    Slider(value = seek.fraction, onValueChange = seek::drag, onValueChangeFinished = { seek.release(onSeek) },
        enabled = seek.duration > 0 && !preview, modifier = modifier.fillMaxWidth(),
        colors = SliderDefaults.colors(thumbColor = accent, activeTrackColor = accent, inactiveTrackColor = trackColor))
    ExotifySeekTimes(seek, muted)
}

@Composable
private fun ExotifySeekTimes(seek: ExotifySeekState, muted: Color) {
    // Text only changes once per second even if position is polled 15 times/sec.
    val elapsed by remember(seek) { derivedStateOf { seek.position / 1000L * 1000L } }
    val duration by remember(seek) { derivedStateOf { seek.duration } }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(makeTimeString(elapsed), fontSize = 11.sp, color = muted)
        Text(if (duration > 0L) makeTimeString(duration) else "--:--", fontSize = 11.sp, color = muted)
    }
}

@Composable
internal fun rememberExotifyRotation(spinning: Boolean, degreesPerSecond: Float): State<Float> {
    val rotation = remember { mutableFloatStateOf(0f) }
    val interactive = LocalStyleInteractive.current
    LaunchedEffect(spinning, degreesPerSecond, interactive) {
        if (!spinning) return@LaunchedEffect
        // A style is also present under the mini player. Suspend frame work when
        // it is collapsed and keep the last rotation on pause/resume or song change.
        snapshotFlow { interactive() }.collectLatest { visible ->
            if (!visible) return@collectLatest
            var previous = 0L
            while (true) withFrameNanos { now ->
                if (previous != 0L) {
                    val elapsed = ((now - previous) / 1e9f).coerceIn(0f, 0.05f)
                    rotation.floatValue = (rotation.floatValue + elapsed * degreesPerSecond) % 360f
                }
                previous = now
            }
        }
    }
    return rotation
}

@Composable
private fun SleeveArt(artwork: String?, title: String, motion: State<Float>, modifier: Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val size = maxWidth
        Canvas(Modifier.align(Alignment.CenterEnd).size(size * .77f).graphicsLayer {
            // The record slides out of the sleeve and settles back in.
            translationX = this.size.width * .10f * (1f - motion.value)
            rotationZ = 18f * (1f - motion.value)
        }.shadow(9.dp, CircleShape).clip(CircleShape)) {
            drawCircle(Brush.sweepGradient(listOf(Color(0xFF111111), Color(0xFF3A3A3A), Color(0xFF121212), Color(0xFF333333), Color(0xFF111111)), center = center))
            for (i in 1..28) drawCircle(Color.White.copy(alpha = .065f), this.size.minDimension * (.13f + i * .012f), center, style = Stroke(1f))
        }
        ExotifyArtwork(artwork, title, Modifier.align(Alignment.CenterStart).size(size * .80f).graphicsLayer {
            val change = 1f - motion.value
            translationX = -this.size.width * .13f * change
            rotationZ = -5f - 7f * change
            alpha = .86f + .14f * motion.value
        }.shadow(18.dp, RoundedCornerShape(4.dp)).clip(RoundedCornerShape(4.dp)))
    }
}

@Composable
private fun RecordArt(artwork: String?, theme: ExotifyTheme, fraction: () -> Float, spinning: Boolean, arm: Boolean, modifier: Modifier, fullArt: Boolean = false, glass: Boolean = false, motion: State<Float>) {
    val rotation = rememberExotifyRotation(spinning, 130f)
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val diameter = maxWidth * .96f
        Canvas(Modifier.size(diameter).shadow(12.dp, CircleShape).clip(CircleShape)) {
            val radius = size.minDimension / 2f
            val palette = if (glass) listOf(Color(0xFF352E50), Color(0xFFACABB8), Color(0xFF413359), Color(0xFF5D7F9A), Color(0xFF352E50))
                else listOf(Color(0xFF080809), Color(0xFF292929), Color(0xFF0B0B0B), Color(0xFF343333), Color(0xFF080809))
            drawCircle(Brush.sweepGradient(palette, center = center), radius)
            for (i in 1..42) drawCircle(Color.White.copy(alpha = if (glass) .13f else .045f), radius * (.40f + i * .0135f), center, style = Stroke(.7.dp.toPx()))
        }
        ExotifyArtwork(artwork, "Exotify", Modifier.size(diameter * if (fullArt) .94f else .53f)
            .clip(CircleShape).graphicsLayer {
                val change = 1f - motion.value
                rotationZ = rotation.value + if (glass) 26f * change else if (fullArt) -12f * change else 10f * change
                val scale = when { glass -> .90f + .10f * motion.value; fullArt -> .96f + .04f * motion.value; else -> .98f + .02f * motion.value }
                scaleX = scale
                scaleY = scale
                alpha = if (glass) .65f + .35f * motion.value else 1f
            })
        Canvas(Modifier.fillMaxSize()) {
            val played = fraction()
            val r = size.minDimension * .47f
            val edge = center - Offset(r, r)
            drawArc(theme.ink.copy(alpha = .21f), -90f, 360f, false, topLeft = edge, size = Size(r * 2, r * 2), style = Stroke(2.dp.toPx()))
            drawArc(theme.accent, -90f, 360f * played, false, topLeft = edge, size = Size(r * 2, r * 2), style = Stroke(2.7.dp.toPx(), cap = StrokeCap.Round))
            if (arm) {
                val w = size.width
                val pivot = Offset(w * .91f, w * .15f)
                // Obsidian's stylus lifts away during the record change and returns.
                val lift = 1f - motion.value
                val tip = Offset(w * (.78f - played * .16f + .12f * lift), w * (.70f - .15f * lift))
                drawCircle(Color(0xFF262626), 12.dp.toPx(), pivot)
                drawLine(Color(0xFF717171), pivot, tip, 8.dp.toPx(), cap = StrokeCap.Round)
                drawLine(Color(0xFFD9D9D9), pivot, tip, 3.dp.toPx(), cap = StrokeCap.Round)
                drawLine(Color(0xFF151515), tip, tip + Offset(-w * .035f, w * .06f), 12.dp.toPx(), cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun QueueCarousel(queue: QueueState, current: String?, theme: ExotifyTheme, select: (Int) -> Unit, motion: State<Float>, modifier: Modifier) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val w = maxWidth
        val i = queue.currentIndex
        var lastIndex by remember { mutableIntStateOf(i) }
        var direction by remember { mutableFloatStateOf(1f) }
        LaunchedEffect(i) {
            if (i != lastIndex) {
                direction = if (i > lastIndex) 1f else -1f
                lastIndex = i
            }
        }
        val left = queue.items.getOrNull(i - 1)
        val right = queue.items.getOrNull(i + 1)
        if (left != null) ExotifyArtwork(left.artworkUri, left.title, Modifier.align(Alignment.CenterStart).size(w * .43f).graphicsLayer { rotationY = 23f; rotationZ = -5f }.clip(RoundedCornerShape(17.dp)).clickable { select(left.uid) })
        if (right != null) ExotifyArtwork(right.artworkUri, right.title, Modifier.align(Alignment.CenterEnd).size(w * .43f).graphicsLayer { rotationY = -23f; rotationZ = 5f }.clip(RoundedCornerShape(17.dp)).clickable { select(right.uid) })
        Column(Modifier.align(Alignment.Center).width(w * .62f).graphicsLayer {
            // Direction comes from queue movement, so previous and next travel opposite ways.
            val change = 1f - motion.value
            translationX = this.size.width * .24f * direction * change
            rotationY = -18f * direction * change
            scaleX = .92f + .08f * motion.value
            scaleY = scaleX
            alpha = .68f + .32f * motion.value
        }.shadow(16.dp, RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(theme.ink.copy(alpha = .14f)).border(1.dp, theme.ink.copy(alpha = .28f), RoundedCornerShape(22.dp)).padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            ExotifyArtwork(current, "Exotify", Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(15.dp)))
            Text(queue.items.getOrNull(i)?.title ?: "Now playing", color = theme.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp))
            Text(queue.items.getOrNull(i)?.artist.orEmpty(), color = theme.muted, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun CassetteArt(artwork: String?, title: String, artist: String, spinning: Boolean, theme: ExotifyTheme, motion: State<Float>, modifier: Modifier) {
    val turn = rememberExotifyRotation(spinning, 120f)
    Box(modifier.graphicsLayer {
        // Mechanical tape insertion: a short downward seat, rather than a floating fade.
        val change = 1f - motion.value
        translationY = -this.size.height * .09f * change
        rotationX = 7f * change
    }.shadow(12.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(Brush.verticalGradient(listOf(Color(0xFFB7B8B5), Color(0xFF717372)))).border(2.dp, Color(0xFFC7C9C6), RoundedCornerShape(20.dp)).padding(16.dp)) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.SpaceBetween) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("EXOTIFY  /  SIDE A", color = Color(0xFF2D2D2D), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.3.sp)
                Text("TYPE II", color = Color(0xFF2D2D2D), fontSize = 11.sp)
            }
            Row(Modifier.fillMaxWidth().weight(1f).padding(vertical = 10.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFE69A45)).padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
                ExotifyArtwork(artwork, title, Modifier.size(46.dp).clip(RoundedCornerShape(4.dp)))
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                    Text(title.ifBlank { "Your music" }, color = Color(0xFF232323), fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(artist, color = Color(0xFF36302D), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Box(Modifier.fillMaxWidth().height(58.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xFF212222)).border(2.dp, Color(0xFF3A3A3A), RoundedCornerShape(13.dp))) {
                Canvas(Modifier.fillMaxSize()) {
                    val r = size.height * .36f
                    for (x in listOf(.28f, .72f)) {
                        val c = Offset(size.width * x, size.height / 2f)
                        drawCircle(Color(0xFFC2C3C1), r, c)
                        drawCircle(Color(0xFF4F5050), r * .7f, c)
                        for (j in 0..4) {
                            val angle = Math.toRadians((turn.value + j * 72f + (1f - motion.value) * 34f).toDouble())
                            val u = Offset(kotlin.math.cos(angle).toFloat(), kotlin.math.sin(angle).toFloat())
                            drawLine(Color(0xFFE1E2E0), c + u * r * .25f, c + u * r * .66f, 3.dp.toPx())
                        }
                    }
                    drawLine(Color(0xFF765036), Offset(size.width * .35f, size.height * .5f), Offset(size.width * .65f, size.height * .5f), 5.dp.toPx())
                }
            }
            Text("ANALOG COLLECTION", color = Color(0xFF191919), fontSize = 10.sp, letterSpacing = 1.sp, modifier = Modifier.padding(top = 7.dp))
        }
    }
}

@Composable
private fun OrbitLines(progress: State<ProgressState>, mediaId: String, title: String, artist: String, theme: ExotifyTheme, motion: State<Float>, onLyrics: () -> Unit) {
    val lyrics = rememberStyleLyrics(readings = true)
    val lines = if (lyrics.mediaId == mediaId) lyrics.lines else emptyList()
    // Recompose only when the active line changes. Search the sorted timings
    // in O(log n) instead of scanning every lyric at every audio clock tick.
    val current by remember(lines, progress) {
        derivedStateOf {
            val time = progress.value.position
            val index = lines.binarySearch { it.time.compareTo(time) }
            if (index >= 0) index else (-index - 2).coerceAtLeast(0)
        }
    }
    Column(Modifier.fillMaxWidth().graphicsLayer {
        translationY = this.size.height * .08f * (1f - motion.value)
        alpha = .60f + .40f * motion.value
    }.clip(RoundedCornerShape(26.dp)).border(1.dp, theme.ink.copy(alpha = .1f), RoundedCornerShape(26.dp)).clickable(onClick = onLyrics).padding(17.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(title.ifBlank { "Lyric Orbit" }, color = theme.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(artist, color = theme.muted, fontSize = 11.sp)
        Spacer(Modifier.height(13.dp))
        if (lines.isEmpty()) {
            Text("Synced lyrics appear here when available.", color = theme.muted, fontSize = 13.sp, textAlign = TextAlign.Center)
        } else {
            AnimatedContent(
                targetState = current,
                transitionSpec = {
                    val direction = if (targetState >= initialState) 1 else -1
                    (slideInVertically(tween(220)) { it * direction / 3 } + fadeIn(tween(180))) togetherWith
                        (slideOutVertically(tween(220)) { -it * direction / 3 } + fadeOut(tween(120)))
                },
                label = "Orbit synced lyric flow",
            ) { active ->
                Column(Modifier.fillMaxWidth().heightIn(min = 82.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    for (i in (active - 1)..(active + 1)) {
                        Text(lines.getOrNull(i)?.text.orEmpty(), color = if (i == active) theme.ink else theme.muted.copy(alpha = .6f),
                            fontSize = if (i == active) 16.sp else 13.sp, fontWeight = if (i == active) FontWeight.Bold else FontWeight.Normal,
                            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(vertical = 4.dp))
                    }
                }
            }
        }
    }
}
