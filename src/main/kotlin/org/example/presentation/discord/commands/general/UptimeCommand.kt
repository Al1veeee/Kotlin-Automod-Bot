package org.example.presentation.discord.commands.general

import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.application.time.DurationFormatter
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.time.Duration
import java.time.Instant

class UptimeCommand : DiscordCommand {
    override val name = "uptime"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Показать время работы бота")

    override fun execute(context: CommandContext) {
        val uptime = Duration.between(context.dependencies.startedAt, Instant.now())
        context.respond("Время работы: `${DurationFormatter.format(uptime)}`.")
    }
}