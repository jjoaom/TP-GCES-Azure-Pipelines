package br.puc.gces.taskapi.repository

import br.puc.gces.taskapi.domain.Task
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.withLock
import org.springframework.stereotype.Repository

@Repository
class InMemoryTaskRepository : TaskRepository {
    private val tasks = LinkedHashMap<String, Task>()
    private val lock = ReentrantLock()

    override fun add(task: Task): Task = lock.withLock {
        tasks[task.id] = task
        task
    }

    override fun get(id: String): Task? = lock.withLock { tasks[id] }

    override fun listAll(): List<Task> = lock.withLock { tasks.values.toList() }

    override fun update(task: Task): Boolean = lock.withLock {
        tasks.replace(task.id, task) != null
    }

    override fun delete(id: String): Boolean = lock.withLock {
        tasks.remove(id) != null
    }
}
