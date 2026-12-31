package com.iguerot.hakodech.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Petit drapeau : on le touche, la liste des langues s'ouvre. */
@Composable
fun LanguagePicker(textColor: Color = GoldLight, borderColor: Color = Gold.copy(alpha = .7f), showLabel: Boolean = false) {
    val ctx = LocalContext.current
    var open by remember { mutableStateOf(false) }
    Box {
        Box(
            Modifier.clip(RoundedCornerShape(8.dp))
                .border(BorderStroke(1.dp, borderColor), RoundedCornerShape(8.dp))
                .clickable { open = true }
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            val l = Lang.current
            Text(
                if (showLabel) "${l.flag} ${l.label} ▾" else "${l.flag} ${l.code.uppercase()}",
                color = textColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            AppLang.values().forEach { lang ->
                DropdownMenuItem(
                    text = {
                        Text(
                            "${lang.flag}  ${lang.label}",
                            fontWeight = if (lang == Lang.current) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    onClick = { Lang.set(ctx, lang); open = false }
                )
            }
        }
    }
}
