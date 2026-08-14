package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.UserRole
import com.example.ui.auth.AuthScreen
import com.example.ui.faculty.FacultyMainContainer
import com.example.ui.student.StudentMainContainer
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
  private val viewModel: MainViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      MyApplicationTheme {
        CampusSubmitApp(viewModel = viewModel)
      }
    }
  }
}

@Composable
fun CampusSubmitApp(
  viewModel: MainViewModel,
  modifier: Modifier = Modifier
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  Surface(modifier = modifier.fillMaxSize()) {
    Crossfade(
      targetState = state.currentUser,
      label = "AuthAndRoleTransition"
    ) { user ->
      when {
        user == null -> {
          AuthScreen(
            viewModel = viewModel,
            isLoading = state.isLoading,
            selectedRole = state.selectedRoleForLogin
          )
        }
        user.role == UserRole.STUDENT -> {
          StudentMainContainer(
            state = state,
            viewModel = viewModel
          )
        }
        user.role == UserRole.FACULTY -> {
          FacultyMainContainer(
            state = state,
            viewModel = viewModel
          )
        }
      }
    }
  }
}

