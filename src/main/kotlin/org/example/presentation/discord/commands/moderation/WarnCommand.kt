package org.example.presentation.discord.commands.moderation

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.entities.Guild
import net.dv8tion.jda.api.entities.User
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.domain.model.GuildSettings
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.awt.Color
import java.time.Duration
import java.util.concurrent.TimeUnit

class WarnCommand : DiscordCommand {
    override val name = "warn"

    override fun definition(): CommandData =
        Commands.slash(name, "Выдать предупреждение пользователю")
            .addOption(OptionType.USER, "user", "Пользователь", true)
            .addOption(OptionType.STRING, "reason", "Причина предупреждения", true)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.MODERATE_MEMBERS))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val user = context.event.getOption("user")?.getAsUser()
            ?: return context.respond("Требуется указать пользователя.")
        val reason = context.event.getOption("reason")?.getAsString() ?: "Причина не указана"
        if (user.id == context.event.user.id || user.isBot) {
            context.respond("Вы не можете выдать предупреждение себе или боту.")
            return
        }

        val warnings = context.dependencies.warnings.add(guild.id, user.id, context.event.user.id, reason)
        context.respondEmbeds(
            context.embed(
                "Пользователь получил предупреждение",
                "${user.asMention} получил предупреждение от ${context.event.user.asMention}\nПричина: $reason\nВсего предупреждений: ${warnings.warnings.size}",
                Color(0xFEE75C),
            ),
        )

        val settings = context.dependencies.guildSettings.findOrCreate(guild.id)
        context.logToChannel(guild, settings, "Пользователь получил предупреждение", "${user.asTag}: $reason (${warnings.warnings.size} всего).")
        applyWarnAction(context, guild, user, warnings.warnings.size, settings)
    }
}

private fun applyWarnAction(
    context: CommandContext,
    guild: Guild,
    user: User,
    count: Int,
    settings: GuildSettings,
) {
    if (settings.warnAction == "none" || count < settings.warnThreshold) return
    guild.retrieveMember(user).queue { member ->
        val reason = "Автоматическое действие: достигнуто $count предупреждений"
        when (settings.warnAction) {
            "timeout" -> member.timeoutFor(Duration.ofMillis(settings.warnActionDuration)).reason(reason).queue {
                context.followUp("${user.asMention} достиг `$count` предупреждений и получил тайм-аут.")
            }
            "kick" -> guild.kick(member).reason(reason).queue {
                context.followUp("${user.asMention} достиг `$count` предупреждений и был исключён.")
            }
            "ban" -> guild.ban(user, 0, TimeUnit.DAYS).reason(reason).queue {
                context.followUp("${user.asMention} достиг `$count` предупреждений и был забанен.")
            }
        }
    }
}