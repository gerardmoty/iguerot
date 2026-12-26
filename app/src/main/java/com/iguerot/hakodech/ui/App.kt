package com.iguerot.hakodech.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.IconButton
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private data class Tab(val label: String, val icon: ImageVector)

private val TABS = listOf(
    Tab("Recherche", Icons.Default.Search),
    Tab("Compteur", Icons.Default.Pin),
    Tab("Favoris", Icons.Default.Favorite),
    Tab("Historique", Icons.Default.History),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IguerotApp(vm: AppViewModel) {
    if (!vm.settings.registered) {
        WelcomeScreen { name, email, consent -> vm.register(name, email, consent) }
        return
    }
    val open = vm.openLetter
    val settingsOpen = vm.showSettings && open == null
    val ohel = vm.showOhel && open == null && !settingsOpen
    BackHandler(enabled = open == null && !ohel && !settingsOpen && vm.tab != 0) { vm.tab = 0 }
    BackHandler(enabled = ohel) { vm.showOhel = false }
    BackHandler(enabled = settingsOpen) { vm.showSettings = false }
    BackHandler(enabled = open != null) { vm.closeLetter() }

    LaunchedEffect(vm.tab) { if (vm.tab >= 2) vm.loadLists() }

    Scaffold(
        containerColor = Cream,
        topBar = {
          Column(Modifier.background(Navy)) {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("אגרות קודש", color = GoldBright, fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.width(34.dp).height(1.dp).background(Gold.copy(alpha = .8f)))
                            Text(
                                "  IGUEROT HAKODECH  ", color = GoldLight, fontSize = 12.sp,
                                fontFamily = FontFamily.Serif, letterSpacing = 4.sp
                            )
                            Box(Modifier.width(34.dp).height(1.dp).background(Gold.copy(alpha = .8f)))
                        }
                    }
                },
                navigationIcon = {
                    val ctx = androidx.compose.ui.platform.LocalContext.current
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 10.dp)) {
                        IconButton(onClick = { if (open != null) vm.closeLetter(); vm.showSettings = true }) {
                            Icon(Icons.Default.Settings, contentDescription = tr("Réglages"), tint = Gold)
                        }
                        // Drapeau : touche pour passer en anglais (ou revenir en français)
                        Box(
                            Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                .border(androidx.compose.foundation.BorderStroke(1.dp, Gold.copy(alpha = .7f)), androidx.compose.foundation.shape.RoundedCornerShape(8.dp))
                                .clickable { Lang.toggle(ctx) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(if (Lang.english) "🇫🇷 FR" else "🇬🇧 EN", color = GoldLight, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                },
                actions = {
                    Text("בס״ד", color = Gold, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(end = 14.dp))
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
          }
        },
        bottomBar = {
          Column {
            NavigationBar(containerColor = Navy) {
                TABS.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = vm.tab == i && open == null && !ohel && !settingsOpen,
                        onClick = { if (open != null) vm.closeLetter(); vm.showOhel = false; vm.showSettings = false; vm.tab = i },
                        icon = { Icon(t.icon, contentDescription = tr(t.label)) },
                        label = { Text(tr(t.label), fontSize = 13.sp, fontWeight = FontWeight.Medium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = GoldBright, selectedTextColor = GoldBright,
                            indicatorColor = Forest, unselectedIconColor = Gold,
                            unselectedTextColor = GoldLight
                        )
                    )
                }
            }
          }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (open != null) {
                LetterScreen(
                    letter = open,
                    highlightTerms = vm.openHighlight,
                    isFavorite = vm.openIsFavorite,
                    onToggleFavorite = vm::toggleFavorite,
                    onBack = vm::closeLetter,
                    settings = vm.settings,
                    speaker = vm.speaker,
                )
            } else if (settingsOpen) {
                SettingsScreen(
                    settings = vm.settings,
                    onAlertsChanged = { vm.setAlerts(it) },
                    onEditProfile = { n, e, c -> vm.register(n, e, c) },
                    onBack = { vm.showSettings = false },
                    voice = vm.speaker
                )
            } else if (ohel) {
                OhelScreen(onBack = { vm.showOhel = false }, onDonate = { vm.showOhel = false; vm.tab = 0; vm.goToTsedaka = true })
            } else when (vm.tab) {
                0 -> SearchScreen(vm)
                1 -> WheelScreen(vm)
                2 -> FavoritesScreen(vm)
                else -> HistoryScreen(vm)
            }
        }
    }
}
