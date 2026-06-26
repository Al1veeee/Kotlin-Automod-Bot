package org.example.presentation.discord.commands.info

import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.awt.Color

class ServerInfoCommand : DiscordCommand {
    override val name = "serverinfo"

    override fun definition(): CommandData =
        Commands.slash(name, "Показать информацию о сервере")

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        context.respondEmbeds(
            context.embed(
                "Информация о сервере",
                "Название: ${guild.name}\nID: ${guild.id}\nУчастников: ${guild.memberCount}\nСоздан: ${guild.timeCreated}",
                Color(0x5865F2),
            ),
        )
    }
}