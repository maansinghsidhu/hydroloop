package com.northfield.hydroloop

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.hydroloop.ui.HydroLoopDeckScreen
import com.northfield.hydroloop.ui.HydroLoopViewModel
import com.northfield.hydroloop.ui.theme.HydroLoopTheme

class MainActivity : ComponentActivity() {

    private val viewModel: HydroLoopViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            var consumedShortcutAction by rememberSaveable { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                if (!consumedShortcutAction) {
                    consumedShortcutAction = true
                    viewModel.handleShortcutAction(intent?.action)
                }
            }

            HydroLoopTheme(useDynamicColor = state.preferences.useDynamicColor) {
                HydroLoopDeckScreen(
                    viewModel = viewModel,
                    onShareText = { text, subject ->
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, subject)
                            putExtra(Intent.EXTRA_TEXT, text)
                        }
                        startActivity(Intent.createChooser(shareIntent, subject))
                    },
                    onShareFile = { uri, mimeType, title ->
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = mimeType
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        startActivity(Intent.createChooser(shareIntent, title))
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleShortcutAction(intent.action)
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }
}
