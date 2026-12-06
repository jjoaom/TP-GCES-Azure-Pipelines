package br.puc.gces.taskapi.web.dto

import br.puc.gces.taskapi.domain.Task

data class CreateTaskRequest(val title: String? = null)

data class TaskResponse(
    val id: String,
    val title: String,
    val completed: Boolean,
    val createdAt: String,
)

fun Task.toResponse(): TaskResponse = TaskResponse(
    id = id,
    title = title,
    completed = completed,
    createdAt = createdAt,
)

data class ErrorResponse(val error: String)

data class HealthResponse(val status: String = "ok")
