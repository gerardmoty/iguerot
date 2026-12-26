package com.iguerot.hakodech.ui

import android.media.MediaPlayer
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iguerot.hakodech.Config
import com.iguerot.hakodech.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Boîte de tsedaka en relief : on la touche, une pièce d'or tombe dans la fente
 * avec le bruit de la pièce, puis la page de dons du Ohel s'ouvre dans le navigateur.
 */
@Composable
fun TsedakaBox(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val uri = LocalUriHandler.current
    val scope = rememberCoroutineScope()
    val coinY = remember { Animatable(0f) }      // 0 = au-dessus, 1 = dans la fente
    val coinAlpha = remember { Animatable(0f) }
    val boxScale = remember { Animatable(1f) }
    var busy by remember { mutableStateOf(false) }
    val measurer = rememberTextMeasurer()
    val ohel = remember(measurer) {
        measurer.measure(
            AnnotatedString("OHEL"),
            style = TextStyle(color = GoldLight, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp, fontFamily = FontFamily.Serif)
        )
    }
    val label = remember(measurer) {
        measurer.measure(
            AnnotatedString("צדקה"),
            style = TextStyle(color = GoldBright, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        )
    }

    fun give() {
        if (busy) return
        busy = true
        scope.launch {
            coinY.snapTo(0f); coinAlpha.snapTo(1f)
            coinY.animateTo(1f, tween(520, easing = FastOutLinearInEasing))
            try {
                MediaPlayer.create(context, R.raw.piece)?.apply {
                    setOnCompletionListener { it.release() }
                    start()
                }
            } catch (_: Exception) { }
            coinAlpha.snapTo(0f)
            boxScale.snapTo(0.96f)
            boxScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
            delay(700)
            try { uri.openUri(Config.DON_URL) } catch (_: Exception) { }
            busy = false
        }
    }

    Column(
        modifier.fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(NavyLight, Navy)))
            .border(BorderStroke(1.5.dp, GoldBrush), RoundedCornerShape(22.dp))
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { give() }
            .padding(vertical = 18.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(tr("Tsedaka du Ohel"), color = GoldBright, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        Text(tr("Touchez la boîte pour donner au Ohel du Rabbi"), color = GoldLight, fontSize = 14.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(10.dp))
        // La boîte en forme du 770, en argent (photo fournie par Moty, recolorée), avec צדקה sur le socle.
        Box(Modifier.size(width = 260.dp, height = 274.dp).scale(boxScale.value)) {
            androidx.compose.foundation.Image(
                painter = androidx.compose.ui.res.painterResource(R.drawable.tsedaka_770),
                contentDescription = "Boîte de tsedaka en forme du 770",
                modifier = Modifier.fillMaxSize()
            )
            Canvas(Modifier.fillMaxSize()) {
                // La pièce qui tombe dans la fente du toit
                if (coinAlpha.value > 0f) {
                    val slotY = size.height * 0.15f
                    val startY = -size.height * 0.12f
                    val cy = startY + (slotY - startY) * coinY.value
                    val r = 15.dp.toPx()
                    val squash = 1f - 0.75f * coinY.value      // la pièce se met de profil en entrant
                    val c = Offset(size.width * 0.485f, cy)
                    drawOval(
                        Brush.radialGradient(listOf(GoldBright, Color(0xFFB8861E)), center = c, radius = r),
                        topLeft = Offset(c.x - r * squash, c.y - r), size = Size(2 * r * squash, 2 * r),
                        alpha = coinAlpha.value
                    )
                    drawOval(
                        GoldDeep, topLeft = Offset(c.x - r * squash, c.y - r), size = Size(2 * r * squash, 2 * r),
                        style = Stroke(1.5.dp.toPx()), alpha = coinAlpha.value
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            tr("Le don se fait sur le site officiel du Ohel (ohelchabad.org)."),
            color = GoldLight.copy(alpha = .75f), fontSize = 12.sp, textAlign = TextAlign.Center
        )
    }
}

// Argent : reflets clairs, gris moyens, ombres.
private val SilverHi = Color(0xFFFAFBFC)
private val SilverLight = Color(0xFFE3E7EB)
private val SilverMid = Color(0xFFB9C0C7)
private val SilverDark = Color(0xFF7D858E)
private val SilverDeep = Color(0xFF4A5058)

/** Dessine une boîte en argent ciselé, en perspective : face avant, côté droit, dessus avec la fente. */
private fun DrawScope.drawPushke(label: androidx.compose.ui.text.TextLayoutResult, ohel: androidx.compose.ui.text.TextLayoutResult) {
    val w = size.width; val h = size.height
    val fx0 = w * 0.12f; val fx1 = w * 0.74f          // face avant
    val fy0 = h * 0.36f; val fy1 = h * 0.92f
    val dx = w * 0.16f; val dy = h * 0.13f            // profondeur
    val cr = androidx.compose.ui.geometry.CornerRadius(10f, 10f)

    // Ombre au sol
    drawOval(
        Brush.radialGradient(listOf(Color.Black.copy(alpha = .5f), Color.Transparent),
            center = Offset((fx0 + fx1 + dx) / 2, fy1 + 6f), radius = w * 0.45f),
        topLeft = Offset(fx0 - 10f, fy1 - 8f), size = Size(fx1 - fx0 + dx + 20f, 28f)
    )
    // Côté droit
    val side = Path().apply {
        moveTo(fx1, fy0); lineTo(fx1 + dx, fy0 - dy); lineTo(fx1 + dx, fy1 - dy); lineTo(fx1, fy1); close()
    }
    drawPath(side, Brush.linearGradient(listOf(SilverDark, SilverDeep, Color(0xFF6B727A)),
        start = Offset(fx1, fy0), end = Offset(fx1 + dx, fy1)))
    // Cannelures verticales sur le côté
    for (k in 1..3) {
        val x = fx1 + dx * k / 4f
        val yTop = fy0 - dy * k / 4f
        drawLine(SilverMid.copy(alpha = .55f), Offset(x, yTop + 8f), Offset(x, yTop + (fy1 - fy0) - 8f), 1.2f)
    }
    // Dessus
    val top = Path().apply {
        moveTo(fx0, fy0); lineTo(fx0 + dx, fy0 - dy); lineTo(fx1 + dx, fy0 - dy); lineTo(fx1, fy0); close()
    }
    drawPath(top, Brush.linearGradient(listOf(SilverHi, SilverLight, SilverMid),
        start = Offset(fx0, fy0 - dy), end = Offset(fx1 + dx, fy0)))
    // Fente, avec un liseré clair
    val sx = (fx0 + fx1 + dx) / 2; val sy = fy0 - dy / 2
    val slot = Path().apply {
        moveTo(sx - w * 0.15f, sy + 3f); lineTo(sx - w * 0.15f + dx * .25f, sy - 4f)
        lineTo(sx + w * 0.15f + dx * .25f, sy - 4f); lineTo(sx + w * 0.15f, sy + 3f); close()
    }
    drawPath(slot, Color(0xFF15181C))
    drawPath(slot, SilverHi, style = Stroke(1.2f))

    // Face avant : argent poli
    drawRoundRect(
        Brush.linearGradient(listOf(SilverHi, SilverMid, SilverLight, SilverDark),
            start = Offset(fx0, fy0), end = Offset(fx1, fy1)),
        topLeft = Offset(fx0, fy0), size = Size(fx1 - fx0, fy1 - fy0), cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
    )
    // Grand reflet
    drawRect(
        Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0f), Color.White.copy(alpha = .55f), Color.White.copy(alpha = 0f)),
            startX = fx0 + (fx1 - fx0) * .05f, endX = fx0 + (fx1 - fx0) * .28f),
        topLeft = Offset(fx0 + (fx1 - fx0) * .05f, fy0), size = Size((fx1 - fx0) * .23f, fy1 - fy0)
    )
    // Moulures en haut et en bas
    for (y in listOf(fy0 + 7f, fy1 - 9f)) {
        drawLine(SilverDeep.copy(alpha = .6f), Offset(fx0 + 4f, y), Offset(fx1 - 4f, y), 1.5f)
        drawLine(SilverHi, Offset(fx0 + 4f, y + 2f), Offset(fx1 - 4f, y + 2f), 1f)
    }
    // Ciselures : petites perles le long des moulures
    val n = 9
    for (i in 0..n) {
        val x = fx0 + 10f + (fx1 - fx0 - 20f) * i / n
        for (y in listOf(fy0 + 14f, fy1 - 16f)) {
            drawCircle(SilverHi, radius = 2.4f, center = Offset(x - .6f, y - .6f))
            drawCircle(SilverDark, radius = 2.4f, center = Offset(x, y), style = Stroke(.8f))
        }
    }
    // Cartouche bleu nuit avec « צדקה » et « OHEL », entouré d'argent
    val m = (fx1 - fx0) * 0.12f
    val px0 = fx0 + m; val px1 = fx1 - m; val py0 = fy0 + (fy1 - fy0) * .40f; val py1 = fy1 - (fy1 - fy0) * .17f
    drawRoundRect(SilverDeep, topLeft = Offset(px0 - 3f, py0 - 3f), size = Size(px1 - px0 + 6f, py1 - py0 + 6f), cornerRadius = cr)
    drawRoundRect(Brush.verticalGradient(listOf(Color(0xFF1C2B3C), Navy), startY = py0, endY = py1),
        topLeft = Offset(px0, py0), size = Size(px1 - px0, py1 - py0), cornerRadius = cr)
    drawRoundRect(SilverHi.copy(alpha = .8f), topLeft = Offset(px0 + 3f, py0 + 3f), size = Size(px1 - px0 - 6f, py1 - py0 - 6f),
        cornerRadius = cr, style = Stroke(1f))
    val totalH = label.size.height + ohel.size.height
    val ty = (py0 + py1 - totalH) / 2
    drawText(label, topLeft = Offset((px0 + px1 - label.size.width) / 2, ty))
    drawText(ohel, topLeft = Offset((px0 + px1 - ohel.size.width) / 2, ty + label.size.height - 4f))
    // Couronne royale (כתר) en or au-dessus du cartouche
    run {
        val cx = (fx0 + fx1) / 2
        val cw = (fx1 - fx0) * 0.42f
        val cb = py0 - 7f                      // base de la couronne
        val ch = (py0 - (fy0 + 22f)) * 0.9f    // hauteur disponible
        val crownPath = Path().apply {
            moveTo(cx - cw / 2, cb)
            lineTo(cx - cw / 2, cb - ch * .55f)
            lineTo(cx - cw / 4, cb - ch * .30f)
            lineTo(cx, cb - ch)
            lineTo(cx + cw / 4, cb - ch * .30f)
            lineTo(cx + cw / 2, cb - ch * .55f)
            lineTo(cx + cw / 2, cb)
            close()
        }
        drawPath(crownPath, Brush.verticalGradient(listOf(GoldBright, Color(0xFFC9982F), GoldDeep), startY = cb - ch, endY = cb))
        drawPath(crownPath, GoldDeep, style = Stroke(1.3f))
        // bandeau et pierres
        drawRect(Brush.verticalGradient(listOf(GoldBright, GoldDeep), startY = cb - 7f, endY = cb),
            topLeft = Offset(cx - cw / 2, cb - 7f), size = Size(cw, 7f))
        drawCircle(Color(0xFF1F5C9E), radius = 3.2f, center = Offset(cx, cb - 3.5f))
        drawCircle(Color(0xFF9E1F2F), radius = 2.6f, center = Offset(cx - cw / 3, cb - 3.5f))
        drawCircle(Color(0xFF9E1F2F), radius = 2.6f, center = Offset(cx + cw / 3, cb - 3.5f))
        for (pt in listOf(Offset(cx, cb - ch), Offset(cx - cw / 2, cb - ch * .55f), Offset(cx + cw / 2, cb - ch * .55f))) {
            drawCircle(SilverHi, radius = 3.4f, center = pt)
            drawCircle(GoldDeep, radius = 3.4f, center = pt, style = Stroke(.8f))
        }
    }
    // Filets d'or le long de la face avant
    drawRoundRect(Gold.copy(alpha = .85f), topLeft = Offset(fx0 + 3f, fy0 + 3f), size = Size(fx1 - fx0 - 6f, fy1 - fy0 - 6f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f), style = Stroke(1.4f))
    // Petits pieds en argent
    for (x in listOf(fx0 + 12f, fx1 - 12f)) {
        drawOval(Brush.verticalGradient(listOf(SilverLight, SilverDeep), startY = fy1, endY = fy1 + 9f),
            topLeft = Offset(x - 9f, fy1 - 2f), size = Size(18f, 11f))
    }
    // Arêtes
    drawLine(SilverHi, Offset(fx0, fy0), Offset(fx1, fy0), 2f)
    drawLine(SilverDeep, Offset(fx1, fy0), Offset(fx1, fy1), 2f)
    drawLine(SilverDark, Offset(fx1, fy0), Offset(fx1 + dx, fy0 - dy), 1.5f)
}
