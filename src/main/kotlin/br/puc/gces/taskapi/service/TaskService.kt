package br.puc.gces.taskapi.service

import br.puc.gces.taskapi.domain.Task
import br.puc.gces.taskapi.errors.TaskNotFoundException
import br.puc.gces.taskapi.repository.TaskRepository
import br.puc.gces.taskapi.validation.TaskTitleValidator
import java.time.Instant
import java.util.UUID
import org.springframework.stereotype.Service

@Service
class TaskService(private val repository: TaskRepository) {
    fun createTask(title: String?): Task {
        val cleanTitle = TaskTitleValidator.validate(title)
        val task = Task(
            id = UUID.randomUUID().toString(),
            title = cleanTitle,
            createdAt = Instant.now().toString(),
        )
        return repository.add(task)
    }

    fun listTasks(): List<Task> = repository.listAll()

    fun completeTask(id: String): Task {
        val task = repository.get(id) ?: throw TaskNotFoundException()
        val completed = task.complete()
        if (!repository.update(completed)) {
            throw TaskNotFoundException()
        }
        return completed
    }
}
