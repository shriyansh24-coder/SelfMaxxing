
package com.selfmaxxing.app.data.local

import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val taskDao: TaskDao
) {

    // Continuously observe all tasks
    val allTasks: Flow<List<TaskEntity>> =
        taskDao.observeAllTasks()

    // Add a new task
    suspend fun addTask(
        title: String,
        subtitle: String = "Personal task"
    ) {
        val cleanTitle = title.trim()

        if (cleanTitle.isNotEmpty()) {
            taskDao.insertTask(
                TaskEntity(
                    title = cleanTitle,
                    subtitle = subtitle.trim().ifEmpty {
                        "Personal task"
                    }
                )
            )
        }
    }

    // Update an existing task
    suspend fun updateTask(task: TaskEntity) {
        taskDao.updateTask(task)
    }

    // Toggle task completion
    suspend fun toggleTask(task: TaskEntity) {
        taskDao.updateTask(
            task.copy(
                isCompleted = !task.isCompleted
            )
        )
    }

    // Delete a task
    suspend fun deleteTask(task: TaskEntity) {
        taskDao.deleteTask(task)
    }

    // Get total number of tasks
    suspend fun getTaskCount(): Int {
        return taskDao.getTaskCount()
    }
}
