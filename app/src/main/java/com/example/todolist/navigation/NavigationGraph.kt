package com.example.todolist.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.todolist.presentation.ui.screen.AddEditTodoScreen
import com.example.todolist.presentation.ui.screen.TodoDetailScreen
import com.example.todolist.presentation.ui.screen.TodoListScreen
import com.example.todolist.presentation.viewmodel.TodoViewModel

sealed class Screen(val route: String) {
    object List : Screen("list")
    object Detail : Screen("detail/{todoId}") {
        fun passId(id: Int) = "detail/$id"
    }
    object AddEdit : Screen("add_edit/{todoId}") {
        fun passId(id: Int?) = if (id == null) "add_edit/-1" else "add_edit/$id"
    }
}

@Composable
fun SetupNavigation(navController: NavHostController, viewModel: TodoViewModel) {
    NavHost(
        navController = navController,
        startDestination = Screen.List.route
    ) {
        composable(Screen.List.route) {
            TodoListScreen(
                onTodoClick = { id ->
                    if (id == -1) {
                        navController.navigate(Screen.AddEdit.passId(null))
                    } else {
                        viewModel.selectTodo(id)
                        navController.navigate(Screen.Detail.passId(id))
                    }
                },
                viewModel = viewModel
            )
        }
        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("todoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val todoId = backStackEntry.arguments?.getInt("todoId") ?: return@composable
            val todo by viewModel.selectedTodo.collectAsState()
            if (todo != null && todo?.id?.toInt() == todoId) {
                TodoDetailScreen(
                    todo = todo!!,
                    onBackClick = { navController.popBackStack() },
                    onEditClick = {
                        navController.navigate(Screen.AddEdit.passId(todoId))
                    },
                    onDeleteClick = {
                        viewModel.deleteTodo(todo!!)
                        navController.popBackStack()
                    },
                    viewModel = viewModel
                )
            }
        }
        composable(
            route = Screen.AddEdit.route,
            arguments = listOf(navArgument("todoId") { type = NavType.IntType })
        ) { backStackEntry ->
            val todoId = backStackEntry.arguments?.getInt("todoId") ?: -1
            val todo = if (todoId != -1) {
                val todoFlow = viewModel.selectedTodo.collectAsState()
                todoFlow.value?.takeIf { it.id.toInt() == todoId }
            } else null

            AddEditTodoScreen(
                todo = todo,
                onSave = { navController.popBackStack() },
                onCancel = { navController.popBackStack() },
                viewModel = viewModel
            )
        }
    }
}

@Composable
fun rememberTodoNavController() = rememberNavController()