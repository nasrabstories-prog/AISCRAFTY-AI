package ai.aiscrafty.avatar

import android.content.Context
import android.view.Choreographer
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.google.android.filament.*
import com.google.android.filament.gltfio.*
import java.nio.ByteBuffer

class AvatarSurface(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Choreographer.FrameCallback {
    private var engine: Engine? = null
    private var renderer: Renderer? = null
    private var view: View? = null
    private var scene: Scene? = null
    private var cameraEntity = 0
    private var swapChain: SwapChain? = null
    private var running = false
    private var provider: MaterialProvider? = null
    private var loader: AssetLoader? = null
    private var resources: ResourceLoader? = null
    private var asset: FilamentAsset? = null
    private var started = 0L
    var animationIndex = 0
    init { holder.addCallback(this) }

    override fun surfaceCreated(holder: SurfaceHolder) {
        try {
            Filament.init()
            val e = Engine.create()
            engine = e
            renderer = e.createRenderer()
            scene = e.createScene()
            view = e.createView()
            cameraEntity = EntityManager.get().create()
            val camera = e.createCamera(cameraEntity)
            view!!.scene = scene
            view!!.camera = camera
            camera.lookAt(0.0, 0.95, 4.2, 0.0, 0.95, 0.0, 0.0, 1.0, 0.0)
            swapChain = e.createSwapChain(holder.surface)
            running = true
            Choreographer.getInstance().postFrameCallback(this)
        } catch (_: RuntimeException) { release() }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        if (width <= 0 || height <= 0) return
        val e = engine ?: return
        view?.viewport = Viewport(0, 0, width, height)
        e.getCameraComponent(cameraEntity)?.setProjection(45.0, width.toDouble() / height, 0.1, 100.0, Camera.Fov.VERTICAL)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        val r = renderer
        val s = swapChain
        val v = view
        if (r != null && s != null && v != null && r.beginFrame(s, frameTimeNanos)) {
            try {
                r.render(v)
            } catch (_: RuntimeException) { running = false } finally { r.endFrame() }
        }
        if (running) Choreographer.getInstance().postFrameCallback(this)
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) { release() }

    fun release() {
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
        val e = engine ?: return
        asset?.let { model ->
            scene?.removeEntities(model.entities)
            loader?.destroyAsset(model)
        }
        asset = null
        resources?.destroy(); resources = null
        loader?.destroy(); loader = null
        provider?.destroyMaterials(); provider?.destroy(); provider = null
        swapChain?.let { e.destroySwapChain(it) }; swapChain = null
        view?.let { e.destroyView(it) }; view = null
        scene?.let { e.destroyScene(it) }; scene = null
        renderer?.let { e.destroyRenderer(it) }; renderer = null
        if (cameraEntity != 0) {
            e.destroyCameraComponent(cameraEntity)
            EntityManager.get().destroy(cameraEntity)
            cameraEntity = 0
        }
        e.destroy()
        engine = null
    }
}
