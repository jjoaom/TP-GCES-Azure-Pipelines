from task_api.errors import InvalidTitleError

MAX_TITLE_LENGTH = 120


def validate_title(title):
    if not isinstance(title, str):
        raise InvalidTitleError("Title must be a string")
    clean_title = title.strip()
    if not clean_title:
        raise InvalidTitleError("Title cannot be empty")
    if len(clean_title) > MAX_TITLE_LENGTH:
        raise InvalidTitleError(f"Title cannot exceed {MAX_TITLE_LENGTH} characters")
    return clean_title
