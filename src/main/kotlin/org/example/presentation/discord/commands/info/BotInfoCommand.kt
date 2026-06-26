package org.example.presentation.discord.commands.info

import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.awt.Color

class BotInfoCommand : DiscordCommand {
    override val name = "botinfo"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Показать информацию о боте")

    override fun execute(context: CommandContext) {
        val owner = context.dependencies.ownerId?.let { "<@$it>" } ?: "не настроен"
        context.respondEmbeds(
            context.embed(
                "Информация о боте",
                "Пользователь: ${context.event.jda.selfUser.asMention}\nВладелец: $owner\nСерверов: ${context.event.jda.guilds.size}",
                Color(0x5865F2),
            ),
        )
    }
}