package org.example.presentation.discord.commands.moderation

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.util.concurrent.TimeUnit

class BanCommand : DiscordCommand {
    override val name = "ban"

    override fun definition(): CommandData =
        Commands.slash(name, "Забанить участника на сервере")
            .addOption(OptionType.USER, "user", "Пользователь для бана", true)
            .addOption(OptionType.STRING, "reason", "Причина бана", false)
            .addOption(OptionType.INTEGER, "days", "Количество дней сообщений для удаления", false)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.BAN_MEMBERS))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val user = context.event.getOption("user")?.getAsUser() ?: return context.respond("Требуется указать пользователя.")
        val reason = context.event.getOption("reason")?.getAsString() ?: "Причина не указана"
        val days = (context.event.getOption("days")?.getAsInt() ?: 0).coerceIn(0, 7)
        guild.ban(user, days, TimeUnit.DAYS).reason(reason).queue(
            { context.respond("${user.asMention} был забанен.") },
            { context.respond("Не удалось забанить ${user.asMention}: ${it.message}") },
        )
    }
}