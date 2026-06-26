package org.example.presentation.discord.commands.moderation

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand

class KickCommand : DiscordCommand {
    override val name = "kick"

    override fun definition(): CommandData =
        Commands.slash(name, "Выгнать участника с сервера")
            .addOption(OptionType.USER, "user", "Пользователь для исключения", true)
            .addOption(OptionType.STRING, "reason", "Причина исключения", false)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.KICK_MEMBERS))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val user = context.event.getOption("user")?.getAsUser() ?: return context.respond("Требуется указать пользователя.")
        val reason = context.event.getOption("reason")?.getAsString() ?: "Причина не указана"
        guild.kick(user).reason(reason).queue(
            { context.respond("${user.asMention} был исключён с сервера.") },
            { context.respond("Не удалось исключить ${user.asMention}: ${it.message}") },
        )
    }
}