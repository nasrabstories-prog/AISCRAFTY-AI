package ai.aiscrafty.avatar

/** Renderer-independent state controller. Animation playback is supplied by the renderer. */
class AvatarController(
    private val play: (AvatarState) -> Unit
) {
    var state: AvatarState = AvatarState.IDLE
        private set

    fun transition(next: AvatarState) {
        if (next == state) return
        state = next
        play(next)
    }

    fun reset() = transition(AvatarState.IDLE)
}
