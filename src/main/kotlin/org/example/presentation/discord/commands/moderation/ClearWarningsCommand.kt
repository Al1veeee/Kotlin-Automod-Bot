package org.example.presentation.discord.commands.moderation

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand

class ClearWarningsCommand : DiscordCommand {
    override val name = "clearwarns"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Очистить предупреждения пользователя")
            .addSubcommands(
                SubcommandData("all", "Удалить все предупреждения")
                    .addOption(OptionType.USER, "user", "Пользователь", true),
                SubcommandData("one", "Удалить предупреждение по ID")
                    .addOption(OptionType.USER, "user", "Пользователь", true)
                    .addOption(OptionType.STRING, "warn_id", "ID предупреждения", true),
            )
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.MODERATE_MEMBERS))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val user = context.event.getOption("user")?.getAsUser() ?: return context.respond("Требуется указать пользователя.")
        when (context.event.subcommandName) {
            "all" -> {
                val count = context.dependencies.warnings.clearAll(guild.id, user.id)
                context.respond("Удалено `$count` предупреждений для ${user.asMention}.")
            }
            "one" -> {
                val warnId = context.event.getOption("warn_id")?.getAsString()
                    ?: return context.respond("Требуется указать warn_id.")
                val removed = context.dependencies.warnings.clearOne(guild.id, user.id, warnId)
                context.respond(if (removed) "Предупреждение `$warnId` удалено." else "Предупреждение `$warnId` не найдено.")
            }
        }
    }
}