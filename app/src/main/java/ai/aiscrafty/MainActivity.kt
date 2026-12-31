package ai.aiscrafty

import ai.aiscrafty.avatar.AvatarSurface
import androidx.compose.ui.viewinterop.AndroidView
import android.os.Bundle
import android.os.Build
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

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

@Composable fun AssistantScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("settings", 0) }
    var testRenderer by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var arabic by remember { mutableStateOf(prefs.getBoolean("arabic", true)) }
    Surface(Modifier.fillMaxSize()) { Column(Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("AISCRAFTY AI"); TextButton(onClick = { showSettings = true }) { Text(if (arabic) "الإعدادات" else "Settings") }; TextButton(onClick = { arabic = !arabic; prefs.edit().putBoolean("arabic", arabic).apply() }) { Text(if (arabic) "English" else "العربية") } }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            if (testRenderer) AndroidView(factory = { AvatarSurface(it) }, modifier = Modifier.fillMaxSize())
            else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                AvatarPreview(Modifier.weight(1f).fillMaxWidth())
                TextButton(onClick = { testRenderer = true }) { Text(if (arabic) "اختبار المحرك ثلاثي الأبعاد" else "Test 3D renderer") }
            }
        }
        Text(if (arabic) "جاهزة للمساعدة" else "Ready to assist")
        if (showSettings) AlertDialog(onDismissRequest = { showSettings = false }, title = { Text(if (arabic) "الإعدادات" else "Settings") }, text = { Text(if (arabic) "الشخصية ثلاثية الأبعاد قيد التطوير" else "3D avatar in development") }, confirmButton = { TextButton(onClick = { showSettings = false }) { Text(if (arabic) "إغلاق" else "Close") } })
    } }
}


@Composable
private fun AvatarPreview(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val scale = minOf(w / 300f, h / 540f)
        val ox = (w - 300f * scale) / 2f
        val oy = (h - 540f * scale) / 2f
        fun p(x: Float, y: Float) = Offset(ox + x * scale, oy + y * scale)
        fun rect(x: Float, y: Float, width: Float, height: Float, color: Color) {
            drawRoundRect(color, p(x,y), Size(width*scale,height*scale), CornerRadius(14f*scale))
        }
        val skin = Color(0xFFBD8978)
        val suit = Color(0xFF18283B)
        val hair = Color(0xFF171B29)
        val blue = Color(0xFF38BDF8)
        drawCircle(Color(0x332D83B5), 125f*scale, p(150f,205f))
        rect(112f,65f,76f,115f,hair)
        drawOval(skin,p(120f,75f),Size(60f*scale,85f*scale))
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
        drawLine(blue,p(150f,185f),p(150f,285f),2f*scale)
        drawCircle(blue,6f*scale,p(150f,220f))
    }
}
