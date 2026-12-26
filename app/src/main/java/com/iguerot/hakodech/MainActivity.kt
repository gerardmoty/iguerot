package com.iguerot.hakodech

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.iguerot.hakodech.ui.AppViewModel
import com.iguerot.hakodech.ui.IguerotApp
import com.iguerot.hakodech.ui.IguerotTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.iguerot.hakodech.ui.Lang.init(this)
        enableEdgeToEdge()
        setContent {
            IguerotTheme {
                val vm: AppViewModel = viewModel()
                IguerotApp(vm)
            }
        }
    }
}
