package org.example.presentation.discord.listeners

import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter
import org.example.presentation.discord.BotDependencies
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.CommandRegistry
import org.slf4j.LoggerFactory
import java.util.concurrent.CompletableFuture

class SlashCommandListener(
    private val commandRegistry: CommandRegistry,
    private val dependencies: BotDependencies,
) : ListenerAdapter() {
    private val logger = LoggerFactory.getLogger(SlashCommandListener::class.java)

    override fun onSlashCommandInteraction(event: SlashCommandInteractionEvent) {
        val command = commandRegistry.find(event.name)
        if (command == null) {
            event.reply("Неизвестная команда: ${event.name}").setEphemeral(true).queue()
            return
        }

        event.deferReply(command.ephemeral).queue(
            {
                CompletableFuture.runAsync {
                    val context = CommandContext(event, dependencies)
                    runCatching { command.execute(context) }
                        .onFailure { error ->
                            logger.error("Command {} failed", event.name, error)
                            context.respond("Команда завершилась с ошибкой: ${error.message ?: error::class.simpleName}")
                        }
                }
            },
            { error -> logger.warn("Failed to acknowledge command {}", event.name, error) },
        )
    }
}
