package ai.aiscrafty

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); @Suppress("DEPRECATION") window.decorView.systemUiVisibility = (android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION); setContent { MaterialTheme(colorScheme = darkColorScheme()) { AssistantScreen() } } }
}

@Composable fun AssistantScreen() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("settings", 0) }
    var arabic by remember { mutableStateOf(prefs.getBoolean("arabic", true)) }
    Surface(Modifier.fillMaxSize()) { Column(Modifier.fillMaxSize().systemBarsPadding().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("AISCRAFTY AI"); TextButton(onClick = { arabic = !arabic; prefs.edit().putBoolean("arabic", arabic).apply() }) { Text(if (arabic) "English" else "العربية") } }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Text(if (arabic) "نموذج آيسكرافتي ثلاثي الأبعاد قيد التطوير" else "3D avatar under development") }
        Text(if (arabic) "جاهزة للمساعدة" else "Ready to assist")
    } }
}
