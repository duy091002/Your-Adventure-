package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.Vec2
import com.example.ui.theme.StormCyan
import com.example.ui.theme.VoidNight
import kotlin.math.hypot

/**
 * Joystick ảo phong cách MOBA mobile (giống Tốc Chiến), hỗ trợ đa điểm độc lập.
 */
@Composable
fun VirtualJoystick(
    onMoveChanged: (Vec2) -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 132.dp,
    accentColor: Color = StormCyan
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var isDragging by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Cần điều khiển di chuyển" }
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val center = Offset(this.size.width / 2f, this.size.height / 2f)
                    val maxDist = this.size.width * 0.36f
                    isDragging = true

                    fun update(pos: Offset) {
                        val delta = pos - center
                        val dist = hypot(delta.x, delta.y)
                        val clamped = if (dist > maxDist) {
                            Offset(delta.x / dist * maxDist, delta.y / dist * maxDist)
                        } else delta
                        knobOffset = clamped
                        onMoveChanged(Vec2(clamped.x / maxDist, clamped.y / maxDist))
                    }

                    update(down.position)
                    down.consume()

                    while (true) {
                        val event = awaitPointerEvent()
                        val pointer = event.changes.firstOrNull { it.id == down.id }
                        if (pointer == null || !pointer.pressed) {
                            break
                        }
                        update(pointer.position)
                        pointer.consume()
                    }
                    knobOffset = Offset.Zero
                    isDragging = false
                    onMoveChanged(Vec2(0f, 0f))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val outerR = this.size.width * 0.46f

            // Outer translucent ring
            drawCircle(
                color = VoidNight.copy(alpha = 0.48f),
                radius = outerR,
                center = c
            )
            drawCircle(
                color = if (isDragging) accentColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.28f),
                radius = outerR,
                center = c,
                style = Stroke(width = 3.dp.toPx())
            )
            // Cardinal directional ticks
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = outerR * 0.62f,
                center = c,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Thumbstick knob
            val knobPos = c + knobOffset
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (isDragging) 0.95f else 0.7f),
                        VoidNight.copy(alpha = 0.9f)
                    ),
                    center = knobPos,
                    radius = outerR * 0.38f
                ),
                radius = outerR * 0.38f,
                center = knobPos
            )
            drawCircle(
                color = Color.White.copy(alpha = if (isDragging) 0.95f else 0.65f),
                radius = outerR * 0.34f,
                center = knobPos,
                style = Stroke(width = 2.dp.toPx())
            )
        }
    }
}

/**
 * Nút kỹ năng MOBA bo tròn có vòng cooldown, hỗ trợ tap & giữ kéo định hướng.
 */
@Composable
fun ActionSkillButton(
    icon: ImageVector,
    label: String,
    accentColor: Color,
    cooldownRemaining: Float,
    cooldownMax: Float,
    enabled: Boolean,
    size: Dp,
    testTag: String,
    onCast: () -> Unit,
    modifier: Modifier = Modifier,
    isUltimate: Boolean = false
) {
    var pressed by remember { mutableStateOf(false) }
    val onCooldown = cooldownRemaining > 0.05f
    val progress = if (cooldownMax > 0.01f && onCooldown) {
        (cooldownRemaining / cooldownMax).coerceIn(0f, 1f)
    } else 0f

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        if (pressed) Color.White.copy(alpha = 0.65f) else accentColor.copy(alpha = if (onCooldown || !enabled) 0.08f else 0.24f),
                        Color(0xFF0A1224).copy(alpha = 0.90f),
                        Color(0xFF04070E).copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = if (isUltimate) 3.2.dp else 2.2.dp,
                color = when {
                    onCooldown || !enabled -> Color(0xFF475C7D).copy(alpha = 0.55f)
                    pressed -> Color.White
                    else -> accentColor.copy(alpha = 0.96f)
                },
                shape = CircleShape
            )
            .padding(2.dp)
            .border(
                width = 1.dp,
                color = if (onCooldown || !enabled) Color.Transparent else Color.White.copy(alpha = 0.35f),
                shape = CircleShape
            )
            .testTag(testTag)
            .semantics { contentDescription = label }
            .pointerInput(enabled, onCooldown) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    if (!onCooldown && enabled) {
                        onCast()
                    }
                    down.consume()
                    while (true) {
                        val ev = awaitPointerEvent()
                        val p = ev.changes.firstOrNull { it.id == down.id }
                        if (p == null || !p.pressed) break
                        p.consume()
                    }
                    pressed = false
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    onCooldown || !enabled -> Color.White.copy(alpha = 0.3f)
                    else -> accentColor
                },
                modifier = Modifier.size(if (size >= 72.dp) 30.dp else 22.dp)
            )
            if (label.isNotEmpty() && !onCooldown) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 8.sp
                )
            }
        }

        if (onCooldown) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawArc(
                    color = accentColor.copy(alpha = 0.85f),
                    startAngle = -90f,
                    sweepAngle = 360f * (1f - progress),
                    useCenter = false,
                    style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            Text(
                text = String.format("%.1f", cooldownRemaining),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontSize = 13.sp
            )
        }
    }
}
