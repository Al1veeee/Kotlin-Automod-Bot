package org.example.presentation.discord.commands.moderation

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.application.time.DurationFormatter
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.time.Duration

class TimeoutCommand : DiscordCommand {
    override val name = "timeout"

    override fun definition(): CommandData =
        Commands.slash(name, "Выдать пользователю тайм-аут на указанное время")
            .addOption(OptionType.USER, "user", "Пользователь для выдачи тайм-аута", true)
            .addOption(OptionType.STRING, "duration", "Длительность, например 10m, 1h, 7d", true)
            .addOption(OptionType.STRING, "reason", "Причина тайм-аута", false)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.MODERATE_MEMBERS))

    override fun execute(context: CommandContext) {
        val member = context.event.getOption("user")?.getAsMember()
            ?: return context.respond("Требуется указать участника.")
        val durationText = context.event.getOption("duration")?.getAsString() ?: "10m"
        val reason = context.event.getOption("reason")?.getAsString() ?: "Причина не указана"
        val duration = DurationFormatter.parse(durationText)?.coerceAtMost(Duration.ofDays(28))
        if (duration == null) {
            context.respond("Некорректная длительность. Используйте значения вроде `10m`, `1h`, `7d`.")
            return
        }
        member.timeoutFor(duration).reason(reason).queue(
            { context.respond("${member.asMention} получил тайм-аут на `${DurationFormatter.format(duration)}`.") },
            { context.respond("Не удалось выдать тайм-аут ${member.asMention}: ${it.message}") },
        )
    }
}