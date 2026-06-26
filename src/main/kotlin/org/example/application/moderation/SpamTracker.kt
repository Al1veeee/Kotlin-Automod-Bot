package org.example.application.moderation

class SpamTracker {
    private val userMessageTimestamps = mutableMapOf<String, MutableList<Long>>()

    fun isSpamming(key: String, threshold: Int, intervalMs: Long): Boolean {
        val now = System.currentTimeMillis()
        val timestamps = userMessageTimestamps.getOrPut(key) { mutableListOf() }
        timestamps.removeIf { it <= now - intervalMs }
        timestamps.add(now)
        return timestamps.size >= threshold
    }

    fun clear(key: String) {
        userMessageTimestamps.remove(key)
    }
}
