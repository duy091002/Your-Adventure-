package com.example.engine

import kotlin.math.hypot

/**
 * Điều khiển nhân vật chính (tương đương PlayerController):
 * di chuyển từ joystick ảo trên map thế giới mở rộng lớn, dash i-frames, auto-aim mục tiêu gần nhất.
 */
class PlayerController {

    fun updateMovement(
        player: PlayerState,
        moveInput: Vec2,
        moveSpeed: Float,
        dt: Float,
        worldWidth: Float,
        worldHeight: Float
    ): PlayerState {
        val marginX = 64f
        val marginTop = 76f
        val marginBottom = 64f

        var nx = player.x
        var ny = player.y
        var fx = player.facingX
        var fy = player.facingY
        val dashTimer = (player.dashTimer - dt).coerceAtLeast(0f)
        val dashCd = (player.dashCooldown - dt).coerceAtLeast(0f)
        val invuln = (player.invulnTimer - dt).coerceAtLeast(0f)
        val hitFlash = (player.hitFlashTimer - dt).coerceAtLeast(0f)
        val attackTimer = (player.attackTimer - dt).coerceAtLeast(0f)
        val shieldTimer = (player.shieldTimer - dt).coerceAtLeast(0f)
        val shield = if (shieldTimer <= 0f) 0f else player.shield
        val comboReset = (player.comboResetTimer - dt).coerceAtLeast(0f)
        val combo = if (comboReset <= 0f) 0 else player.comboCount
        val swordReset = (player.swordComboResetTimer - dt).coerceAtLeast(0f)
        val swordStep = if (swordReset <= 0f) 0 else player.swordComboStep

        var moving = false

        if (dashTimer > 0f) {
            val dashSpeed = moveSpeed * 2.95f
            nx += player.dashDirX * dashSpeed * dt
            ny += player.dashDirY * dashSpeed * dt
            moving = true
        } else if (moveInput.length() > 0.08f) {
            val dir = moveInput.normalized()
            val strength = moveInput.length().coerceIn(0f, 1f)
            val chargeSlow = if (player.isCharging && player.chargeTime >= 0.18f) 0.35f else 1f
            nx += dir.x * moveSpeed * chargeSlow * strength * dt
            ny += dir.y * moveSpeed * chargeSlow * strength * dt
            fx = dir.x
            fy = dir.y
            moving = true
        }

        nx = nx.coerceIn(marginX, worldWidth - marginX)
        ny = ny.coerceIn(marginTop, worldHeight - marginBottom)

        return player.copy(
            x = nx,
            y = ny,
            facingX = fx,
            facingY = fy,
            isMoving = moving,
            animTime = player.animTime + dt * (if (moving) 8.0f else 3.2f),
            attackTimer = attackTimer,
            dashTimer = dashTimer,
            dashCooldown = dashCd,
            invulnTimer = invuln,
            hitFlashTimer = hitFlash,
            shield = shield,
            shieldTimer = shieldTimer,
            comboCount = combo,
            comboResetTimer = comboReset,
            swordComboStep = swordStep,
            swordComboResetTimer = swordReset
        )
    }

    fun startDash(player: PlayerState, moveInput: Vec2): PlayerState? {
        if (player.dashCooldown > 0f || player.dashTimer > 0f) return null
        val dir = if (moveInput.length() > 0.1f) moveInput.normalized()
        else Vec2(player.facingX, player.facingY).normalized()
        return player.copy(
            dashDirX = dir.x,
            dashDirY = dir.y,
            facingX = dir.x,
            facingY = dir.y,
            dashTimer = 0.22f,
            dashCooldown = 1.45f,
            invulnTimer = 0.34f
        )
    }

    fun findNearestEnemy(player: PlayerState, enemies: List<EnemyEntity>, maxRange: Float = 680f): EnemyEntity? {
        var best: EnemyEntity? = null
        var bestDist = maxRange
        for (enemy in enemies) {
            if (enemy.hp <= 0f) continue
            val d = hypot(enemy.x - player.x, enemy.y - player.y)
            if (d < bestDist) {
                bestDist = d
                best = enemy
            }
        }
        return best
    }
}
