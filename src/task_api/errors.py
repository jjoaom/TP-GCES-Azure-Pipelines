class InvalidTitleError(ValueError):
    """Raised when a task title is invalid."""


class TaskNotFoundError(LookupError):
    """Raised when a requested task does not exist."""
