package org.example.presentation.discord.commands.general

import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.application.time.DurationFormatter
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.awt.Color
import java.time.Duration
import java.time.Instant

class HelpCommand : DiscordCommand {
    override val name = "help"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Показать доступные команды бота")

    override fun execute(context: CommandContext) {
        context.respondEmbeds(
            context.embed(
                "Команды",
                "Модерация: `/warn`, `/warnings`, `/clearwarns`, `/kick`, `/ban`, `/timeout`, `/unmute`\nАдминистрирование: `/automod`, `/antilink`, `/antispam`, `/status`, `/setlog`\nИнформация: `/ping`, `/uptime`, `/botinfo`, `/serverinfo`, `/userinfo`, `/avatar`",
                Color(0x5865F2),
            ),
        )
    }
}

class PingCommand : DiscordCommand {
    override val name = "ping"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Проверить задержку бота")

    override fun execute(context: CommandContext) {
        context.respond("Понг. Задержка шлюза: `${context.event.jda.gatewayPing}мс`.")
    }
}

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

class AvatarCommand : DiscordCommand {
    override val name = "avatar"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Показать аватар пользователя")
            .addOption(OptionType.USER, "user", "Пользователь", false)

    override fun execute(context: CommandContext) {
        val user = context.event.getOption("user")?.getAsUser() ?: context.event.user
        context.respond(user.effectiveAvatarUrl)
    }
}
