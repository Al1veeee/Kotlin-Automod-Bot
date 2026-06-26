package org.example.presentation.discord.commands.moderation

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand

class UnmuteCommand : DiscordCommand {
    override val name = "unmute"

    override fun definition(): CommandData =
        Commands.slash(name, "Снять тайм-аут с участника")
            .addOption(OptionType.USER, "user", "Пользователь, с которого нужно снять тайм-аут", true)
            .addOption(OptionType.STRING, "reason", "Причина", false)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.MODERATE_MEMBERS))

    override fun execute(context: CommandContext) {
        val member = context.event.getOption("user")?.getAsMember() ?: return context.respond("Требуется указать участника.")
        val reason = context.event.getOption("reason")?.getAsString() ?: "Причина не указана"
        member.removeTimeout().reason(reason).queue(
            { context.respond("Тайм-аут для ${member.asMention} снят.") },
            { context.respond("Не удалось снять тайм-аут: ${it.message}") },
        )
    }
}