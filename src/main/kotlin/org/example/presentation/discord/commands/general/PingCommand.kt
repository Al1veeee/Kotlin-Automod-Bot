package org.example.presentation.discord.commands.general

import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand

class PingCommand : DiscordCommand {
    override val name = "ping"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Проверить задержку бота")

    override fun execute(context: CommandContext) {
        context.respond("Понг. Задержка шлюза: `${context.event.jda.gatewayPing}мс`.")
    }
}