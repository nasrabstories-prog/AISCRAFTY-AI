package ai.aiscrafty.avatar

import android.content.Context
import android.util.Log
import android.view.Choreographer
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.opengl.Matrix
import com.google.android.filament.*
import com.google.android.filament.gltfio.*
import java.nio.ByteBuffer
import kotlin.math.cos
import kotlin.math.sin

/**
 * Filament GLB viewer for the bundled rigged avatar.
 * Commands are deliberately limited to avatar transforms and embedded animation clips.
 */
class AvatarSurface(context: Context) : SurfaceView(context), SurfaceHolder.Callback, Choreographer.FrameCallback {
    private var engine: Engine? = null
    private var renderer: Renderer? = null
    private var filamentView: com.google.android.filament.View? = null
    private var scene: Scene? = null
    private var cameraEntity = 0
    private var lightEntity = 0
    private var swapChain: SwapChain? = null
    private var running = false
    private var provider: UbershaderProvider? = null
    private var loader: AssetLoader? = null
    private var resources: ResourceLoader? = null
    private var asset: FilamentAsset? = null
    private var headAsset: FilamentAsset? = null
    private var usingVitruvianPrototype = false
    private var animator: Animator? = null
    private var animationIndex = -1
    private var animationStartNanos = 0L
    private var rootInstance = 0
    private var offsetX = 0f
    private var offsetZ = 0f
    private var yaw = 0f
    private var modelScale = 1f
    private var lastError: String? = null
    private data class FaceMesh(val instance: Int, val names: List<String>)
    private val faceMeshes = mutableListOf<FaceMesh>()
    private var faceExpression = "neutral"
    private var blinkUntilNanos = 0L
    private var nextBlinkNanos = 0L
    var onDiagnostic: ((String) -> Unit)? = null

    private fun reportDiagnostic(message: String) {
        post { onDiagnostic?.invoke(message) }
    }

    init { holder.addCallback(this); setBackgroundColor(android.graphics.Color.TRANSPARENT) }

    override fun surfaceCreated(holder: SurfaceHolder) {
        try {
            Filament.init()
            // Load gltfio JNI bindings before creating UbershaderProvider.
            com.google.android.filament.gltfio.Gltfio.init()
            val e = Engine.create()
            engine = e
            renderer = e.createRenderer()
            scene = e.createScene()
            filamentView = e.createView()
            cameraEntity = EntityManager.get().create()
            val camera = e.createCamera(cameraEntity)
            filamentView!!.scene = scene
            filamentView!!.camera = camera
            camera.lookAt(0.0, 1.0, 4.5, 0.0, 0.9, 0.0, 0.0, 1.0, 0.0)
            camera.setExposure(16.0f, 1.0f / 125.0f, 100.0f)
            swapChain = e.createSwapChain(holder.surface)

            lightEntity = EntityManager.get().create()
            LightManager.Builder(LightManager.Type.SUN)
                .color(0.88f, 0.94f, 1.0f)
                .intensity(90000.0f)
                .direction(0.0f, -1.0f, -0.35f)
                .castShadows(true)
                .build(e, lightEntity)
            scene!!.addEntity(lightEntity)

            provider = UbershaderProvider(e)
            loader = AssetLoader(e, provider!!, EntityManager.get())
            resources = ResourceLoader(e, true)

            // Opt-in two-file Vitruvian runtime prototype. Keep the existing avatar as fallback.
            try {
                val body = loadAsset("vitruvian-prototype/vitruvian_body.glb")
                val head = loadAsset("vitruvian-prototype/vitruvian_head.glb")
                val headJoint = body.getFirstEntityByName("mixamorig:Head")
                require(headJoint != 0 && e.transformManager.hasComponent(headJoint)) {
                    "Body rig is missing mixamorig:Head"
                }
                val bodyHeadInstance = e.transformManager.getInstance(headJoint)
                val headRootInstance = e.transformManager.getInstance(head.root)
                require(headRootInstance != 0) { "Head asset root has no transform" }
                val oldHeadRootWorld = FloatArray(16)
                val bodyHeadWorld = FloatArray(16)
                e.transformManager.getWorldTransform(headRootInstance, oldHeadRootWorld)
                e.transformManager.getWorldTransform(bodyHeadInstance, bodyHeadWorld)
                val inverseBodyHead = FloatArray(16)
                require(Matrix.invertM(inverseBodyHead, 0, bodyHeadWorld, 0)) {
                    "Cannot invert body Head joint transform"
                }
                val localHeadRoot = FloatArray(16)
                Matrix.multiplyMM(localHeadRoot, 0, inverseBodyHead, 0, oldHeadRootWorld, 0)
                e.transformManager.setParent(headRootInstance, bodyHeadInstance)
                e.transformManager.setTransform(headRootInstance, localHeadRoot)
                asset = body
                headAsset = head
                usingVitruvianPrototype = true
                scene!!.addEntities(body.entities)
                scene!!.addEntities(head.entities)
            } catch (prototypeError: Throwable) {
                Log.e(TAG, "Vitruvian prototype unavailable; falling back to bundled avatar", prototypeError)
                headAsset?.let { scene?.removeEntities(it.entities); loader?.destroyAsset(it) }
                headAsset = null
                asset?.let { scene?.removeEntities(it.entities); loader?.destroyAsset(it) }
                asset = null
                usingVitruvianPrototype = false
                val fallbackBytes = context.assets.open("aiscrafty_woman.glb").use { it.readBytes() }
                require(fallbackBytes.size > 1024 && fallbackBytes[0] == 0x67.toByte() &&
                    fallbackBytes[1] == 0x6C.toByte() && fallbackBytes[2] == 0x54.toByte() &&
                    fallbackBytes[3] == 0x46.toByte()) { "Fallback avatar GLB is missing or invalid" }
                val fallbackBuffer = ByteBuffer.allocateDirect(fallbackBytes.size).apply { put(fallbackBytes); flip() }
                asset = loader!!.createAsset(fallbackBuffer) ?: error("Filament could not parse fallback avatar GLB")
                resources!!.loadResources(asset!!)
                scene!!.addEntities(asset!!.entities)
            }
            animator = asset!!.instance.animator
            rootInstance = e.transformManager.getInstance(asset!!.root)
            val animationNames = animator?.let { a ->
                (0 until a.animationCount).map { a.getAnimationName(it) }.filter { it.isNotBlank() }
            } ?: emptyList()
            // Do not force the first clip (the current asset's first clip is a locomotion cycle).
            animationIndex = findAnimation(listOf("idle", "stand", "breath"))
            if (animationIndex >= 0) animationStartNanos = System.nanoTime()

            faceMeshes.clear()
            val faceSource = headAsset ?: asset!!
            val morphTargets = faceSource.renderableEntities.flatMap { entity ->
                val names = faceSource.getMorphTargetNames(entity).toList()
                if (names.isNotEmpty()) {
                    val instance = e.renderableManager.getInstance(entity)
                    if (instance != 0) faceMeshes += FaceMesh(instance, names)
                }
                names
            }.distinct()
            nextBlinkNanos = System.nanoTime() + 2_800_000_000L
            val motionSummary = if (animationNames.isEmpty()) "لا توجد حركات مدمجة"
                else "الحركات: ${animationNames.joinToString(", ")}"
            val faceSummary = if (morphTargets.isEmpty()) "تعبيرات الوجه: غير متوفرة في هذا الملف"
                else "تعبيرات الوجه: ${morphTargets.joinToString(", ")}"
            asset!!.releaseSourceData()
            applyRootTransform()
            reportDiagnostic((if (usingVitruvianPrototype) "تم تحميل نموذج Vitruvian وربط الرأس بمفصل Head | " else "تم تحميل المجسم الاحتياطي | ") + motionSummary + " | " + faceSummary)
            running = true
            Choreographer.getInstance().postFrameCallback(this)
        } catch (t: Throwable) {
            lastError = t.stackTraceToString()
            Log.e(TAG, "Avatar initialization failed", t)
            reportDiagnostic("فشل تحميل الشخصية: ${t.javaClass.simpleName}: ${t.message ?: "لا توجد تفاصيل"}")
            release()
        }
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        if (width <= 0 || height <= 0) return
        val e = engine ?: return
        filamentView?.viewport = Viewport(0, 0, width, height)
        e.getCameraComponent(cameraEntity)?.setProjection(38.0, width.toDouble() / height, 0.05, 100.0, Camera.Fov.VERTICAL)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        try {
            val a = animator
            if (a != null && animationIndex >= 0 && animationIndex < a.animationCount) {
                val duration = a.getAnimationDuration(animationIndex).coerceAtLeast(0.01f)
                val elapsed = ((frameTimeNanos - animationStartNanos).coerceAtLeast(0L) / 1_000_000_000.0).toFloat()
                a.applyAnimation(animationIndex, elapsed % duration)
                a.updateBoneMatrices()
            }
            updateFacePerformance(frameTimeNanos)
            val r = renderer
            val s = swapChain
            val v = filamentView
            if (r != null && s != null && v != null && r.beginFrame(s, frameTimeNanos)) {
                r.render(v)
                r.endFrame()
            }
        } catch (t: Throwable) {
            lastError = t.stackTraceToString()
            Log.e(TAG, "Avatar render frame failed", t)
            reportDiagnostic("فشل عرض الشخصية: ${t.javaClass.simpleName}: ${t.message ?: "لا توجد تفاصيل"}")
            running = false
        }
        if (running) Choreographer.getInstance().postFrameCallback(this)
    }

    private fun loadAsset(path: String): FilamentAsset {
        val bytes = context.assets.open(path).use { it.readBytes() }
        require(bytes.size > 1024 && bytes[0] == 0x67.toByte() && bytes[1] == 0x6C.toByte() &&
            bytes[2] == 0x54.toByte() && bytes[3] == 0x46.toByte()) { "Invalid GLB: $path" }
        val buffer = ByteBuffer.allocateDirect(bytes.size).apply { put(bytes); flip() }
        val model = loader!!.createAsset(buffer) ?: error("Filament could not parse $path")
        resources!!.loadResources(model)
        return model
    }

    /** Supported text commands: move/turn/zoom/reset and animation names. */
    fun executeCommand(raw: String) {
        val text = raw.trim().lowercase()
        when {
            text in listOf("يمين", "تحرك يمين", "right", "move right") -> offsetX += 0.12f
            text in listOf("يسار", "تحرك يسار", "left", "move left") -> offsetX -= 0.12f
            text in listOf("تقدم", "للأمام", "forward", "move forward") -> offsetZ -= 0.12f
            text in listOf("تراجع", "للخلف", "back", "move back") -> offsetZ += 0.12f
            text in listOf("استدر يمين", "دور يمين", "turn right") -> yaw += 15f
            text in listOf("استدر يسار", "دور يسار", "turn left") -> yaw -= 15f
            text in listOf("اقترب", "تكبير", "zoom in") -> modelScale = (modelScale * 1.1f).coerceAtMost(1.8f)
            text in listOf("ابتعد", "تصغير", "zoom out") -> modelScale = (modelScale / 1.1f).coerceAtLeast(0.55f)
            text in listOf("عودة", "إعادة", "توقف", "reset", "home") -> {
                offsetX = 0f; offsetZ = 0f; yaw = 0f; modelScale = 1f
                playNamedAnimation(listOf("idle", "stand", "breath"))
            }
            text.contains("امش") || text.contains("مشي") || text.contains("walk") -> playNamedAnimation(listOf("walk", "walking"))
            text.contains("اركض") || text.contains("جري") || text.contains("run") -> playNamedAnimation(listOf("run", "running"))
            text.contains("قف") || text.contains("ثابت") || text.contains("stand") -> playNamedAnimation(listOf("idle", "stand"))
            text.contains("اجلس") || text.contains("sit") -> playNamedAnimation(listOf("sit", "sitting"))
            text.contains("لوح") || text.contains("wave") -> playNamedAnimation(listOf("wave", "greet"))
            text.contains("ابتسم") || text.contains("ابتسامة") || text.contains("smile") -> setFaceExpression("smile")
            text.contains("احزن") || text.contains("حزين") || text.contains("sad") -> setFaceExpression("sad")
            text.contains("تفاجأ") || text.contains("متفاجئ") || text.contains("surprise") -> setFaceExpression("surprise")
            text.contains("استرخ") || text.contains("محايد") || text.contains("neutral") -> setFaceExpression("neutral")
            text.contains("ارمش") || text.contains("غمض") || text.contains("blink") -> blinkUntilNanos = System.nanoTime() + 180_000_000L
            else -> return
        }
        applyRootTransform()
    }

    private fun setFaceExpression(expression: String) {
        faceExpression = expression
        if (faceMeshes.isEmpty()) {
            reportDiagnostic("المجسم الحالي لا يحتوي على مفاتيح تعبير وجه؛ يلزم تجهيز Face Rig للشخصية الجديدة")
            return
        }
        val matched = faceMeshes.flatMap { mesh -> mesh.names }.filter { rawName ->
            val name = rawName.lowercase().replace("_", "").replace("-", "")
            when (expression) {
                "smile" -> name.contains("smile") || name.contains("happy")
                "sad" -> name.contains("sad") || name.contains("frown")
                "surprise" -> name.contains("surprise") || name.contains("scared") ||
                    name.contains("jawlower") || name.contains("mouthlargeopened") ||
                    name.contains("eyesopenedmax")
                else -> true
            }
        }
        if (expression != "neutral" && matched.isEmpty()) {
            reportDiagnostic("تم استلام أمر التعبير، لكن لا يوجد Morph Target مطابق له في المجسم الحالي")
        } else {
            reportDiagnostic("تم تفعيل وضع تعبير الوجه: " + expression)
        }
    }

    private fun updateFacePerformance(frameTimeNanos: Long) {
        if (faceMeshes.isEmpty()) return
        if (frameTimeNanos >= nextBlinkNanos) {
            blinkUntilNanos = frameTimeNanos + 150_000_000L
            nextBlinkNanos = frameTimeNanos + 2_400_000_000L
        }
        val blinking = frameTimeNanos < blinkUntilNanos
        for (mesh in faceMeshes) {
            val weights = FloatArray(mesh.names.size)
            mesh.names.forEachIndexed { index, rawName ->
                val name = rawName.lowercase().replace("_", "").replace("-", "")
                weights[index] = when {
                    blinking && (name.contains("blink") || name.contains("eyeclose") || name.contains("eyesclosedmax")) -> 1f
                    faceExpression == "smile" && (name.contains("smile") || name.contains("happy")) -> 0.8f
                    faceExpression == "sad" && (name.contains("sad") || name.contains("frown")) -> 0.75f
                    faceExpression == "surprise" && (name.contains("scared") || name.contains("jawlower") ||
                        name.contains("mouthlargeopened") || name.contains("eyesopenedmax")) -> 0.75f
                    else -> 0f
                }
            }
            engine?.renderableManager?.setMorphWeights(mesh.instance, weights, 0)
        }
    }
    private fun playNamedAnimation(names: List<String>) {
        val a = animator ?: run {
            reportDiagnostic("محرك الحركات غير جاهز حالياً")
            return
        }
        if (a.animationCount == 0) {
            reportDiagnostic("ملف الشخصية لا يحتوي على مقاطع حركة مدمجة")
            return
        }
        val found = findAnimation(names)
        if (found >= 0) {
            animationIndex = found
            animationStartNanos = System.nanoTime()
            reportDiagnostic("بدأت الحركة: " + a.getAnimationName(found))
        } else {
            reportDiagnostic("الحركة المطلوبة غير موجودة في ملف الشخصية. المتاح: " +
                (0 until a.animationCount).joinToString(", ") { a.getAnimationName(it) })
        }
    }

    private fun findAnimation(names: List<String>): Int {
        val a = animator ?: return -1
        for (i in 0 until a.animationCount) {
            val clip = a.getAnimationName(i).lowercase()
            if (names.any { clip.contains(it) }) return i
        }
        return -1
    }

    private fun applyRootTransform() {
        val e = engine ?: return
        if (rootInstance == 0) return
        val angle = Math.toRadians(yaw.toDouble())
        val c = cos(angle).toFloat() * modelScale
        val s = sin(angle).toFloat() * modelScale
        val matrix = floatArrayOf(
            c, 0f, -s, 0f,
            0f, modelScale, 0f, 0f,
            s, 0f, c, 0f,
            offsetX, 0f, offsetZ, 1f
        )
        e.transformManager.setTransform(rootInstance, matrix)
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) { release() }

    fun release() {
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
        val e = engine ?: return
        headAsset?.let { model ->
            scene?.removeEntities(model.entities)
            loader?.destroyAsset(model)
        }
        headAsset = null
        asset?.let { model ->
            scene?.removeEntities(model.entities)
            loader?.destroyAsset(model)
        }
        asset = null
        usingVitruvianPrototype = false
        animator = null
        faceMeshes.clear()
        resources?.destroy(); resources = null
        loader?.destroy(); loader = null
        provider?.destroyMaterials(); provider?.destroy(); provider = null
        swapChain?.let { e.destroySwapChain(it) }; swapChain = null
        filamentView?.let { e.destroyView(it) }; filamentView = null
        scene?.let { e.destroyScene(it) }; scene = null
        renderer?.let { e.destroyRenderer(it) }; renderer = null
        if (lightEntity != 0) {
            e.destroyEntity(lightEntity)
            EntityManager.get().destroy(lightEntity)
            lightEntity = 0
        }
        if (cameraEntity != 0) {
            e.destroyCameraComponent(cameraEntity)
            EntityManager.get().destroy(cameraEntity)
            cameraEntity = 0
        }
        e.destroy()
        engine = null
        rootInstance = 0
    }

    private companion object {
        const val TAG = "AISCRAFTY_AVATAR"
    }
}
