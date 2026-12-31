package ai.aiscrafty.avatar

enum class AvatarState { IDLE, LISTENING, THINKING, SPEAKING, EXECUTING, SUCCESS, ERROR }

data class QualityProfile(val maxTriangles: Int, val textureSize: Int, val targetFps: Int) {
    companion object {
        val Low = QualityProfile(25000, 1024, 30)
        val Balanced = QualityProfile(50000, 2048, 30)
        val High = QualityProfile(80000, 2048, 60)
    }
}
