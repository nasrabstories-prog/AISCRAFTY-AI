package ai.aiscrafty

import android.os.Bundle
import android.os.Build
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlin.math.max
import kotlin.math.min

private val Night = Color(0xFF080D17)
private val Panel = Color(0xFF111B2B)
private val Cyan = Color(0xFF38BDF8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableImmersive()
        setContent { MaterialTheme(colorScheme = darkColorScheme()) { AssistantScreen() } }
    }
    private fun enableImmersive() {
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.apply {
                hide(WindowInsets.Type.systemBars())
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION)
        }
    }
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enableImmersive()
    }
}

@Composable
fun AssistantScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("settings", 0) }
    var arabic by remember { mutableStateOf(prefs.getBoolean("arabic", true)) }
    var settings by remember { mutableStateOf(false) }
    var controlsVisible by remember { mutableStateOf(true) }
    var captions by remember { mutableStateOf(prefs.getBoolean("captions", true)) }
    var batterySaver by remember { mutableStateOf(prefs.getBoolean("battery_saver", false)) }
    var quality by remember { mutableStateOf(prefs.getString("quality", "Balanced") ?: "Balanced") }
    var accentIndex by remember { mutableIntStateOf(prefs.getInt("accent", 0)) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var rotation by remember { mutableFloatStateOf(0f) }
    var speechSpeed by remember { mutableFloatStateOf(prefs.getFloat("speech_speed", 1f)) }
    val accents = listOf(Color(0xFF38BDF8), Color(0xFF8B5CF6), Color(0xFF34D399), Color(0xFFF59E0B))
    val accent = accents[accentIndex.coerceIn(accents.indices)]
    Surface(Modifier.fillMaxSize(), color = Night) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("AISCRAFTY", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text("AI COMPANION", style = MaterialTheme.typography.labelSmall, color = accent)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { arabic = !arabic; prefs.edit().putBoolean("arabic", arabic).apply() }) { Text(if (arabic) "EN" else "عربي", color = Color.White) }
                    TextButton(onClick = { settings = true }) { Text(if (arabic) "الإعدادات" else "Settings", color = Color.White) }
                }
            }
            Box(Modifier.weight(1f).fillMaxWidth().padding(vertical = 8.dp).background(Panel, RoundedCornerShape(28.dp)), contentAlignment = Alignment.Center) {
                AvatarPreview(
                    Modifier.fillMaxSize().graphicsLayer { scaleX = zoom; scaleY = zoom; rotationZ = rotation }
                        .pointerInput(Unit) { detectTransformGestures { _, pan, gestureZoom, _ ->
                            zoom = (zoom * gestureZoom).coerceIn(0.7f, 1.8f)
                            rotation = (rotation + pan.x * 0.18f).coerceIn(-35f, 35f)
                        } }, accent
                )
                if (controlsVisible) {
                    Column(Modifier.align(Alignment.BottomCenter).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (arabic) "الشخصية الافتراضية" else "Virtual companion", color = Color.White)
                        Text(if (arabic) "اسحب للتدوير • قرّب بإصبعين للتكبير" else "Drag to rotate • Pinch to zoom", color = Color.LightGray, style = MaterialTheme.typography.labelSmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { zoom = (zoom - 0.1f).coerceAtLeast(0.7f) }) { Text("−") }
                            OutlinedButton(onClick = { zoom = 1f; rotation = 0f }) { Text("↺") }
                            OutlinedButton(onClick = { zoom = (zoom + 0.1f).coerceAtMost(1.8f) }) { Text("+") }
                        }
                    }
                }
            }
            if (captions && controlsVisible) {
                Text(if (arabic) "جاهزة للاستماع" else "Ready to listen", color = accent, modifier = Modifier.align(Alignment.CenterHorizontally).padding(8.dp))
            }
            if (controlsVisible) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { settings = true }) { Text(if (arabic) "تخصيص الشخصية" else "Customize", color = Color.White) }
                    TextButton(onClick = { controlsVisible = false }) { Text(if (arabic) "إخفاء الواجهة" else "Hide UI", color = Color.White) }
                }
            } else {
                TextButton(onClick = { controlsVisible = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text(if (arabic) "إظهار الواجهة" else "Show UI", color = accent) }
            }
        }
    }
    if (settings) {
        AlertDialog(
            onDismissRequest = { settings = false },
            title = { Text(if (arabic) "إعدادات الشخصية" else "Avatar settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (arabic) "لون الإضاءة والتفاصيل" else "Accent and lighting")
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        accents.forEachIndexed { index, color ->
                            Button(onClick = { accentIndex = index; prefs.edit().putInt("accent", index).apply() }, colors = ButtonDefaults.buttonColors(containerColor = color), contentPadding = PaddingValues(0.dp), modifier = Modifier.size(42.dp)) { Text(if (accentIndex == index) "✓" else "") }
                        }
                    }
                    Text(if (arabic) "جودة العرض: $quality" else "Render quality: $quality")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Low", "Balanced", "High", "Auto").forEach { q ->
                            FilterChip(selected = quality == q, onClick = { quality = q; prefs.edit().putString("quality", q).apply() }, label = { Text(q) })
                        }
                    }
                    Text(if (arabic) "سرعة الصوت (تُطبق عند تفعيل الصوت)" else "Speech rate (applies when audio is enabled)")
                    Slider(value = speechSpeed, onValueChange = { speechSpeed = it }, valueRange = 0.7f..1.4f, onValueChangeFinished = { prefs.edit().putFloat("speech_speed", speechSpeed).apply() })
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (arabic) "عرض النصوص المصاحبة" else "Speech captions", modifier = Modifier.weight(1f))
                        Switch(checked = captions, onCheckedChange = { captions = it; prefs.edit().putBoolean("captions", it).apply() })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (arabic) "توفير البطارية" else "Battery saver", modifier = Modifier.weight(1f))
                        Switch(checked = batterySaver, onCheckedChange = { batterySaver = it; prefs.edit().putBoolean("battery_saver", it).apply() })
                    }
                    Text(if (arabic) "الخلفية الداكنة مفعّلة" else "Dark environment enabled", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = { settings = false }) { Text(if (arabic) "تم" else "Done") } }
        )
    }
}

@Composable
private fun AvatarPreview(modifier: Modifier = Modifier, accent: Color = Cyan) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val scale = min(w / 300f, h / 540f) * 0.92f
        val ox = (w - 300f * scale) / 2f
        val oy = (h - 540f * scale) / 2f
        fun p(x: Float, y: Float) = Offset(ox + x * scale, oy + y * scale)
        fun rect(x: Float, y: Float, width: Float, height: Float, color: Color) {
            drawRoundRect(color, p(x,y), Size(width*scale,height*scale), androidx.compose.ui.geometry.CornerRadius(14f*scale))
        }
        val skin = Color(0xFFBD8978)
        val suit = Color(0xFF18283B)
        val hair = Color(0xFF171B29)
        drawCircle(accent.copy(alpha = 0.10f), 135f*scale, p(150f,205f))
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
        drawLine(accent,p(150f,185f),p(150f,285f),2.5f*scale)
        drawCircle(accent,6f*scale,p(150f,220f))
    }
}
