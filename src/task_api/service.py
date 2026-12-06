from datetime import datetime, timezone
from uuid import uuid4

from task_api.errors import TaskNotFoundError
from task_api.models import Task
from task_api.validation import validate_title


class TaskService:
    def __init__(self, repository):
        self._repository = repository

    def create_task(self, title):
        clean_title = validate_title(title)
        task = Task(
            id=str(uuid4()),
            title=clean_title,
            created_at=datetime.now(timezone.utc).isoformat(),
        )
        return self._repository.add(task)

    def list_tasks(self):
        return self._repository.list_all()

    def complete_task(self, task_id):
        task = self._repository.get(task_id)
        if task is None:
            raise TaskNotFoundError("Task not found")
        completed_task = task.mark_completed()
        if not self._repository.update(completed_task):
            raise TaskNotFoundError("Task not found")
        return completed_task
