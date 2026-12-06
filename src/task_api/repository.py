from threading import RLock


class TaskRepository:
    def __init__(self):
        self._tasks = {}
        self._lock = RLock()

    def add(self, task):
        with self._lock:
            self._tasks[task.id] = task
        return task

    def get(self, task_id):
        with self._lock:
            return self._tasks.get(task_id)

    def list_all(self):
        with self._lock:
            return list(self._tasks.values())

    def update(self, task):
        with self._lock:
            if task.id not in self._tasks:
                return False
            self._tasks[task.id] = task
            return True

    def delete(self, task_id):
        with self._lock:
            return self._tasks.pop(task_id, None) is not None
