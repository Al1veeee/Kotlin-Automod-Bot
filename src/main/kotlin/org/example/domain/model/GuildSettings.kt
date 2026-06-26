package org.example.domain.model

data class GuildSettings(
    val guildId: String,
    val automodEnabled: Boolean = false,
    val antiLink: Boolean = false,
    val antiSpam: Boolean = false,
    val antiGhostPing: Boolean = false,
    val logChannelId: String? = null,
    val spamThreshold: Int = 5,
    val spamInterval: Int = 5000,
    val warnThreshold: Int = 3,
    val warnAction: String = "timeout",
    val warnActionDuration: Long = 3_600_000,
    val lockedChannels: List<String> = emptyList(),
)
