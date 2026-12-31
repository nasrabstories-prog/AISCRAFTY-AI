package ai.aiscrafty

import android.os.Build
import android.os.Bundle
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.min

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
    var moveX by remember { mutableFloatStateOf(0f) }
    var moveY by remember { mutableFloatStateOf(0f) }
    var rotation by remember { mutableFloatStateOf(0f) }
    var scale by remember { mutableFloatStateOf(1f) }
    var command by remember { mutableStateOf("") }

    fun runCommand(raw: String) {
        when (raw.trim().lowercase()) {
            "يمين", "تحرك يمين", "right", "move right" -> moveX = (moveX + 42f).coerceIn(-130f, 130f)
            "يسار", "تحرك يسار", "left", "move left" -> moveX = (moveX - 42f).coerceIn(-130f, 130f)
            "للأمام", "تقدم", "forward", "move forward" -> moveY = (moveY - 38f).coerceIn(-100f, 100f)
            "للخلف", "تراجع", "back", "move back" -> moveY = (moveY + 38f).coerceIn(-100f, 100f)
            "استدر يمين", "دور يمين", "turn right" -> rotation = (rotation + 20f).coerceIn(-180f, 180f)
            "استدر يسار", "دور يسار", "turn left" -> rotation = (rotation - 20f).coerceIn(-180f, 180f)
            "اقترب", "تكبير", "zoom in" -> scale = (scale + 0.1f).coerceAtMost(1.45f)
            "ابتعد", "تصغير", "zoom out" -> scale = (scale - 0.1f).coerceAtLeast(0.65f)
            "عودة", "إعادة", "توقف", "reset", "home" -> {
                moveX = 0f; moveY = 0f; rotation = 0f; scale = 1f
            }
        }
        command = ""
    }

    Box(
        Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF101722), Night, Color(0xFF020409)))
        )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height * 0.43f)
            drawCircle(IceBlue.copy(alpha = 0.08f), size.minDimension * 0.39f, center)
            drawCircle(IceBlue.copy(alpha = 0.18f), size.minDimension * 0.34f, center, style = Stroke(width = 1.2.dp.toPx()))
            drawCircle(Silver.copy(alpha = 0.05f), size.minDimension * 0.37f, center, style = Stroke(width = 0.8.dp.toPx()))
        }

        AvatarFigure(
            Modifier.fillMaxSize()
                .padding(top = 12.dp, bottom = 92.dp)
                .graphicsLayer {
                    translationX = moveX
                    translationY = moveY
                    rotationZ = rotation
                    scaleX = scale
                    scaleY = scale
                }
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        moveX = (moveX + pan.x).coerceIn(-220f, 220f)
                        moveY = (moveY + pan.y).coerceIn(-180f, 180f)
                        scale = (scale * zoom).coerceIn(0.65f, 1.45f)
                    }
                }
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

@Composable
private fun AvatarFigure(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val unit = min(w / 300f, h / 560f)
        val ox = (w - 300f * unit) / 2f
        val oy = (h - 560f * unit) / 2f
        fun p(x: Float, y: Float) = Offset(ox + x * unit, oy + y * unit)
        fun rect(x: Float, y: Float, width: Float, height: Float, color: Color) {
            drawRoundRect(color, p(x, y), Size(width * unit, height * unit), androidx.compose.ui.geometry.CornerRadius(14f * unit))
        }
        val skin = Color(0xFFBD8978)
        val suit = Color(0xFF17283A)
        val hair = Color(0xFF101725)
        drawCircle(IceBlue.copy(alpha = 0.12f), 154f * unit, p(150f, 210f))
        drawCircle(IceBlue.copy(alpha = 0.18f), 154f * unit, p(150f, 210f), style = Stroke(width = 1.3f * unit))
        rect(112f, 65f, 76f, 115f, hair)
        drawOval(skin, p(120f, 75f), Size(60f * unit, 85f * unit))
        drawOval(hair, p(116f, 66f), Size(68f * unit, 45f * unit))
        drawCircle(Color(0xFF252F3B), 4f * unit, p(138f, 111f))
        drawCircle(Color(0xFF252F3B), 4f * unit, p(162f, 111f))
        drawLine(Color(0xFF8A4857), p(141f, 140f), p(159f, 140f), 2f * unit)
        rect(137f, 153f, 26f, 27f, skin)
        rect(103f, 175f, 94f, 145f, suit)
        rect(77f, 181f, 30f, 132f, suit)
        rect(193f, 181f, 30f, 132f, suit)
        rect(113f, 308f, 34f, 150f, suit)
        rect(153f, 308f, 34f, 150f, suit)
        rect(109f, 449f, 42f, 18f, hair)
        rect(149f, 449f, 42f, 18f, hair)
        drawLine(IceBlue, p(150f, 185f), p(150f, 285f), 2.5f * unit)
        drawCircle(IceBlue, 6f * unit, p(150f, 220f))
    }
}
