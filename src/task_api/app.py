from task_api.api import create_handler
from task_api.repository import TaskRepository
from task_api.server import create_http_server
from task_api.service import TaskService


def create_server(host="127.0.0.1", port=8000):
    repository = TaskRepository()
    service = TaskService(repository)
    handler = create_handler(service)
    return create_http_server(host, port, handler)
