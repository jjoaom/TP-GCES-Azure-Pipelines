package br.puc.gces.taskapi.web

import br.puc.gces.taskapi.errors.InvalidTitleException
import br.puc.gces.taskapi.errors.TaskNotFoundException
import br.puc.gces.taskapi.web.dto.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.servlet.resource.NoResourceFoundException

@RestControllerAdvice
class ApiExceptionHandler {
    @ExceptionHandler(InvalidTitleException::class)
    fun handleInvalidTitle(error: InvalidTitleException): ResponseEntity<ErrorResponse> =
        ResponseEntity.badRequest().body(ErrorResponse(error.message ?: "Invalid title"))

    @ExceptionHandler(TaskNotFoundException::class)
    fun handleTaskNotFound(error: TaskNotFoundException): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse(error.message ?: "Task not found"))

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleInvalidJson(error: HttpMessageNotReadableException): ResponseEntity<ErrorResponse> =
        ResponseEntity.badRequest().body(ErrorResponse("Invalid JSON body"))

    @ExceptionHandler(NoResourceFoundException::class)
    fun handleNotFound(): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(ErrorResponse("Not found"))

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun handleMethodNotAllowed(): ResponseEntity<ErrorResponse> =
        ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
            .body(ErrorResponse("Method not allowed"))
}
