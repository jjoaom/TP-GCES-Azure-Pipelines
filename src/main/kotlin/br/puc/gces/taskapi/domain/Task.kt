package br.puc.gces.taskapi.domain

data class Task(
    val id: String,
    val title: String,
    val completed: Boolean = false,
    val createdAt: String,
) {
    fun complete(): Task = copy(completed = true)
}
