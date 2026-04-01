package com.example.todolist.domain.usecase

import com.example.todolist.domain.model.TodoItem
import com.example.todolist.domain.repository.TodoRepository

class AddTodoUseCase(private val repository: TodoRepository) {
    suspend operator fun invoke(title: String, description: String): TodoItem {
        val newTodo = TodoItem(
            id = 0,
            title = title,
            description = description,
            isCompleted = false
        )
        return repository.insertTodo(newTodo)
    }
}