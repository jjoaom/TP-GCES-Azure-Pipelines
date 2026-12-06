import json
import threading
import unittest
from urllib.request import Request, urlopen

from task_api.app import create_server


class TaskApiAcceptanceTests(unittest.TestCase):
    def test_user_can_create_list_and_complete_task(self):
        server = create_server("127.0.0.1", 0)
        thread = threading.Thread(target=server.serve_forever, daemon=True)
        thread.start()
        base_url = f"http://127.0.0.1:{server.server_port}"

        try:
            create_request = Request(
                base_url + "/tasks",
                data=json.dumps({"title": "Finalizar o trabalho"}).encode("utf-8"),
                method="POST",
                headers={"Content-Type": "application/json"},
            )
            with urlopen(create_request, timeout=2) as response:
                created = json.loads(response.read())
                self.assertEqual(response.status, 201)

            with urlopen(base_url + "/tasks", timeout=2) as response:
                tasks = json.loads(response.read())
                self.assertEqual(response.status, 200)
                self.assertEqual(len(tasks), 1)
                self.assertEqual(tasks[0]["id"], created["id"])

            complete_request = Request(
                f"{base_url}/tasks/{created['id']}/complete",
                data=b"",
                method="POST",
            )
            with urlopen(complete_request, timeout=2) as response:
                completed = json.loads(response.read())
                self.assertEqual(response.status, 200)
                self.assertTrue(completed["completed"])
        finally:
            server.shutdown()
            server.server_close()
            thread.join()


if __name__ == "__main__":
    unittest.main()
