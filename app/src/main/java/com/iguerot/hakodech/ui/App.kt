package com.iguerot.hakodech.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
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
    Tab("Roue", Icons.Default.Casino),
    Tab("Favoris", Icons.Default.Favorite),
    Tab("Historique", Icons.Default.History),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IguerotApp(vm: AppViewModel) {
    val open = vm.openLetter
    val ohel = vm.showOhel && open == null
    BackHandler(enabled = open == null && !ohel && vm.tab != 0) { vm.tab = 0 }
    BackHandler(enabled = ohel) { vm.showOhel = false }
    BackHandler(enabled = open != null) { vm.closeLetter() }

    LaunchedEffect(vm.tab) { if (vm.tab >= 2) vm.loadLists() }

    Scaffold(
        containerColor = Cream,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("אגרות קודש", color = Gold, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("IGUEROT HAKODECH", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Forest)
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                TABS.forEachIndexed { i, t ->
                    NavigationBarItem(
                        selected = vm.tab == i && open == null && !ohel,
                        onClick = { if (open != null) vm.closeLetter(); vm.showOhel = false; vm.tab = i },
                        icon = { Icon(t.icon, contentDescription = t.label) },
                        label = { Text(t.label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Forest, selectedTextColor = Forest,
                            indicatorColor = GoldLight, unselectedIconColor = Muted, unselectedTextColor = Muted
                        )
                    )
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
                )
            } else if (ohel) {
                OhelScreen(onBack = { vm.showOhel = false })
            } else when (vm.tab) {
                0 -> SearchScreen(vm)
                1 -> WheelScreen(vm)
                2 -> FavoritesScreen(vm)
                else -> HistoryScreen(vm)
            }
        }
    }
}
