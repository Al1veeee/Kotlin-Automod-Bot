package org.example.presentation.discord.commands.moderation

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.awt.Color

class WarningsCommand : DiscordCommand {
    override val name = "warnings"

    override fun definition(): CommandData =
        Commands.slash(name, "Просмотреть предупреждения пользователя")
            .addOption(OptionType.USER, "user", "Пользователь для проверки", true)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.MODERATE_MEMBERS))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val user = context.event.getOption("user")?.getAsUser() ?: return context.respond("Требуется указать пользователя.")
        val warnings = context.dependencies.warnings.find(guild.id, user.id).warnings
        val description = if (warnings.isEmpty()) {
            "У этого пользователя нет предупреждений."
        } else {
            warnings.takeLast(10).joinToString("\n") {
                "`#${it.warnId}` ${it.reason} — выдал <@${it.modId}>"
            }
        }
        context.respondEmbeds(
            context.embed(
                "Предупреждения пользователя ${user.asTag}", description, Color(0xFEE75C),
            ),
        )
    }
}