package ai.aiscrafty

import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.min

private val Night = Color(0xFF05080F)
private val Ice = Color(0xFFB9E8FF)
private val Silver = Color(0xFFD8E1EA)
private val IceBlue = Color(0xFF79D8FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        immersive(true)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = IceBlue, background = Night, surface = Color(0xFF101722))) { AssistantScreen() } }
    }
    fun immersive(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.apply {
                if (enabled) hide(WindowInsets.Type.systemBars()) else show(WindowInsets.Type.systemBars())
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = if (enabled) (android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION) else 0
        }
    }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) immersive(true)
    }
}

@Composable
fun AssistantScreen() {
    val context = LocalContext.current
    val activity = context as? MainActivity
    val prefs = remember { context.getSharedPreferences("settings", 0) }
    var arabic by remember { mutableStateOf(prefs.getBoolean("arabic", true)) }
    var settings by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var captions by remember { mutableStateOf(prefs.getBoolean("captions", true)) }
    var backgroundChoice by remember { mutableIntStateOf(prefs.getInt("studio_bg", 0).coerceIn(0, 3)) }
    var lighting by remember { mutableFloatStateOf(prefs.getFloat("lighting", 0.72f)) }
    var avatarSize by remember { mutableFloatStateOf(prefs.getFloat("avatar_size", 1f)) }
    var shot by remember { mutableIntStateOf(prefs.getInt("camera_shot", 0).coerceIn(0, 2)) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var rotation by remember { mutableFloatStateOf(0f) }
    var fullscreen by remember { mutableStateOf(true) }
    val backgrounds = listOf(Color(0xFF080D18), Color(0xFF101B2A), Color(0xFF111827), Color(0xFF151923))
    val labels = if (arabic) listOf("كاملة", "نصفية", "قريبة") else listOf("Full", "Portrait", "Close")
    val transition = rememberInfiniteTransition(label = "studioGlow")
    val pulse by transition.animateFloat(initialValue = 0.32f, targetValue = 0.72f, animationSpec = infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "glow")
    val bg = backgrounds[backgroundChoice]

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(bg, Night, Color(0xFF03060B))))) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.46f)
            drawCircle(IceBlue.copy(alpha = lighting * pulse * 0.14f), size.minDimension * 0.42f, center)
            drawCircle(IceBlue.copy(alpha = lighting * 0.12f), size.minDimension * 0.33f, center, style = Stroke(width = 1.2.dp.toPx()))
            drawCircle(Silver.copy(alpha = 0.06f), size.minDimension * 0.39f, center, style = Stroke(width = 0.7.dp.toPx()))
        }

        AvatarPreview(
            modifier = Modifier.fillMaxSize().padding(top = 42.dp, bottom = 38.dp)
                .graphicsLayer {
                    scaleX = zoom * avatarSize
                    scaleY = zoom * avatarSize
                    rotationZ = rotation
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, gestureZoom, _ ->
                        zoom = (zoom * gestureZoom).coerceIn(0.65f, 1.9f)
                        rotation = (rotation + pan.x * 0.18f).coerceIn(-55f, 55f)
                    }
                },
            light = lighting,
            glow = pulse,
            shot = shot
        )

        if (controlsVisible) {
            Row(
                Modifier.fillMaxWidth().align(Alignment.TopCenter).padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("AISCRAFTY", color = Silver, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Light)
                    Text("AI COMPANION  /  DIGITAL HUMAN", color = IceBlue, style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FloatingGlassButton(if (arabic) "EN" else "ع", { arabic = !arabic; prefs.edit().putBoolean("arabic", arabic).apply() })
                    Spacer(Modifier.width(8.dp))
                    FloatingGlassButton("⚙", { settings = true })
                }
            }

            Column(Modifier.align(Alignment.CenterEnd).padding(end = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FloatingGlassButton("＋", { zoom = (zoom + 0.12f).coerceAtMost(1.9f) })
                FloatingGlassButton("－", { zoom = (zoom - 0.12f).coerceAtLeast(0.65f) })
                FloatingGlassButton("↻", { zoom = 1f; rotation = 0f })
                FloatingGlassButton("◐", { backgroundChoice = (backgroundChoice + 1) % backgrounds.size; prefs.edit().putInt("studio_bg", backgroundChoice).apply() })
            }

            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    labels.forEachIndexed { index, label ->
                        FilterChip(selected = shot == index, onClick = { shot = index; prefs.edit().putInt("camera_shot", index).apply() }, label = { Text(label) })
                    }
                }
                Spacer(Modifier.height(9.dp))
                if (captions) Text(if (arabic) "جاهزة للاستماع" else "READY TO LISTEN", color = IceBlue, style = MaterialTheme.typography.titleMedium)
                AudioPulse(pulse)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    FloatingGlassButton("☼", { settings = true })
                    FloatingGlassButton("▣", { fullscreen = !fullscreen; activity?.immersive(fullscreen) })
                    FloatingGlassButton("◌", { controlsVisible = false })
                }
            }
        } else {
            FloatingGlassButton("＋", { controlsVisible = true }, Modifier.align(Alignment.BottomEnd).padding(20.dp))
        }

        if (settings) {
            AlertDialog(
                onDismissRequest = { settings = false },
                containerColor = Color(0xFF111925),
                title = { Text(if (arabic) "استوديو AISCRAFTY" else "AISCRAFTY STUDIO", color = Silver) },
                text = {
                    Column(Modifier.fillMaxWidth().heightIn(max = 470.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(if (arabic) "الخلفية" else "Studio background", color = IceBlue)
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            backgrounds.forEachIndexed { i, color ->
                                Surface(onClick = { backgroundChoice = i; prefs.edit().putInt("studio_bg", i).apply() }, modifier = Modifier.size(42.dp), shape = CircleShape, color = color, border = if (i == backgroundChoice) androidx.compose.foundation.BorderStroke(2.dp, IceBlue) else null) {}
                            }
                        }
                        Text(if (arabic) "شدة الإضاءة" else "Lighting intensity", color = Silver)
                        Slider(value = lighting, onValueChange = { lighting = it }, onValueChangeFinished = { prefs.edit().putFloat("lighting", lighting).apply() }, valueRange = 0.15f..1f)
                        Text(if (arabic) "حجم الشخصية" else "Avatar scale", color = Silver)
                        Slider(value = avatarSize, onValueChange = { avatarSize = it }, onValueChangeFinished = { prefs.edit().putFloat("avatar_size", avatarSize).apply() }, valueRange = 0.7f..1.35f)
                        Text(if (arabic) "زاوية العرض" else "Camera framing", color = Silver)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            labels.forEachIndexed { i, label -> FilterChip(selected = shot == i, onClick = { shot = i; prefs.edit().putInt("camera_shot", i).apply() }, label = { Text(label) }) }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (arabic) "عرض النص المصاحب" else "Captions", color = Silver, modifier = Modifier.weight(1f))
                            Switch(checked = captions, onCheckedChange = { captions = it; prefs.edit().putBoolean("captions", it).apply() })
                        }
                        Text(if (arabic) "اسحب الشخصية للتدوير واستخدم إصبعين للتكبير" else "Drag to rotate and pinch to zoom", color = Color.LightGray, style = MaterialTheme.typography.bodySmall)
                    }
                },
                confirmButton = { TextButton(onClick = { settings = false }) { Text(if (arabic) "حفظ وإغلاق" else "Save & close", color = IceBlue) } }
            )
        }
    }
}

@Composable
private fun FloatingGlassButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(onClick = onClick, modifier = modifier.sizeIn(minWidth = 44.dp, minHeight = 44.dp), shape = CircleShape, color = Color(0x552D4055), border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x6689CDEB)), contentColor = Silver) {
        Box(Modifier.defaultMinSize(minWidth = 44.dp, minHeight = 44.dp).padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
            Text(label, color = Silver, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun AudioPulse(pulse: Float) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.height(23.dp)) {
        repeat(13) { index ->
            val wave = (0.25f + ((index % 4) * 0.13f)) * pulse
            Box(Modifier.width(3.dp).height((5f + wave * 22f).dp).clip(CircleShape).background(IceBlue.copy(alpha = 0.55f + wave * 0.45f)))
        }
    }
}

@Composable
private fun AvatarPreview(modifier: Modifier = Modifier, light: Float = 0.7f, glow: Float = 0.5f, shot: Int = 0) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val cameraScale = when (shot) { 1 -> 1.18f; 2 -> 1.55f; else -> 0.92f }
        val scale = min(w / 300f, h / 540f) * cameraScale
        val ox = (w - 300f * scale) / 2f
        val oy = (h - 540f * scale) / 2f
        fun p(x: Float, y: Float) = Offset(ox + x * scale, oy + y * scale)
        fun rect(x: Float, y: Float, width: Float, height: Float, color: Color) {
            drawRoundRect(color, p(x,y), Size(width*scale,height*scale), androidx.compose.ui.geometry.CornerRadius(14f*scale))
        }
        val skin = Color(0xFFBD8978)
        val suit = Color(0xFF17283A)
        val hair = Color(0xFF101725)
        drawCircle(IceBlue.copy(alpha = light * glow * 0.12f), 150f*scale, p(150f,205f))
        drawCircle(IceBlue.copy(alpha = light * 0.16f), 150f*scale, p(150f,205f), style = Stroke(width = 1.4f*scale))
        rect(112f,65f,76f,115f,hair)
        drawOval(skin,p(120f,75f),Size(60f*scale,85f*scale))
        drawOval(hair,p(116f,66f),Size(68f*scale,45f*scale))
        drawCircle(Color(0xFF252F3B),4f*scale,p(138f,111f))
        drawCircle(Color(0xFF252F3B),4f*scale,p(162f,111f))
        drawLine(Color(0xFF8A4857),p(141f,140f),p(159f,140f),2f*scale)
        rect(137f,153f,26f,27f,skin)
        rect(103f,175f,94f,145f,suit)
        rect(77f,181f,30f,132f,suit)
        rect(193f,181f,30f,132f,suit)
        rect(113f,308f,34f,150f,suit)
        rect(153f,308f,34f,150f,suit)
        rect(109f,449f,42f,18f,hair)
        rect(149f,449f,42f,18f,hair)
        drawLine(IceBlue.copy(alpha = light),p(150f,185f),p(150f,285f),2.5f*scale)
        drawCircle(IceBlue,6f*scale,p(150f,220f))
    }
}
