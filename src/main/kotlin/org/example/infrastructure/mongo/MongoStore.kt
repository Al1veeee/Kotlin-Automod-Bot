package org.example.infrastructure.mongo

import com.mongodb.client.MongoCollection
import com.mongodb.client.MongoDatabase
import com.mongodb.client.model.Filters.and
import com.mongodb.client.model.Filters.eq
import com.mongodb.client.model.ReplaceOptions
import org.bson.Document
import org.example.domain.model.GuildSettings
import org.example.domain.model.Warn
import org.example.domain.repository.GuildSettingsRepository
import org.example.domain.repository.WarningsRepository
import java.util.Date
import java.util.UUID

class MongoStore(database: MongoDatabase) {
    val guildSettings: GuildSettingsRepository = MongoGuildSettingsRepository(database.getCollection("guildsettings"))
    val warnings: WarningsRepository = MongoWarningsRepository(database.getCollection("warnings"))
}

private class MongoGuildSettingsRepository(
    private val collection: MongoCollection<Document>,
) : GuildSettingsRepository {
    override fun findOrCreate(guildId: String): GuildSettings =
        collection.find(eq("guildId", guildId)).first()?.toGuildSettings() ?: GuildSettings(guildId)

    override fun save(settings: GuildSettings): GuildSettings {
        collection.replaceOne(
            eq("guildId", settings.guildId),
            settings.toDocument(),
            ReplaceOptions().upsert(true),
        )
        return settings
    }

    override fun update(guildId: String, transform: (GuildSettings) -> GuildSettings): GuildSettings {
        val updated = transform(findOrCreate(guildId))
        return save(updated)
    }
}

private class MongoWarningsRepository(
    private val collection: MongoCollection<Document>,
) : WarningsRepository {
    override fun find(guildId: String, userId: String): Warn =
        collection.find(and(eq("guildId", guildId), eq("userId", userId))).first()?.toWarn()
            ?: Warn(guildId = guildId, userId = userId)

    override fun add(guildId: String, userId: String, moderatorId: String, reason: String): Warn {
        val current = find(guildId, userId)
        val updated = current.copy(
            warnings = current.warnings + Warn.Warning(
                warnId = UUID.randomUUID().toString().substring(0, 8),
                modId = moderatorId,
                reason = reason,
                date = Date(),
            ),
        )
        save(updated)
        return updated
    }

    override fun clearAll(guildId: String, userId: String): Int {
        val current = find(guildId, userId)
        save(current.copy(warnings = emptyList()))
        return current.warnings.size
    }

    override fun clearOne(guildId: String, userId: String, warnId: String): Boolean {
        val current = find(guildId, userId)
        val updatedWarnings = current.warnings.filterNot { it.warnId == warnId }
        if (updatedWarnings.size == current.warnings.size) return false
        save(current.copy(warnings = updatedWarnings))
        return true
    }

    private fun save(warn: Warn) {
        collection.replaceOne(
            and(eq("guildId", warn.guildId), eq("userId", warn.userId)),
            warn.toDocument(),
            ReplaceOptions().upsert(true),
        )
    }
}

private fun Document.toGuildSettings(): GuildSettings =
    GuildSettings(
        guildId = getString("guildId"),
        automodEnabled = getBoolean("automodEnabled", false),
        antiLink = getBoolean("antiLink", false),
        antiSpam = getBoolean("antiSpam", false),
        antiGhostPing = getBoolean("antiGhostPing", false),
        logChannelId = getString("logChannelId"),
        spamThreshold = getInteger("spamThreshold", 5),
        spamInterval = getInteger("spamInterval", 5000),
        warnThreshold = getInteger("warnThreshold", 3),
        warnAction = getString("warnAction") ?: "timeout",
        warnActionDuration = getLong("warnActionDuration") ?: 3_600_000L,
        lockedChannels = getList("lockedChannels", String::class.java) ?: emptyList(),
    )

private fun GuildSettings.toDocument(): Document =
    Document("guildId", guildId)
        .append("automodEnabled", automodEnabled)
        .append("antiLink", antiLink)
        .append("antiSpam", antiSpam)
        .append("antiGhostPing", antiGhostPing)
        .append("logChannelId", logChannelId)
        .append("spamThreshold", spamThreshold)
        .append("spamInterval", spamInterval)
        .append("warnThreshold", warnThreshold)
        .append("warnAction", warnAction)
        .append("warnActionDuration", warnActionDuration)
        .append("lockedChannels", lockedChannels)

private fun Document.toWarn(): Warn {
    val warningDocs = getList("warnings", Document::class.java) ?: emptyList()
    return Warn(
        guildId = getString("guildId"),
        userId = getString("userId"),
        warnings = warningDocs.map {
            Warn.Warning(
                warnId = it.getString("warnId") ?: UUID.randomUUID().toString().substring(0, 8),
                modId = it.getString("modId") ?: "unknown",
                reason = it.getString("reason") ?: "No reason provided",
                date = it.getDate("date") ?: Date(),
            )
        },
    )
}

private fun Warn.toDocument(): Document =
    Document("guildId", guildId)
        .append("userId", userId)
        .append(
            "warnings",
            warnings.map {
                Document("warnId", it.warnId)
                    .append("modId", it.modId)
                    .append("reason", it.reason)
                    .append("date", it.date)
            },
        )
