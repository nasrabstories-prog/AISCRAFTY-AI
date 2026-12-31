package ai.aiscrafty

import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import ai.aiscrafty.avatar.AvatarSurface
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

private val Night = Color(0xFF05080F)
private val Silver = Color(0xFFD8E1EA)
private val IceBlue = Color(0xFF79D8FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        immersive(true)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = IceBlue, background = Night, surface = Color(0xFF101722))) {
                AvatarCommandScreen()
            }
        }
    }

    private fun immersive(enabled: Boolean) {
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false)
            window.insetsController?.apply {
                if (enabled) hide(WindowInsets.Type.systemBars()) else show(WindowInsets.Type.systemBars())
                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = if (enabled) (
                android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
                android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            ) else 0
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) immersive(true)
    }
}

@Composable
private fun AvatarCommandScreen() {
    val avatarSurface = remember { mutableStateOf<AvatarSurface?>(null) }
    var command by remember { mutableStateOf("") }
    var avatarDiagnostic by remember { mutableStateOf("جارٍ تهيئة الشخصية ثلاثية الأبعاد...") }

    fun runCommand(raw: String) {
        avatarSurface.value?.executeCommand(raw)
        command = ""
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF101722), Night, Color(0xFF020409)))
        )
    ) {
        AndroidView(
            factory = { context -> AvatarSurface(context).also { surface ->
                avatarSurface.value = surface
                surface.onDiagnostic = { message -> avatarDiagnostic = message }
            } },
            modifier = Modifier.fillMaxSize().padding(bottom = 86.dp),
            update = {
                avatarSurface.value = it
                it.onDiagnostic = { message -> avatarDiagnostic = message }
            }
        )

        Text(
            text = avatarDiagnostic,
            color = Color(0xFFFFC58A),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 94.dp, start = 18.dp, end = 18.dp)
        )

        Surface(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xEE101925),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x5579D8FF))
        ) {
            Row(
                Modifier.fillMaxWidth().padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = command,
                    onValueChange = { command = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    placeholder = { Text("اكتب أمر حركة الشخصية", color = Color(0xFF8293A5)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Silver,
                        unfocusedTextColor = Silver,
                        focusedBorderColor = IceBlue,
                        unfocusedBorderColor = Color(0x6689CDEB),
                        cursorColor = IceBlue
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { runCommand(command) })
                )
                Button(
                    onClick = { runCommand(command) },
                    modifier = Modifier.height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF24445B), contentColor = Silver),
                    enabled = command.isNotBlank()
                ) { Text("تنفيذ") }
            }
        }
    }
}

