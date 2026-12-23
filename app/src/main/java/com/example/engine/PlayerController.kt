package com.example.engine

import kotlin.math.hypot

/**
 * Điều khiển nhân vật chính (tương đương PlayerController):
 * di chuyển từ joystick ảo, lướt né đòn (dash i-frames), tự động chọn mục tiêu gần nhất.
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
        val marginX = 96f
        val marginTop = 108f
        val marginBottom = 86f

        var nx = player.x
        var ny = player.y
        var fx = player.facingX
        var fy = player.facingY
        var dashTimer = (player.dashTimer - dt).coerceAtLeast(0f)
        val dashCd = (player.dashCooldown - dt).coerceAtLeast(0f)
        val invuln = (player.invulnTimer - dt).coerceAtLeast(0f)
        val hitFlash = (player.hitFlashTimer - dt).coerceAtLeast(0f)
        val attackTimer = (player.attackTimer - dt).coerceAtLeast(0f)
        val shieldTimer = (player.shieldTimer - dt).coerceAtLeast(0f)
        val shield = if (shieldTimer <= 0f) 0f else player.shield
        val comboReset = (player.comboResetTimer - dt).coerceAtLeast(0f)
        val combo = if (comboReset <= 0f) 0 else player.comboCount

        var moving = false

        if (dashTimer > 0f) {
            val dashSpeed = moveSpeed * 2.9f
            nx += player.dashDirX * dashSpeed * dt
            ny += player.dashDirY * dashSpeed * dt
            moving = true
        } else if (moveInput.length() > 0.08f) {
            val dir = moveInput.normalized()
            val strength = moveInput.length().coerceIn(0f, 1f)
            nx += dir.x * moveSpeed * strength * dt
            ny += dir.y * moveSpeed * strength * dt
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
            animTime = player.animTime + dt * (if (moving) 7.5f else 3.2f),
            attackTimer = attackTimer,
            dashTimer = dashTimer,
            dashCooldown = dashCd,
            invulnTimer = invuln,
            hitFlashTimer = hitFlash,
            shield = shield,
            shieldTimer = shieldTimer,
            comboCount = combo,
            comboResetTimer = comboReset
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
            dashCooldown = 1.65f,
            invulnTimer = 0.34f
        )
    }

    fun findNearestEnemy(player: PlayerState, enemies: List<EnemyEntity>, maxRange: Float = 900f): EnemyEntity? {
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
