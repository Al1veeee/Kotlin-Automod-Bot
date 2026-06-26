package org.example.presentation.discord.commands.info

import net.dv8tion.jda.api.EmbedBuilder
import net.dv8tion.jda.api.interactions.commands.OptionType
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

class UserInfoCommand : DiscordCommand {
    override val name = "userinfo"

    override fun definition(): CommandData =
        Commands.slash(name, "Показать информацию о пользователе")
            .addOption(OptionType.USER, "target", "Пользователь", false)

    override fun execute(context: CommandContext) {
        val user = context.event.getOption("target")?.getAsUser() ?: context.event.user
        context.respondEmbeds(
            EmbedBuilder()
                .setTitle("Информация о пользователе")
                .setThumbnail(user.effectiveAvatarUrl)
                .setDescription("Пользователь: ${user.asMention}\nТег: ${user.asTag}\nID: ${user.id}\nБот: ${if (user.isBot) "да" else "нет"}")
                .setColor(Color(0x5865F2))
                .build(),
        )
    }
}
