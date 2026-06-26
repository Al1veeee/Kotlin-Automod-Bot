package org.example.presentation.discord.commands.info

import net.dv8tion.jda.api.EmbedBuilder
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.awt.Color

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