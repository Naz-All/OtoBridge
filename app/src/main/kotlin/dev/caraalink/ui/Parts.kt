package dev.caraalink.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.caraalink.R
import dev.caraalink.ui.theme.Oto
import dev.caraalink.ui.theme.OtoColors

enum class RingMode { IDLE, SPIN, FULL, ALERT }

/** The page colour, with a faint wash of [tint] at the top that follows the status. */
fun Modifier.otoBackground(colors: OtoColors, tint: Color = Color.Transparent): Modifier = background(colors.background).drawBehind {
    if (tint.alpha > 0f) {
        drawRect(Brush.radialGradient(listOf(tint, Color.Transparent), center = Offset(size.width / 2, size.height * 0.22f), radius = size.width * 0.9f))
    }
}

/** The app icon as a badge: the white mark on the brick-red gradient. */
@Composable
fun LogoBadge(size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(Brush.linearGradient(listOf(Color(0xFFDA7350), Color(0xFFB2452C)))),
        contentAlignment = Alignment.Center,
    ) {
        Icon(painterResource(R.drawable.ic_oto_mark), contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.72f))
    }
}

/**
 * The status circle: a soft disc with the car in it, a ring that turns while searching, green when connected
 * and amber when it needs the driver. Only the search moves. A ring that kept animating while connected redrew
 * this screen 120 times a second, on the same thread that has to draw the car's picture.
 */
@Composable
fun StatusRing(mode: RingMode, icon: Painter, label: String, modifier: Modifier = Modifier) {
    val c = Oto.colors
    val angle = if (mode == RingMode.SPIN) {
        rememberInfiniteTransition(label = "ring")
            .animateFloat(0f, 360f, infiniteRepeatable(tween(1400, easing = LinearEasing)), label = "spin")
    } else {
        null
    }
    val (ringColor, disc) = when (mode) {
        RingMode.IDLE -> c.border to c.surface
        RingMode.SPIN -> c.accent to c.accentSoft
        RingMode.FULL -> c.good to c.goodSoft
        RingMode.ALERT -> c.warn to c.warnSoft
    }
    val labelColor = if (mode == RingMode.IDLE) c.muted else ringColor
    Box(modifier.size(184.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val width = 6.dp.toPx()
            val inset = 10.dp.toPx()
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            drawCircle(disc, radius = arcSize.width / 2 - width)
            drawArc(c.border, 0f, 360f, false, topLeft, arcSize, style = Stroke(width))
            if (mode == RingMode.IDLE) return@Canvas
            val sweep = if (mode == RingMode.SPIN) 90f else 360f
            rotate(angle?.value ?: -90f) {
                drawArc(ringColor, 0f, sweep, false, topLeft, arcSize, style = Stroke(width, cap = StrokeCap.Round))
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = if (mode == RingMode.IDLE) c.muted else c.text, modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(8.dp))
            Text(label, color = labelColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

enum class Lamp { ON, OFF, ALERT }

/** One of the three status tiles under the circle: green when fine, amber when it needs the driver, grey when off. */
@Composable
fun StatusTile(icon: Painter, label: String, lamp: Lamp, modifier: Modifier = Modifier) {
    val c = Oto.colors
    val (fg, bg) = when (lamp) {
        Lamp.ON -> c.good to c.goodSoft
        Lamp.ALERT -> c.warn to c.warnSoft
        Lamp.OFF -> c.faint to c.surfaceAlt
    }
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(18.dp))
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(36.dp).background(bg, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = if (lamp == Lamp.OFF) c.muted else c.text, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
    }
}

/** The main action: a filled pill in the accent colour. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Oto.colors
    PillButton(text, onClick, c.accent, c.onAccent, modifier)
}

/** The main action when something needs the driver. */
@Composable
fun AlertButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = Oto.colors
    PillButton(text, onClick, c.warn, c.onWarn, modifier)
}

@Composable
private fun PillButton(text: String, onClick: () -> Unit, fill: Color, ink: Color, modifier: Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(50))
            .background(fill)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
    }
}

/** The quiet secondary action under the main one. */
@Composable
fun TextLink(text: String, onClick: () -> Unit) {
    Text(
        text,
        color = Oto.colors.accent,
        fontSize = 15.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

/** The app's version and build, under the wordmark and at the foot of Settings. */
@Composable
fun Byline(modifier: Modifier = Modifier) {
    // The build in every screenshot a user sends.
    Text(
        "v${dev.caraalink.BuildConfig.VERSION_NAME} (${dev.caraalink.BuildConfig.GIT_SHA})",
        modifier, color = Oto.colors.faint, fontSize = 11.sp,
    )
}

/** Logo, name and version; the settings gear when [onOpenSettings] is given. */
@Composable
fun TopBar(onOpenSettings: (() -> Unit)? = null) {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LogoBadge(36.dp)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, color = Oto.colors.text)
                Byline()
            }
        }
        if (onOpenSettings != null) {
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Outlined.Settings, contentDescription = stringResource(R.string.settings), tint = Oto.colors.muted)
            }
        }
    }
}
