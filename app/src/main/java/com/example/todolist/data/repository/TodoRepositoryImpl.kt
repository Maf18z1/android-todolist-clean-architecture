package com.example.todolist.data.repository

import android.content.Context
import com.example.todolist.data.local.TodoJsonDataSource
import com.example.todolist.data.local.database.TodoDatabase
import com.example.todolist.data.local.entity.TodoItemEntity
import com.example.todolist.domain.model.TodoItem
import com.example.todolist.domain.repository.TodoRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class TodoRepositoryImpl(context: Context) : TodoRepository {
    private val database = TodoDatabase.getInstance(context)
    private val dao = database.todoDao()
    private val jsonDataSource = TodoJsonDataSource(context)

    init {
        CoroutineScope(Dispatchers.IO).launch {
            ensureInitialDataLoaded()
        }
    }

    private suspend fun ensureInitialDataLoaded() {
        val currentTodos = dao.getAllTodos().first()
        if (currentTodos.isEmpty()) {
            val dtos = jsonDataSource.getTodos()
            dtos.forEach { dto ->
                dao.insertTodo(
                    TodoItemEntity(
                        title = dto.title,
                        description = dto.description,
                        isCompleted = dto.isCompleted
                    )
                )
            }
        }
    }

    override fun getAllTodos(): Flow<List<TodoItem>> {
        return dao.getAllTodos()
            .map { entities ->
                entities.map { entity ->
                    TodoItem(
                        id = entity.id,
                        title = entity.title,
                        description = entity.description,
                        isCompleted = entity.isCompleted
                    )
                }
            }
    }

    override suspend fun getTodoById(id: Long): TodoItem? {
        return dao.getTodoById(id)?.let { entity ->
            TodoItem(
                id = entity.id,
                title = entity.title,
                description = entity.description,
                isCompleted = entity.isCompleted
            )
        }
    }

    override suspend fun insertTodo(todo: TodoItem): TodoItem {
        val entity = TodoItemEntity(
            title = todo.title,
            description = todo.description,
            isCompleted = todo.isCompleted
        )
        val id = dao.insertTodo(entity)
        return todo.copy(id = id)
    }

    override suspend fun updateTodo(todo: TodoItem) {
        val entity = TodoItemEntity(
            id = todo.id,
            title = todo.title,
            description = todo.description,
            isCompleted = todo.isCompleted
        )
        dao.updateTodo(entity)
    }

    override suspend fun deleteTodo(todo: TodoItem) {
        val entity = TodoItemEntity(
            id = todo.id,
            title = todo.title,
            description = todo.description,
            isCompleted = todo.isCompleted
        )
        dao.deleteTodo(entity)
    }

    override suspend fun toggleTodo(id: Long) {
        val entity = dao.getTodoById(id) ?: return
        val updated = entity.copy(isCompleted = !entity.isCompleted)
        dao.updateTodo(updated)
    }
}