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
            val mp = UbershaderProvider(e)
            provider = mp
            val al = AssetLoader(e, mp, EntityManager.get())
            loader = al
            resources = ResourceLoader(e)
            try {
                val bytes = context.assets.open("aiscrafty_avatar.glb").use { it.readBytes() }
                val buffer = ByteBuffer.allocateDirect(bytes.size).put(bytes).apply { flip() }
                val model = al.createAsset(buffer)
                if (model != null) {
                    asset = model
                    resources!!.loadResources(model)
                    scene!!.addEntities(model.entities)
                    model.releaseSourceData()
                }
            } catch (_: java.io.IOException) { /* Model not packaged yet. */ }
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
                asset?.instance?.animator?.let { animator ->
                    if (started == 0L) started = frameTimeNanos
                    if (animator.animationCount > 0) {
                        val index = animationIndex.coerceIn(0, animator.animationCount - 1)
                        val duration = animator.getAnimationDuration(index)
                        val time = if (duration > 0f) ((frameTimeNanos - started) / 1e9).toFloat() % duration else 0f
                        animator.applyAnimation(index, time)
                        animator.updateBoneMatrices()
                    }
                }
                r.render(v)
            } finally { r.endFrame() }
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
