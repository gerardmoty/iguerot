package com.iguerot.hakodech.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.iguerot.hakodech.data.LetterRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/** Durée minimale du défilement des numéros. */
private const val SPIN_MS = 3200L

/**
 * Le compteur : les numéros des lettres défilent au hasard, ralentissent,
 * puis s'arrêtent sur la lettre réellement tirée dans la collection.
 */
@Composable
fun WheelScreen(vm: AppViewModel) {
    val max = LetterRepository.ANNOUNCED_LETTERS
    var shown by remember { mutableIntStateOf(vm.wheelLetter?.number ?: 0) }
    val pop = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    // Quand la lettre arrive, le compteur se pose sur son numéro avec un petit rebond.
    LaunchedEffect(vm.spinning, vm.wheelLetter) {
        val l = vm.wheelLetter
        if (!vm.spinning && l != null) {
            shown = l.number
            pop.snapTo(1.18f)
            pop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }

    fun launchCounter() {
        if (vm.spinning) return
        vm.spin(SPIN_MS)
        scope.launch {
            val start = System.currentTimeMillis()
            // Rapide au début, puis de plus en plus lent.
            while (vm.spinning) {
                val t = ((System.currentTimeMillis() - start).toFloat() / SPIN_MS).coerceIn(0f, 1f)
                shown = Random.nextInt(1, max + 1)
                delay((30 + 230 * t * t).toLong())
            }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Cream).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // Le même bandeau que l'accueil.
      HomeHero(onOhel = { vm.showOhel = true })
      Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(tr("Le compteur des lettres"), fontSize = 28.sp, color = ForestDark, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        Text(
            tr("Touchez le compteur : il choisit une lettre parmi les ${fmt(max)}.", "Tap the counter: it chooses a letter among the ${fmt(max)}."),
            color = Muted, fontSize = 15.sp, textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(18.dp))

        // Le compteur lui-même : un grand cadran noir et or.
        val digits = if (shown == 0) "????" else shown.toString().padStart(4, '0')
        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(Brush.verticalGradient(listOf(NavyLight, Navy)))
                .border(BorderStroke(2.dp, GoldBrush), RoundedCornerShape(26.dp))
                .clickable(enabled = !vm.spinning) { launchCounter() }
                .padding(vertical = 26.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(tr("LETTRE N°"), color = GoldLight, fontSize = 13.sp, letterSpacing = 5.sp, fontFamily = FontFamily.Serif)
            Spacer(Modifier.height(14.dp))
            Row(
                Modifier.scale(pop.value),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                digits.forEach { c ->
                    Box(
                        Modifier.width(62.dp).height(88.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Brush.verticalGradient(listOf(Color(0xFF1C2A38), Color(0xFF070E15))))
                            .border(BorderStroke(1.2.dp, Gold.copy(alpha = .7f)), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(c.toString(), color = GoldBright, fontSize = 50.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                        // Fine ligne au milieu, comme un compteur à volets.
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.Black.copy(alpha = .45f)))
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Box(
                Modifier.clip(RoundedCornerShape(18.dp))
                    .background(if (vm.spinning) Brush.linearGradient(listOf(GoldDeep, GoldDeep)) else GoldBrush)
                    .padding(horizontal = 26.dp, vertical = 12.dp)
            ) {
                Text(
                    if (vm.spinning) tr("Les lettres défilent…") else tr("Lancer le compteur"),
                    color = Navy, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif
                )
            }
        }

        Spacer(Modifier.height(18.dp))
        // Ein Od Milvado, bien en évidence.
        Column(
            Modifier.fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(ForestBrush)
                .border(BorderStroke(1.5.dp, GoldBrush), RoundedCornerShape(20.dp))
                .padding(vertical = 16.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("אין עוד מלבדו", color = GoldBright, fontSize = 32.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            Text("EIN OD MILVADO", color = GoldLight, fontSize = 13.sp, letterSpacing = 4.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(
                "Il n'y a rien en dehors de Lui.\nC'est Lui qui dirige tout, même ce compteur.",
                color = Color.White, fontSize = 17.sp, fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, lineHeight = 25.sp
            )
        }

        Spacer(Modifier.height(16.dp))
        vm.wheelError?.let { Text(it, color = Color(0xFF9E3D32), textAlign = TextAlign.Center) }
        val l = vm.wheelLetter
        if (l != null && !vm.spinning) {
            // La lettre tirée : numéro, date, référence.
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFFFFDF8))
                    .border(BorderStroke(1.5.dp, GoldBrush), RoundedCornerShape(20.dp))
                    .clickable { vm.open(l) }
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    l.title, color = ForestDark, fontSize = 26.sp,
                    fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center
                )
                if (l.date.isNotBlank()) {
                    Text(l.date, color = GoldDeep, fontSize = 17.sp, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(10.dp))
                Box(Modifier.width(120.dp).height(1.5.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Gold, Color.Transparent))))
                Spacer(Modifier.height(10.dp))
                Text(tr("RÉFÉRENCE"), color = GoldDeep, fontSize = 12.sp, letterSpacing = 3.sp, fontWeight = FontWeight.Bold)
                Text(l.reference, color = Ink, fontSize = 15.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(16.dp)).background(Forest)
                        .border(BorderStroke(1.dp, GoldBrush), RoundedCornerShape(16.dp))
                        .padding(horizontal = 22.dp, vertical = 10.dp)
                ) {
                    Text(tr("Lire la lettre"), color = GoldBright, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(
            tr("Le compteur s'arrête sur une vraie lettre, avec son numéro, sa date et son texte intégral. " +
                "Sans connexion, il choisit parmi les lettres déjà enregistrées sur le téléphone."),
            color = Muted, fontSize = 12.sp, textAlign = TextAlign.Center
        )
    }
  }
}
