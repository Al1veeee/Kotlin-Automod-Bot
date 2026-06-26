package org.example.presentation.discord

import net.dv8tion.jda.api.JDA
import net.dv8tion.jda.api.JDABuilder
import net.dv8tion.jda.api.entities.Activity
import net.dv8tion.jda.api.hooks.ListenerAdapter
import net.dv8tion.jda.api.requests.GatewayIntent
import org.example.presentation.discord.commands.CommandRegistry
import org.slf4j.LoggerFactory

class DiscordBot(
    private val token: String,
    private val commandRegistry: CommandRegistry,
    private val listeners: List<ListenerAdapter>,
) {
    private val logger = LoggerFactory.getLogger(DiscordBot::class.java)

    fun start(): JDA {
        val jda = JDABuilder.createDefault(token)
            .enableIntents(
                GatewayIntent.GUILD_MESSAGES,
                GatewayIntent.GUILD_MEMBERS,
                GatewayIntent.GUILD_MODERATION,
                GatewayIntent.MESSAGE_CONTENT,
            )
            .setActivity(Activity.watching("за сервером"))
            .addEventListeners(*listeners.toTypedArray())
            .build()

        jda.awaitReady()
        logger.info("Bot ready as {}", jda.selfUser.asTag)
        registerGlobalCommands(jda)
        return jda
    }

    private fun registerGlobalCommands(jda: JDA) {
        val commands = commandRegistry.definitions()
        jda.updateCommands().addCommands(commands).queue(
            { logger.info("Registered {} global slash commands", commands.size) },
            { error -> logger.error("Failed to register slash commands", error) },
        )
    }
}
