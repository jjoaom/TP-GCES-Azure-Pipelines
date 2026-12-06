from http.server import ThreadingHTTPServer


def create_http_server(host, port, handler):
    return ThreadingHTTPServer((host, port), handler)
