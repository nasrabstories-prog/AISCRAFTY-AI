from fastapi import FastAPI

app = FastAPI(
    title="AISCRAFTY AI API",
    version="0.1.0",
    description="Optional cloud API foundation for computationally heavy visual tasks.",
)


@app.get("/health", tags=["system"])
def health() -> dict[str, str]:
    return {"status": "ok", "service": "aiscrafty-api"}
