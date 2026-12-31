# Avatar integration gate

The approved concept image is not a 3D asset. Do not represent it as a GLB. Before renderer integration, obtain a licensed adult female humanoid GLB with PBR materials, skeletal animation, facial blend shapes and redistribution permission. Store source license and attribution separately.

## Renderer acceptance
- Load model asynchronously; report errors and release GPU resources on surface destruction.
- Frame full body using bounding box and portrait aspect ratio.
- Provide neutral key light, cyan rim light and image-based ambient lighting.
- Test Idle, Listening, Thinking, Speaking and facial visemes.
- Test low, balanced and high profiles on real Android hardware.
- Avoid network retrieval of arbitrary models at runtime.
