import unittest

from task_api.errors import InvalidTitleError, TaskNotFoundError
from task_api.repository import TaskRepository
from task_api.service import TaskService


class TaskServiceTests(unittest.TestCase):
    def setUp(self):
        self.service = TaskService(TaskRepository())

    def test_create_task_trims_title_and_generates_id(self):
        task = self.service.create_task("  estudar  ")

        self.assertEqual(task.title, "estudar")
        self.assertTrue(task.id)
        self.assertFalse(task.completed)
        self.assertTrue(task.created_at)

    def test_create_task_rejects_empty_title(self):
        with self.assertRaises(InvalidTitleError):
            self.service.create_task(" ")

    def test_complete_task_updates_task(self):
        task = self.service.create_task("entregar trabalho")

        completed = self.service.complete_task(task.id)

        self.assertTrue(completed.completed)
        self.assertTrue(self.service.list_tasks()[0].completed)

    def test_complete_missing_task_raises_not_found(self):
        with self.assertRaises(TaskNotFoundError):
            self.service.complete_task("missing")


if __name__ == "__main__":
    unittest.main()
