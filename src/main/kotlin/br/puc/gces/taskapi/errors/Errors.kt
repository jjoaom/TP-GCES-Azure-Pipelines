package br.puc.gces.taskapi.errors

class InvalidTitleException(message: String) : RuntimeException(message)

class TaskNotFoundException(message: String = "Task not found") : RuntimeException(message)
