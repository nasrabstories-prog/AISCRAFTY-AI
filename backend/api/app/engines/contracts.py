"""Typed contracts shared by optional backend visual engines."""
from dataclasses import dataclass, field
from datetime import datetime
from enum import StrEnum
from typing import Any, Protocol


class EngineCapability(StrEnum):
    LIVE_CAMERA = "live_camera"
    SCENE_UNDERSTANDING = "scene_understanding"
    OBJECT_RECOGNITION = "object_recognition"
    MOTION_ANALYSIS = "motion_analysis"
    SPATIAL_UNDERSTANDING = "spatial_understanding"
    VISUAL_MEMORY = "visual_memory"
    CREATIVE_GENERATION = "creative_generation"
    GEOSPATIAL_ANALYSIS = "geospatial_analysis"


class EngineState(StrEnum):
    UNAVAILABLE = "unavailable"
    IDLE = "idle"
    INITIALIZING = "initializing"
    READY = "ready"
    PROCESSING = "processing"
    FAILED = "failed"


@dataclass(frozen=True)
class EngineDescriptor:
    engine_id: str
    name: str
    capabilities: frozenset[EngineCapability]


@dataclass(frozen=True)
class VisionInput:
    content: bytes = field(repr=False)
    mime_type: str
    width: int
    height: int
    captured_at: datetime


@dataclass(frozen=True)
class VisionOutput:
    engine_id: str
    completed_at: datetime
    labels: tuple[str, ...] = ()
    metadata: dict[str, Any] = field(default_factory=dict)


class VisionEngine(Protocol):
    @property
    def descriptor(self) -> EngineDescriptor: ...

    @property
    def state(self) -> EngineState: ...

    async def initialize(self) -> None: ...

    async def analyze(self, frame: VisionInput) -> VisionOutput: ...

    async def dispose(self) -> None: ...
