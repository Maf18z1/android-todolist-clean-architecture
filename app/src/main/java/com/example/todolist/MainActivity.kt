package com.example.todolist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.todolist.data.preferences.UserPreferencesRepository
import com.example.todolist.data.repository.TodoRepositoryImpl
import com.example.todolist.domain.usecase.*
import com.example.todolist.navigation.SetupNavigation
import com.example.todolist.navigation.rememberTodoNavController
import com.example.todolist.presentation.viewmodel.TodoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val repository = TodoRepositoryImpl(this)
        val userPreferencesRepo = UserPreferencesRepository(this)

        val getTodosUseCase = GetTodosUseCase(repository)
        val getTodoByIdUseCase = GetTodoByIdUseCase(repository)
        val addTodoUseCase = AddTodoUseCase(repository)
        val updateTodoUseCase = UpdateTodoUseCase(repository)
        val deleteTodoUseCase = DeleteTodoUseCase(repository)
        val toggleTodoUseCase = ToggleTodoUseCase(repository)

        val viewModel = TodoViewModel(
            getTodosUseCase,
            getTodoByIdUseCase,
            addTodoUseCase,
            updateTodoUseCase,
            deleteTodoUseCase,
            toggleTodoUseCase,
            userPreferencesRepo
        )

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberTodoNavController()
                    SetupNavigation(navController, viewModel)
                }
            }
        }
    }
}