package org.example.presentation.discord.commands.general

import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.awt.Color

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