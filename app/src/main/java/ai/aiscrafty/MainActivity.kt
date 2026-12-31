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
    var status by remember { mutableStateOf("الشخصية جاهزة للتحكم") }
    var panelExpanded by remember { mutableStateOf(true) }

    fun runCommand(raw: String) {
        when (raw.trim().lowercase()) {
            "يمين", "تحرك يمين", "right", "move right" -> { moveX = (moveX + 42f).coerceIn(-130f, 130f); status = "تحركت الشخصية يميناً" }
            "يسار", "تحرك يسار", "left", "move left" -> { moveX = (moveX - 42f).coerceIn(-130f, 130f); status = "تحركت الشخصية يساراً" }
            "للأمام", "تقدم", "forward", "move forward" -> { moveY = (moveY - 38f).coerceIn(-100f, 100f); status = "تقدمت الشخصية" }
            "للخلف", "تراجع", "back", "move back" -> { moveY = (moveY + 38f).coerceIn(-100f, 100f); status = "تراجعت الشخصية" }
            "استدر يمين", "دور يمين", "turn right" -> { rotation = (rotation + 20f).coerceIn(-180f, 180f); status = "استدارت الشخصية يميناً" }
            "استدر يسار", "دور يسار", "turn left" -> { rotation = (rotation - 20f).coerceIn(-180f, 180f); status = "استدارت الشخصية يساراً" }
            "اقترب", "تكبير", "zoom in" -> { scale = (scale + 0.1f).coerceAtMost(1.45f); status = "تم تقريب الشخصية" }
            "ابتعد", "تصغير", "zoom out" -> { scale = (scale - 0.1f).coerceAtLeast(0.65f); status = "تم إبعاد الشخصية" }
            "عودة", "إعادة", "توقف", "reset", "home" -> { moveX = 0f; moveY = 0f; rotation = 0f; scale = 1f; status = "عادت الشخصية إلى وضعها الأصلي" }
            else -> status = "أمر غير معروف. استخدم أحد أوامر تحريك الشخصية."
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
                .padding(top = 18.dp, bottom = if (panelExpanded) 270.dp else 105.dp)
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

        Text(
            "AISCRAFTY",
            Modifier.align(Alignment.TopCenter).padding(top = 22.dp),
            color = Silver,
            fontSize = 25.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 2.sp
        )

        Surface(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            shape = RoundedCornerShape(26.dp),
            color = Color(0xEE101925),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x5579D8FF))
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("نافذة أوامر الشخصية", color = Silver, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Text(status, color = IceBlue, fontSize = 11.sp)
                    }
                    TextButton(onClick = { panelExpanded = !panelExpanded }) {
                        Text(if (panelExpanded) "طيّ" else "فتح", color = IceBlue)
                    }
                }
                if (panelExpanded) {
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                        CommandButton("يسار", { runCommand("يسار") }, Modifier.weight(1f))
                        CommandButton("تقدم", { runCommand("تقدم") }, Modifier.weight(1f))
                        CommandButton("يمين", { runCommand("يمين") }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                        CommandButton("استدر يسار", { runCommand("استدر يسار") }, Modifier.weight(1f))
                        CommandButton("عودة للوضع الأصلي", { runCommand("عودة") }, Modifier.weight(1.5f))
                        CommandButton("استدر يمين", { runCommand("استدر يمين") }, Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
                        CommandButton("اقترب", { runCommand("اقترب") }, Modifier.weight(1f))
                        CommandButton("تراجع", { runCommand("تراجع") }, Modifier.weight(1f))
                        CommandButton("ابتعد", { runCommand("ابتعد") }, Modifier.weight(1f))
                    }
                    OutlinedTextField(
                        value = command,
                        onValueChange = { command = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        placeholder = { Text("اكتب أمراً لتحريك الشخصية فقط", color = Color(0xFF8293A5)) },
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
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF24445B), contentColor = Silver),
                        enabled = command.isNotBlank()
                    ) { Text("تنفيذ أمر الشخصية") }
                    Text(
                        "الأوامر المقبولة: يمين، يسار، تقدم، تراجع، استدر يمين، استدر يسار، اقترب، ابتعد، عودة",
                        color = Color(0xFF93A6B8),
                        fontSize = 10.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun CommandButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = 42.dp),
        contentPadding = PaddingValues(horizontal = 5.dp, vertical = 7.dp),
        shape = RoundedCornerShape(13.dp),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Silver),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0x6689CDEB))
    ) {
        Text(label, fontSize = 11.sp, maxLines = 1)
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
