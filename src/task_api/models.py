from dataclasses import dataclass


@dataclass(frozen=True)
class Task:
    id: str
    title: str
    completed: bool = False
    created_at: str = ""

    def mark_completed(self):
        return Task(
            id=self.id,
            title=self.title,
            completed=True,
            created_at=self.created_at,
        )
