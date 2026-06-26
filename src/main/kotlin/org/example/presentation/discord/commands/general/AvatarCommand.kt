package org.example.presentation.discord.commands.general

import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand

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
