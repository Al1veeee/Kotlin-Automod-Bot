package org.example.presentation.discord

import org.example.domain.repository.GuildSettingsRepository
import org.example.domain.repository.WarningsRepository
import java.time.Instant

data class BotDependencies(
    val guildSettings: GuildSettingsRepository,
    val warnings: WarningsRepository,
    val ownerId: String?,
    val startedAt: Instant,
)
