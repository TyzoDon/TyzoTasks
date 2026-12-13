package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.authStateFlow
import com.example.auth.signOut
import com.example.data.TaskNoteRepository
import com.example.data.ThemePreferencesRepository
import com.example.model.ThemeMode
import com.example.ui.components.AuthScreen
import com.example.ui.screens.TasksHomeScreen
import com.example.ui.theme.TyzoTasksTheme
import com.example.ui.viewmodel.TyzoTasksViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent { AppContent() }
  }
}

@Composable
fun AppContent() {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val prefsRepo = remember(context) { ThemePreferencesRepository(context) }
  val credentialManager = remember(context) { CredentialManager.create(context) }

  val themeMode by prefsRepo.themeMode.collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
  val isGridLayout by prefsRepo.isGridLayout.collectAsStateWithLifecycle(initialValue = false)
  val systemDark = isSystemInDarkTheme()

  val currentIsDark =
    when (themeMode) {
      ThemeMode.SYSTEM -> systemDark
      ThemeMode.LIGHT -> false
      ThemeMode.DARK -> true
    }

  val toggleLightDark: () -> Unit = {
    val nextMode = if (currentIsDark) ThemeMode.LIGHT else ThemeMode.DARK
    scope.launch { prefsRepo.setThemeMode(nextMode) }
  }

  val currentUser by
    Firebase.auth.authStateFlow().collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

  TyzoTasksTheme(themeMode = themeMode) {
    val user = currentUser
    if (user == null) {
      AuthScreen(
        onAuthSuccess = { /* AuthStateListener drives composition reactively */ },
        onToggleLightDark = toggleLightDark,
      )
    } else {
      val uid = user.uid
      key(uid) {
        val tasksViewModel: TyzoTasksViewModel =
          viewModel(
            key = uid,
            factory =
              viewModelFactory {
                initializer {
                  val app =
                    checkNotNull(this[APPLICATION_KEY]) {
                      "APPLICATION_KEY missing from CreationExtras"
                    }
                  val databaseId = app.getString(R.string.firestore_database_id)
                  val db = FirebaseFirestore.getInstance(databaseId)
                  TyzoTasksViewModel(
                    repository = TaskNoteRepository(db),
                    currentUserId = uid,
                  )
                }
              },
          )

        TasksHomeScreen(
          viewModel = tasksViewModel,
          userName = user.displayName,
          userEmail = user.email,
          themeMode = themeMode,
          isGridLayout = isGridLayout,
          onSelectThemeMode = { mode -> scope.launch { prefsRepo.setThemeMode(mode) } },
          onToggleLightDark = toggleLightDark,
          onToggleLayout = { grid -> scope.launch { prefsRepo.setGridLayout(grid) } },
          onSignOut = {
            signOut(
              credentialManager = credentialManager,
              scope = scope,
            )
          },
        )
      }
    }
  }
}
