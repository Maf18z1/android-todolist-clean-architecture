package com.example.todolist.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.todolist.data.preferences.UserPreferencesRepository
import com.example.todolist.domain.model.TodoItem
import com.example.todolist.domain.usecase.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TodoViewModel(
    private val getTodosUseCase: GetTodosUseCase,
    private val getTodoByIdUseCase: GetTodoByIdUseCase,
    private val addTodoUseCase: AddTodoUseCase,
    private val updateTodoUseCase: UpdateTodoUseCase,
    private val deleteTodoUseCase: DeleteTodoUseCase,
    private val toggleTodoUseCase: ToggleTodoUseCase,
    private val userPreferencesRepo: UserPreferencesRepository
) : ViewModel() {

    val todos: StateFlow<List<TodoItem>> = getTodosUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val isColorEnabled: StateFlow<Boolean> = userPreferencesRepo.isColorEnabled

    private val _selectedTodoId = MutableStateFlow<Int?>(null)
    val selectedTodo: StateFlow<TodoItem?> = _selectedTodoId.flatMapLatest { id ->
        if (id != null) {
            flow<TodoItem?> { emit(getTodoByIdUseCase(id.toLong())) }
        } else {
            flowOf(null)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun selectTodo(id: Int) {
        _selectedTodoId.value = id
    }

    fun clearSelectedTodo() {
        _selectedTodoId.value = null
    }

    fun addTodo(title: String, description: String) {
        viewModelScope.launch {
            addTodoUseCase(title, description)
        }
    }

    fun updateTodo(todo: TodoItem) {
        viewModelScope.launch {
            updateTodoUseCase(todo)
        }
    }

    fun deleteTodo(todo: TodoItem) {
        viewModelScope.launch {
            deleteTodoUseCase(todo)
            if (_selectedTodoId.value == todo.id.toInt()) {
                clearSelectedTodo()
            }
        }
    }

    fun toggleTodo(id: Int) {
        viewModelScope.launch {
            toggleTodoUseCase(id.toLong())
        }
    }

    fun setColorEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferencesRepo.setColorEnabled(enabled)
        }
    }
}