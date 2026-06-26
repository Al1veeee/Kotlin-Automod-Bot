package org.example.domain.repository

import org.example.domain.model.Warn

interface WarningsRepository {
    fun find(guildId: String, userId: String): Warn

    fun add(guildId: String, userId: String, moderatorId: String, reason: String): Warn

    fun clearAll(guildId: String, userId: String): Int

    fun clearOne(guildId: String, userId: String, warnId: String): Boolean
}
