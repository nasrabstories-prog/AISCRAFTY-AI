package ai.aiscrafty.avatar

import android.content.Context
import android.view.SurfaceView
import com.google.android.filament.Engine
import com.google.android.filament.Filament
import com.google.android.filament.utils.Utils

/** Owns the Filament engine. Rendering pipeline is initialized only on supported devices. */
class AvatarSurface(context: Context) : SurfaceView(context) {
    private var engine: Engine? = null
    fun initialize(): Boolean = try {
        Utils.init()
        engine = Engine.create()
        true
    } catch (e: RuntimeException) {
        engine = null
        false
    }
    fun release() {
        engine?.let { Engine.destroy(it) }
        engine = null
    }
}
