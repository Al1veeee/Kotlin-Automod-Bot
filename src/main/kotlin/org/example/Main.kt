package org.example

import org.example.application.moderation.LinkDetector
import org.example.application.moderation.SpamTracker
import org.example.config.BotConfig
import org.example.infrastructure.mongo.MongoClientFactory
import org.example.infrastructure.mongo.MongoStore
import org.example.presentation.discord.BotDependencies
import org.example.presentation.discord.DiscordBot
import org.example.presentation.discord.commands.CommandRegistry
import org.example.presentation.discord.listeners.MessageModerationListener
import org.example.presentation.discord.listeners.SlashCommandListener
import org.slf4j.LoggerFactory
import java.time.Instant

private val logger = LoggerFactory.getLogger("ModeratorBot")

fun main() {
    runCatching { startBot() }
        .onFailure { error ->
            logger.error(error.message)
            kotlin.system.exitProcess(1)
        }
}

private fun startBot() {
    val config = BotConfig.load()
    val mongoClient = MongoClientFactory.connect(config.mongoUri)

    Runtime.getRuntime().addShutdownHook(Thread {
        runCatching { mongoClient.close() }
    })

    val store = MongoStore(mongoClient.getDatabase(config.databaseName))
    val dependencies = BotDependencies(
        guildSettings = store.guildSettings,
        warnings = store.warnings,
        ownerId = config.ownerId,
        startedAt = Instant.now(),
    )
    val commandRegistry = CommandRegistry.default()
    val listeners = listOf(
        SlashCommandListener(commandRegistry, dependencies),
        MessageModerationListener(
            guildSettings = store.guildSettings,
            linkDetector = LinkDetector(),
            spamTracker = SpamTracker(),
        ),
    )

    DiscordBot(
        token = config.discordToken,
        commandRegistry = commandRegistry,
        listeners = listeners,
    ).start()
}
