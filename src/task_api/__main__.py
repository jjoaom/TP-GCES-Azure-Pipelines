from task_api.app import create_server
from task_api.config import load_config


def main():
    config = load_config()
    server = create_server(config.host, config.port)
    print(f"Task API listening on http://{config.host}:{config.port}")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    main()
