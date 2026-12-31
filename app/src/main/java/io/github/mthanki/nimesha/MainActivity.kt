package io.github.mthanki.nimesha

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.mthanki.nimesha.ui.MainViewModel
import io.github.mthanki.nimesha.ui.NimeshaRoot
import io.github.mthanki.nimesha.ui.theme.NimeshaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: MainViewModel = viewModel()
            val prefs by vm.prefs.collectAsState()
            NimeshaTheme(
                themeMode = prefs.themeMode,
                redNightMode = prefs.redNightMode
            ) {
                NimeshaRoot(viewModel = vm)
            }
        }
    }
}
