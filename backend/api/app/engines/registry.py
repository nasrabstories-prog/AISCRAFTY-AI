"""Small explicit registry; engine construction remains platform/application-owned."""
from app.engines.contracts import VisionEngine


class EngineRegistry:
    def __init__(self) -> None:
        self._engines: dict[str, VisionEngine] = {}

    def register(self, engine: VisionEngine) -> None:
        engine_id = engine.descriptor.engine_id
        if not engine_id.strip():
            raise ValueError("engine_id must not be blank")
        if engine_id in self._engines:
            raise ValueError(f"engine already registered: {engine_id}")
        self._engines[engine_id] = engine

    def get(self, engine_id: str) -> VisionEngine | None:
        return self._engines.get(engine_id)

    def list_ids(self) -> tuple[str, ...]:
        return tuple(sorted(self._engines))
