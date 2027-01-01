from dataclasses import dataclass

import pytest

from app.engines.contracts import EngineCapability, EngineDescriptor, EngineState
from app.engines.registry import EngineRegistry


@dataclass
class FakeEngine:
    descriptor: EngineDescriptor
    state: EngineState = EngineState.IDLE


def test_registry_registers_and_retrieves_engine() -> None:
    engine = FakeEngine(
        EngineDescriptor("objects", "Object Intelligence", frozenset({EngineCapability.OBJECT_RECOGNITION}))
    )
    registry = EngineRegistry()
    registry.register(engine)

    assert registry.get("objects") is engine
    assert registry.list_ids() == ("objects",)


def test_registry_rejects_duplicate_engine_ids() -> None:
    descriptor = EngineDescriptor("objects", "Object Intelligence", frozenset())
    registry = EngineRegistry()
    registry.register(FakeEngine(descriptor))

    with pytest.raises(ValueError, match="already registered"):
        registry.register(FakeEngine(descriptor))


def test_registry_returns_none_for_unknown_engine() -> None:
    assert EngineRegistry().get("missing") is None
