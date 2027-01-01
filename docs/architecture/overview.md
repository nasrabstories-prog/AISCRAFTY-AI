# Architecture overview

## Runtime split
- Client applications own camera permission, capture, preview, and latency-sensitive inference.
- Platform adapters expose camera frames and device capabilities through narrow interfaces.
- Shared contracts normalize task requests, results, confidence, provenance, and errors.
- Optional backend workers handle heavy reconstruction, generation, and geospatial workloads.
- Cloud processing is opt-in per operation; no continuous camera stream is sent by default.

## Engine boundaries
1. Live Vision: camera lifecycle, frame scheduling, and scene summaries.
2. Object Intelligence: detection, classification, OCR, and object relationships.
3. Motion Intelligence: tracking, pose, hand landmarks, and temporal events.
4. Spatial Intelligence: depth, mapping, reconstruction, and 3D export.
5. Visual Memory: consent-based indexing, retrieval, and comparison.
6. Creative Studio: image editing, image-to-video, and 3D asset generation.
7. Geo Intelligence: satellite imagery and geospatial change analysis.
8. Privacy & Data: consent, encryption, retention, deletion, and audit events.

Engines are developed independently behind shared contracts. The first end-to-end milestone prioritizes local camera preview and a small real-time inference path.
