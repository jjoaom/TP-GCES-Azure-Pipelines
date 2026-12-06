import json
import threading
import unittest
from urllib.error import HTTPError
from urllib.request import Request, urlopen

from task_api.app import create_server


class TaskApiIntegrationTests(unittest.TestCase):
    def setUp(self):
        self.server = create_server("127.0.0.1", 0)
        self.thread = threading.Thread(target=self.server.serve_forever, daemon=True)
        self.thread.start()
        self.base_url = f"http://127.0.0.1:{self.server.server_port}"

    def tearDown(self):
        self.server.shutdown()
        self.server.server_close()
        self.thread.join()

    def request_json(self, method, path, payload=None):
        body = json.dumps(payload).encode("utf-8") if payload is not None else None
        request = Request(
            self.base_url + path,
            data=body,
            method=method,
            headers={"Content-Type": "application/json"},
        )
        try:
            with urlopen(request, timeout=2) as response:
                return response.status, json.loads(response.read())
        except HTTPError as error:
            return error.code, json.loads(error.read())

    def test_health_endpoint_returns_ok(self):
        status, response = self.request_json("GET", "/health")

        self.assertEqual(status, 200)
        self.assertEqual(response, {"status": "ok"})

    def test_create_and_complete_task(self):
        status, created = self.request_json("POST", "/tasks", {"title": "testar API"})

        self.assertEqual(status, 201)
        self.assertEqual(created["title"], "testar API")
        self.assertFalse(created["completed"])

        status, completed = self.request_json("POST", f"/tasks/{created['id']}/complete")

        self.assertEqual(status, 200)
        self.assertTrue(completed["completed"])

    def test_invalid_task_title_returns_bad_request(self):
        status, response = self.request_json("POST", "/tasks", {"title": " "})

        self.assertEqual(status, 400)
        self.assertIn("error", response)


if __name__ == "__main__":
    unittest.main()
