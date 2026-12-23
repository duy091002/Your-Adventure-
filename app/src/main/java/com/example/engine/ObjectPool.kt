package com.example.engine

/**
 * Object Pool đơn giản giúp tái sử dụng đối tượng (particle, damage text, projectile),
 * giảm rác bộ nhớ GC để giữ FPS ổn định trên Android.
 */
class ObjectPool<T>(
    private val maxSize: Int,
    private val factory: () -> T
) {
    private val available = ArrayDeque<T>(maxSize)

    fun obtain(): T = if (available.isNotEmpty()) available.removeLast() else factory()

    fun release(item: T) {
        if (available.size < maxSize) {
            available.addLast(item)
        }
    }

    fun clear() {
        available.clear()
    }
}
