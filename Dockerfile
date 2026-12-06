FROM python:3.12-slim

WORKDIR /app
COPY src/ /app/src/
ENV PYTHONPATH=/app/src
ENV TASK_API_HOST=0.0.0.0
ENV TASK_API_PORT=8000
EXPOSE 8000

CMD ["python", "-m", "task_api"]
