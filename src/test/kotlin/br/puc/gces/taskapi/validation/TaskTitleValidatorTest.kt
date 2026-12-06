package br.puc.gces.taskapi.validation

import br.puc.gces.taskapi.errors.InvalidTitleException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class TaskTitleValidatorTest {
    @Test
    fun `keeps a valid title`() {
        assertEquals("estudar GCES", TaskTitleValidator.validate("estudar GCES"))
    }

    @Test
    fun `trims surrounding whitespace`() {
        assertEquals("entregar trabalho", TaskTitleValidator.validate("  entregar trabalho  "))
    }

    @Test
    fun `accepts a title at the maximum length`() {
        val title = "a".repeat(TaskTitleValidator.MAX_TITLE_LENGTH)

        assertEquals(title, TaskTitleValidator.validate(title))
    }

    @Test
    fun `rejects null title`() {
        assertThrows(InvalidTitleException::class.java) {
            TaskTitleValidator.validate(null)
        }
    }

    @Test
    fun `rejects empty title`() {
        assertThrows(InvalidTitleException::class.java) {
            TaskTitleValidator.validate("")
        }
    }

    @Test
    fun `rejects whitespace only title`() {
        assertThrows(InvalidTitleException::class.java) {
            TaskTitleValidator.validate("   ")
        }
    }

    @Test
    fun `rejects a title above the maximum length`() {
        assertThrows(InvalidTitleException::class.java) {
            TaskTitleValidator.validate("a".repeat(TaskTitleValidator.MAX_TITLE_LENGTH + 1))
        }
    }
}
