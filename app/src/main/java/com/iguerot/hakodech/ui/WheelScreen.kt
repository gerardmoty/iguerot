package com.iguerot.hakodech.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private const val SPIN_MS = 2800

/** Les douze fils de Yaakov, chefs des tribus d'Israël. */
private val TRIBES = listOf("ראובן", "שמעון", "לוי", "יהודה", "יששכר", "זבולון", "דן", "נפתלי", "גד", "אשר", "יוסף", "בנימין")

@Composable
fun WheelScreen(vm: AppViewModel) {
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val measurer = rememberTextMeasurer()
    val labels = remember(measurer) {
        TRIBES.map { t ->
            measurer.measure(
                AnnotatedString(t),
                style = TextStyle(color = GoldLight, fontSize = 15.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            )
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("La roue des 12 tribus", fontSize = 26.sp, color = Forest, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        Spacer(Modifier.height(6.dp))
        Spacer(Modifier.height(10.dp))
        // La phrase essentielle, mise en valeur dans un cartouche émeraude et or.
        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(ForestBrush)
                .border(BorderStroke(2.dp, GoldBrush), RoundedCornerShape(20.dp))
                .padding(vertical = 18.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("אין עוד מלבדו", color = GoldBright, fontSize = 34.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Text("EIN OD MILVADO", color = GoldLight, fontSize = 13.sp, letterSpacing = 4.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.width(90.dp).height(1.5.dp).background(GoldBrush))
            Spacer(Modifier.height(10.dp))
            Text(
                "Il n'y a rien en dehors de Lui.\nC'est Lui qui dirige tout, même cette roue.",
                color = Color.White, fontSize = 18.sp, fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, lineHeight = 26.sp
            )
        }
        Spacer(Modifier.height(18.dp))

        Box(Modifier.size(320.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(10.dp)) {
                val count = 12
                val sweep = 360f / count
                val r = size.minDimension / 2
                val ri = r * .88f
                // Halo doré
                drawCircle(
                    Brush.radialGradient(
                        0.6f to Gold.copy(alpha = .35f), 1f to Color.Transparent,
                        center = center, radius = r + 14.dp.toPx()
                    ),
                    radius = r + 14.dp.toPx()
                )
                rotate(rotation.value, pivot = center) {
                    // Anneau d'or
                    drawCircle(
                        Brush.sweepGradient(
                            listOf(Color(0xFFA97C1F), GoldBright, Color(0xFFC9982F), GoldBright, Color(0xFFA97C1F), GoldBright, Color(0xFFA97C1F)),
                            center = center
                        ),
                        radius = r
                    )
                    // Parts émeraude
                    val segA = Brush.radialGradient(0.25f to EmeraldLight, 1f to Forest, center = center, radius = ri)
                    val segB = Brush.radialGradient(0.25f to Color(0xFF1D5543), 1f to ForestDark, center = center, radius = ri)
                    for (i in 0 until count) {
                        drawArc(
                            if (i % 2 == 0) segA else segB, i * sweep, sweep, useCenter = true,
                            topLeft = Offset(center.x - ri, center.y - ri), size = Size(ri * 2, ri * 2)
                        )
                    }
                    for (i in 0 until count) {
                        val a = Math.toRadians((i * sweep).toDouble())
                        val ca = cos(a).toFloat(); val sa = sin(a).toFloat()
                        drawLine(
                            GoldBrush, Offset(center.x + r * .27f * ca, center.y + r * .27f * sa),
                            Offset(center.x + ri * ca, center.y + ri * sa), strokeWidth = 2.dp.toPx()
                        )
                        val label = labels[i]
                        rotate(i * sweep + sweep / 2 + 90f, pivot = center) {
                            drawText(
                                label,
                                topLeft = Offset(center.x - label.size.width / 2f, center.y - r * .60f - label.size.height / 2f)
                            )
                        }
                    }
                    drawCircle(GoldDeep, radius = ri, style = Stroke(width = 1.5.dp.toPx()))
                    // Perles de l'anneau
                    for (k in 0 until 24) {
                        val a = Math.toRadians((k * 15 + 7.5))
                        val pr = r * .94f
                        val p = Offset(center.x + pr * cos(a).toFloat(), center.y + pr * sin(a).toFloat())
                        drawCircle(if (k % 2 == 0) Color(0xFFFFF8E1) else GoldDeep, radius = 3.dp.toPx(), center = p)
                        drawCircle(GoldDeep, radius = 3.dp.toPx(), center = p, style = Stroke(width = .6.dp.toPx()))
                    }
                }
                // Médaillon central (fixe)
                val hub = r * .27f
                drawCircle(Brush.radialGradient(listOf(Emerald, ForestDark), center = center, radius = hub), radius = hub)
                drawCircle(GoldBrush, radius = hub, style = Stroke(width = 5.dp.toPx()))
                drawCircle(Gold.copy(alpha = .7f), radius = hub - 6.dp.toPx(), style = Stroke(width = .8.dp.toPx()))
                // Index doré en haut
                val top = center.y - r
                val tri = Path().apply {
                    moveTo(center.x - 13.dp.toPx(), top - 8.dp.toPx())
                    lineTo(center.x + 13.dp.toPx(), top - 8.dp.toPx())
                    lineTo(center.x, top + 20.dp.toPx())
                    close()
                }
                drawPath(tri, GoldBrush)
                drawPath(tri, GoldDeep, style = Stroke(width = 1.2.dp.toPx()))
                drawCircle(GoldBrush, radius = 6.dp.toPx(), center = Offset(center.x, top - 8.dp.toPx()))
                drawCircle(GoldDeep, radius = 6.dp.toPx(), center = Offset(center.x, top - 8.dp.toPx()), style = Stroke(width = 1.dp.toPx()))
            }
            Text("יעקב", color = GoldBright, fontWeight = FontWeight.Bold, fontSize = 24.sp, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)
        }

        Spacer(Modifier.height(18.dp))
        Button(
            enabled = !vm.spinning,
            onClick = {
                vm.spin(SPIN_MS.toLong())
                scope.launch {
                    rotation.animateTo(
                        rotation.value + 1800f + Random.nextInt(0, 360),
                        tween(SPIN_MS, easing = CubicBezierEasing(0.15f, 0.6f, 0.25f, 1f))
                    )
                    // Si la connexion est lente, la roue continue de tourner doucement.
                    while (vm.spinning) rotation.animateTo(rotation.value + 90f, tween(500, easing = LinearEasing))
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = GoldBright, disabledContainerColor = Emerald, disabledContentColor = GoldLight),
            border = BorderStroke(1.5.dp, GoldBrush),
            shape = RoundedCornerShape(28.dp),
            modifier = Modifier.fillMaxWidth(.85f).height(56.dp)
        ) {
            Text(if (vm.spinning) "La roue tourne…" else "Faire tourner la roue", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif)
        }

        Spacer(Modifier.height(16.dp))
        vm.wheelError?.let { Text(it, color = Color(0xFF9E3D32), textAlign = TextAlign.Center) }
        val l = vm.wheelLetter
        if (l != null && !vm.spinning) {
            Text("La lettre désignée :", color = GoldDeep, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, fontSize = 17.sp)
            Spacer(Modifier.height(8.dp))
            LetterCard(l, emptyList()) { vm.open(l) }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Chaque tour de roue désigne une lettre précise, avec son numéro, sa date et son texte intégral. " +
                "Sans connexion, la roue choisit parmi les lettres déjà enregistrées sur le téléphone.",
            color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center
        )
    }
}
