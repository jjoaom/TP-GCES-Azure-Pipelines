package br.puc.gces.taskapi.validation

import br.puc.gces.taskapi.errors.InvalidTitleException

object TaskTitleValidator {
    const val MAX_TITLE_LENGTH = 120

    fun validate(title: String?): String {
        if (title == null) {
            throw InvalidTitleException("Title must be a string")
        }

        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            throw InvalidTitleException("Title cannot be empty")
        }
        if (cleanTitle.length > MAX_TITLE_LENGTH) {
            throw InvalidTitleException("Title cannot exceed $MAX_TITLE_LENGTH characters")
        }

        return cleanTitle
    }
}
