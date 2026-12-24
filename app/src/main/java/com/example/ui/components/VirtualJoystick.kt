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
    isUltimate: Boolean = false,
    onRelease: (() -> Unit)? = null,
    isChanneling: Boolean = false
) {
    var pressed by remember { mutableStateOf(false) }
    val onCooldown = cooldownRemaining > 0.05f
    val progress = if (cooldownMax > 0.01f && onCooldown) {
        (cooldownRemaining / cooldownMax).coerceIn(0f, 1f)
    } else 0f

    val currentEnabled by androidx.compose.runtime.rememberUpdatedState(enabled)
    val currentOnCooldown by androidx.compose.runtime.rememberUpdatedState(onCooldown)
    val currentOnCast by androidx.compose.runtime.rememberUpdatedState(onCast)
    val currentOnRelease by androidx.compose.runtime.rememberUpdatedState(onRelease)

    val activeHighlight = pressed || isChanneling

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        if (activeHighlight) accentColor.copy(alpha = 0.65f) else accentColor.copy(alpha = if (onCooldown || !enabled) 0.08f else 0.24f),
                        Color(0xFF0A1224).copy(alpha = 0.90f),
                        Color(0xFF04070E).copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = if (isUltimate || isChanneling) 3.2.dp else 2.2.dp,
                color = when {
                    isChanneling -> Color(0xFFFFE066)
                    onCooldown || !enabled -> Color(0xFF475C7D).copy(alpha = 0.55f)
                    pressed -> Color.White
                    else -> accentColor.copy(alpha = 0.96f)
                },
                shape = CircleShape
            )
            .padding(2.dp)
            .border(
                width = 1.dp,
                color = if (onCooldown || !enabled) Color.Transparent else Color.White.copy(alpha = if (isChanneling) 0.72f else 0.35f),
                shape = CircleShape
            )
            .testTag(testTag)
            .semantics { contentDescription = label }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    val canCast = !currentOnCooldown && currentEnabled
                    if (canCast) {
                        currentOnCast()
                    }
                    down.consume()
                    try {
                        while (true) {
                            val ev = awaitPointerEvent()
                            val p = ev.changes.firstOrNull { it.id == down.id }
                            if (p == null || !p.pressed) break
                            p.consume()
                        }
                    } finally {
                        pressed = false
                        currentOnRelease?.invoke()
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (isChanneling) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = accentColor.copy(alpha = 0.75f),
                    radius = this.size.minDimension * 0.46f,
                    style = Stroke(width = 3.5.dp.toPx())
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    isChanneling -> Color(0xFFFFF8C2)
                    onCooldown || !enabled -> Color.White.copy(alpha = 0.3f)
                    else -> accentColor
                },
                modifier = Modifier.size(if (size >= 72.dp) 30.dp else 22.dp)
            )
            if (label.isNotEmpty() && !onCooldown) {
                Text(
                    text = if (isChanneling) "PHUN!" else label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isChanneling) Color(0xFFFFF8C2) else Color.White.copy(alpha = 0.85f),
                    fontWeight = if (isChanneling) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 8.sp
                )
            }
        }

        if (onCooldown && !isChanneling) {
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

/**
 * Nút ĐÁNH hỗ trợ combo kiếm 7 đòn (chạm nhanh) + nhấn giữ tụ lực đâm xuyên phá.
 * Hiển thị vòng 7 nhịp combo và thanh cung tụ lực (Trắng -> Xanh -> Vàng hoàng kim).
 */
@Composable
fun ChargeAttackButton(
    icon: ImageVector,
    swordComboStep: Int,
    isCharging: Boolean,
    chargeTime: Float,
    chargeRatio: Float,
    size: Dp,
    testTag: String,
    onPressStart: () -> Unit,
    onRelease: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val showCharge = isCharging && chargeTime >= 0.18f
    val tier = when {
        chargeTime >= 1.10f -> 3
        chargeTime >= 0.65f -> 2
        showCharge -> 1
        else -> 0
    }
    val accent = when (tier) {
        3 -> com.example.ui.theme.EmberGold
        2 -> StormCyan
        1 -> Color.White
        else -> if (swordComboStep >= 6) com.example.ui.theme.EmberGold else Color.White
    }
    val label = when {
        tier == 3 -> "MAX ĐÂM!"
        tier == 2 -> "TỤ CẤP 2"
        tier == 1 -> "TỤ LỰC"
        swordComboStep in 1..6 -> "CHÉM $swordComboStep/7"
        swordComboStep >= 7 -> "TUYỆT!"
        else -> "ĐÁNH"
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        if (pressed || showCharge) accent.copy(alpha = 0.38f) else Color.White.copy(alpha = 0.16f),
                        Color(0xFF0A1224).copy(alpha = 0.90f),
                        Color(0xFF04070E).copy(alpha = 0.96f)
                    )
                )
            )
            .border(
                width = if (showCharge || swordComboStep >= 6) 3.2.dp else 2.2.dp,
                color = if (pressed || showCharge) accent else accent.copy(alpha = 0.88f),
                shape = CircleShape
            )
            .testTag(testTag)
            .semantics { contentDescription = "Đánh thường combo 7 đòn, nhấn giữ để tụ lực đâm" }
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onPressStart()
                    down.consume()
                    while (true) {
                        val ev = awaitPointerEvent()
                        val p = ev.changes.firstOrNull { it.id == down.id }
                        if (p == null || !p.pressed) break
                        p.consume()
                    }
                    pressed = false
                    onRelease()
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // 7-hit combo pip ring OR live charge gauge arc
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pad = 4.dp.toPx()
            val arcSize = androidx.compose.ui.geometry.Size(this.size.width - pad * 2f, this.size.height - pad * 2f)
            val topLeft = Offset(pad, pad)
            if (showCharge) {
                drawArc(
                    color = accent.copy(alpha = 0.95f),
                    startAngle = -90f,
                    sweepAngle = 360f * chargeRatio.coerceIn(0.06f, 1f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
                )
            } else if (swordComboStep > 0) {
                val segSweep = 360f / 7f
                for (i in 0 until 7) {
                    val active = i < swordComboStep
                    drawArc(
                        color = if (active) (if (i >= 5) com.example.ui.theme.EmberGold else StormCyan) else Color.White.copy(alpha = 0.16f),
                        startAngle = -90f + i * segSweep + 4f,
                        sweepAngle = segSweep - 8f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (tier == 3 || swordComboStep >= 6) com.example.ui.theme.EmberGold else Color.White.copy(alpha = 0.92f),
                fontWeight = FontWeight.Bold,
                fontSize = 8.sp
            )
        }
    }
}

