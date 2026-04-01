package com.example.todolist.domain.model

data class TodoItem(
    val id: Long = 0L,
    val title: String,
    val description: String,
    val isCompleted: Boolean = false
)