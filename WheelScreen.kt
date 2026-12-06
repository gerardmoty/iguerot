package com.iguerot.hakodech.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
        TRIBES.mapIndexed { i, t ->
            measurer.measure(
                AnnotatedString(t),
                style = TextStyle(color = if (i % 2 == 0) Gold else Forest, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            )
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("La roue des 12 tribus", fontSize = 24.sp, color = Forest, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            "Le hasard choisit une lettre parmi toute la collection.",
            color = Muted, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))

        Box(Modifier.size(300.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(6.dp)) {
                val count = 12
                val sweep = 360f / count
                val r = size.minDimension / 2
                rotate(rotation.value, pivot = center) {
                    for (i in 0 until count) {
                        drawArc(if (i % 2 == 0) Forest else GoldLight, i * sweep, sweep, useCenter = true)
                    }
                    for (i in 0 until count) {
                        val a = Math.toRadians((i * sweep).toDouble())
                        drawLine(Gold, center, Offset(center.x + r * cos(a).toFloat(), center.y + r * sin(a).toFloat()), strokeWidth = 2f)
                        // Nom de la tribu, écrit au milieu de sa part, lisible depuis le bord.
                        val label = labels[i]
                        rotate(i * sweep + sweep / 2 + 90f, pivot = center) {
                            drawText(
                                label,
                                topLeft = Offset(
                                    center.x - label.size.width / 2f,
                                    center.y - r * .68f - label.size.height / 2f
                                )
                            )
                        }
                    }
                }
                drawCircle(Gold, radius = r, style = Stroke(width = 8f))
                drawCircle(Color.White, radius = r * .27f)
                drawCircle(Gold, radius = r * .27f, style = Stroke(width = 4f))
            }
            Text("יעקב", color = Forest, fontWeight = FontWeight.Bold, fontSize = 24.sp, textAlign = TextAlign.Center)
            Text("▼", Modifier.align(Alignment.TopCenter).offset(y = (-10).dp), color = Color(0xFF9E3D32), fontSize = 26.sp)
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
            colors = ButtonDefaults.buttonColors(containerColor = Forest, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth(.85f).height(54.dp)
        ) {
            Icon(Icons.Default.Casino, null, tint = Gold)
            Spacer(Modifier.width(8.dp))
            Text(if (vm.spinning) "La roue tourne…" else "Faire tourner la roue", fontSize = 16.sp)
        }

        Spacer(Modifier.height(16.dp))
        vm.wheelError?.let { Text(it, color = Color(0xFF9E3D32), textAlign = TextAlign.Center) }
        val l = vm.wheelLetter
        if (l != null && !vm.spinning) {
            Text("La roue a choisi :", color = GoldDeep, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            LetterCard(l, emptyList()) { vm.open(l) }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Chaque tirage désigne une lettre précise (numéro, date et texte intégral), tirée uniformément " +
                "parmi les lettres numérotées du sommaire Koulam. Sans connexion, le tirage se fait parmi les lettres déjà enregistrées.",
            color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center
        )
    }
}
