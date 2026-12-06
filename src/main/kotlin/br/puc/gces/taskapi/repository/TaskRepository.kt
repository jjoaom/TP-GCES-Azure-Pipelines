package br.puc.gces.taskapi.repository

import br.puc.gces.taskapi.domain.Task

interface TaskRepository {
    fun add(task: Task): Task

    fun get(id: String): Task?

    fun listAll(): List<Task>

    fun update(task: Task): Boolean

    fun delete(id: String): Boolean
}
