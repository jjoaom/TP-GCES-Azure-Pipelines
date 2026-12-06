import json
from http.server import BaseHTTPRequestHandler
from urllib.parse import urlsplit

from task_api.errors import InvalidTitleError, TaskNotFoundError
from task_api.serialization import task_to_dict

MAX_REQUEST_SIZE = 64 * 1024


def create_handler(service):
    class TaskRequestHandler(BaseHTTPRequestHandler):
        def do_GET(self):
            path = urlsplit(self.path).path
            if path == "/health":
                self._send_json(200, {"status": "ok"})
            elif path == "/tasks":
                self._send_json(200, [task_to_dict(task) for task in service.list_tasks()])
            else:
                self._send_json(404, {"error": "Not found"})

        def do_POST(self):
            path = urlsplit(self.path).path
            try:
                if path == "/tasks":
                    payload = self._read_json()
                    task = service.create_task(payload.get("title") if isinstance(payload, dict) else None)
                    self._send_json(201, task_to_dict(task))
                    return

                parts = path.strip("/").split("/")
                if len(parts) == 3 and parts[0] == "tasks" and parts[2] == "complete":
                    task = service.complete_task(parts[1])
                    self._send_json(200, task_to_dict(task))
                    return

                self._send_json(404, {"error": "Not found"})
            except InvalidTitleError as error:
                self._send_json(400, {"error": str(error)})
            except TaskNotFoundError as error:
                self._send_json(404, {"error": str(error)})
            except (ValueError, json.JSONDecodeError):
                self._send_json(400, {"error": "Invalid JSON body"})

        def _read_json(self):
            try:
                length = int(self.headers.get("Content-Length", "0"))
            except ValueError as error:
                raise ValueError("Invalid content length") from error
            if length < 0 or length > MAX_REQUEST_SIZE:
                raise ValueError("Request body is too large")
            return json.loads(self.rfile.read(length))

        def _send_json(self, status, payload):
            body = json.dumps(payload).encode("utf-8")
            self.send_response(status)
            self.send_header("Content-Type", "application/json; charset=utf-8")
            self.send_header("Content-Length", str(len(body)))
            self.end_headers()
            self.wfile.write(body)

        def log_message(self, format, *args):
            return

    return TaskRequestHandler
