package br.puc.gces.taskapi.web

import br.puc.gces.taskapi.service.TaskService
import br.puc.gces.taskapi.web.dto.CreateTaskRequest
import br.puc.gces.taskapi.web.dto.TaskResponse
import br.puc.gces.taskapi.web.dto.toResponse
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/tasks")
class TaskController(private val service: TaskService) {
    @GetMapping
    fun list(): List<TaskResponse> = service.listTasks().map { it.toResponse() }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@RequestBody request: CreateTaskRequest): TaskResponse =
        service.createTask(request.title).toResponse()

    @PostMapping("/{id}/complete")
    fun complete(@PathVariable id: String): TaskResponse =
        service.completeTask(id).toResponse()
}
