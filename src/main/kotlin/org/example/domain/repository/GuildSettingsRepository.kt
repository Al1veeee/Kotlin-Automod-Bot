package org.example.domain.repository

import org.example.domain.model.GuildSettings

interface GuildSettingsRepository {
    fun findOrCreate(guildId: String): GuildSettings

    fun save(settings: GuildSettings): GuildSettings

    fun update(guildId: String, transform: (GuildSettings) -> GuildSettings): GuildSettings
}
