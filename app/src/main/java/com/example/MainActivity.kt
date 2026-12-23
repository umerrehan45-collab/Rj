package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ThemeColorOption
import com.example.data.ThemeModeOption
import com.example.data.VyaparRepository
import com.example.ui.PasscodeLockScreen
import com.example.ui.SplashScreen
import com.example.ui.VyaparAppShell
import com.example.ui.VyaparUiState
import com.example.ui.VyaparViewModel
import com.example.ui.theme.VyaparTheme
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
        enableEdgeToEdge()
        setContent {
            AppContent()
        }
    }
}

@Composable
fun AppContent() {
    val uid = "local_vyapar_user_id"
    key(uid) {
        val viewModel: VyaparViewModel = viewModel(
            key = uid,
            factory = viewModelFactory {
                initializer {
                    val app = checkNotNull(this[APPLICATION_KEY]) {
                        "APPLICATION_KEY missing from CreationExtras"
                    }
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    VyaparViewModel(
                        repository = VyaparRepository(db = db),
                        currentUserId = uid
                    )
                }
            }
        )
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val controls by viewModel.controls.collectAsStateWithLifecycle()
        val settings = (uiState as? VyaparUiState.Success)?.settings

        var showSplash by remember { mutableStateOf(true) }
        var splashProgress by remember { mutableFloatStateOf(0.12f) }
        var minSplashDone by remember { mutableStateOf(false) }

        LaunchedEffect(Unit) {
            val steps = listOf(0.28f, 0.48f, 0.68f, 0.84f, 0.94f)
            steps.forEach { target ->
                delay(320L)
                splashProgress = target
            }
            delay(300L)
            minSplashDone = true
        }

        LaunchedEffect(minSplashDone, uiState) {
            if (minSplashDone && uiState !is VyaparUiState.Loading) {
                splashProgress = 1f
                delay(280L)
                showSplash = false
            }
        }

        val context = androidx.compose.ui.platform.LocalContext.current
        val themeManager = remember { com.example.ui.theme.ThemeManager.getInstance(context) }
        val appTheme = themeManager.current

        VyaparTheme(
            themeColor = settings?.resolvedThemeColor() ?: ThemeColorOption.VYAPAR_RED,
            themeMode = settings?.resolvedThemeMode() ?: ThemeModeOption.LIGHT,
            appTheme = appTheme
        ) {
            val requiresLock = settings != null &&
                settings.passcodeEnabled &&
                settings.passcodePin.isNotBlank() &&
                !controls.isAppUnlocked

            Box(modifier = Modifier.fillMaxSize()) {
                if (requiresLock) {
                    PasscodeLockScreen(
                        businessName = settings.businessName,
                        expectedPin = settings.passcodePin,
                        onUnlocked = { viewModel.unlockApp() }
                    )
                } else {
                    VyaparAppShell(
                        viewModel = viewModel,
                        uiState = uiState,
                        controls = controls
                    )
                }

                AnimatedVisibility(
                    visible = showSplash,
                    exit = fadeOut(animationSpec = tween(durationMillis = 380))
                ) {
                    SplashScreen(progress = splashProgress)
                }
            }
        }
    }
}

