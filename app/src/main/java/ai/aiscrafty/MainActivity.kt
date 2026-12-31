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
            else TextButton(onClick = { testRenderer = true }) { Text(if (arabic) "اختبار المحرك ثلاثي الأبعاد" else "Test 3D renderer") }
        }
        Text(if (arabic) "جاهزة للمساعدة" else "Ready to assist")
        if (showSettings) AlertDialog(onDismissRequest = { showSettings = false }, title = { Text(if (arabic) "الإعدادات" else "Settings") }, text = { Text(if (arabic) "الشخصية ثلاثية الأبعاد قيد التطوير" else "3D avatar in development") }, confirmButton = { TextButton(onClick = { showSettings = false }) { Text(if (arabic) "إغلاق" else "Close") } })
    } }
}
