package org.example.presentation.discord.commands.moderation

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.entities.Guild
import net.dv8tion.jda.api.entities.User
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData
import org.example.application.time.DurationFormatter
import org.example.domain.model.GuildSettings
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.awt.Color
import java.time.Duration
import java.util.concurrent.TimeUnit

class WarnCommand : DiscordCommand {
    override val name = "warn"

    override fun definition(): CommandData =
        Commands.slash(name, "Issue a warning to a user")
            .addOption(OptionType.USER, "user", "User to warn", true)
            .addOption(OptionType.STRING, "reason", "Warning reason", true)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.MODERATE_MEMBERS))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val user = context.event.getOption("user")?.getAsUser() ?: return context.respond("User is required.")
        val reason = context.event.getOption("reason")?.getAsString() ?: "No reason provided"
        if (user.id == context.event.user.id || user.isBot) {
            context.respond("You cannot warn yourself or a bot.")
            return
        }

        val warnings = context.dependencies.warnings.add(guild.id, user.id, context.event.user.id, reason)
        context.respondEmbeds(
            context.embed(
                "Member Warned",
                "${user.asMention} warned by ${context.event.user.asMention}\nReason: $reason\nTotal warnings: ${warnings.warnings.size}",
                Color(0xFEE75C),
            ),
        )

        val settings = context.dependencies.guildSettings.findOrCreate(guild.id)
        context.logToChannel(guild, settings, "User Warned", "${user.asTag}: $reason (${warnings.warnings.size} total).")
        applyWarnAction(context, guild, user, warnings.warnings.size, settings)
    }
}

class WarningsCommand : DiscordCommand {
    override val name = "warnings"

    override fun definition(): CommandData =
        Commands.slash(name, "View a user's warnings")
            .addOption(OptionType.USER, "user", "User to check", true)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.MODERATE_MEMBERS))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val user = context.event.getOption("user")?.getAsUser() ?: return context.respond("User is required.")
        val warnings = context.dependencies.warnings.find(guild.id, user.id).warnings
        val description = if (warnings.isEmpty()) {
            "This user has no warnings."
        } else {
            warnings.takeLast(10).joinToString("\n") {
                "`#${it.warnId}` ${it.reason} by <@${it.modId}>"
            }
        }
        context.respondEmbeds(context.embed("Warnings for ${user.asTag}", description, Color(0xFEE75C)))
    }
}

class ClearWarningsCommand : DiscordCommand {
    override val name = "clearwarns"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Clear warnings for a user")
            .addSubcommands(
                SubcommandData("all", "Clear all warnings")
                    .addOption(OptionType.USER, "user", "User to clear", true),
                SubcommandData("one", "Remove warning by ID")
                    .addOption(OptionType.USER, "user", "User", true)
                    .addOption(OptionType.STRING, "warn_id", "Warning ID", true),
            )
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.MODERATE_MEMBERS))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val user = context.event.getOption("user")?.getAsUser() ?: return context.respond("User is required.")
        when (context.event.subcommandName) {
            "all" -> {
                val count = context.dependencies.warnings.clearAll(guild.id, user.id)
                context.respond("Cleared `$count` warnings for ${user.asMention}.")
            }
            "one" -> {
                val warnId = context.event.getOption("warn_id")?.getAsString() ?: return context.respond("warn_id is required.")
                val removed = context.dependencies.warnings.clearOne(guild.id, user.id, warnId)
                context.respond(if (removed) "Removed warning `$warnId`." else "Warning `$warnId` was not found.")
            }
        }
    }
}

class KickCommand : DiscordCommand {
    override val name = "kick"

    override fun definition(): CommandData =
        Commands.slash(name, "Kick a member from the server")
            .addOption(OptionType.USER, "user", "User to kick", true)
            .addOption(OptionType.STRING, "reason", "Kick reason", false)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.KICK_MEMBERS))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val user = context.event.getOption("user")?.getAsUser() ?: return context.respond("User is required.")
        val reason = context.event.getOption("reason")?.getAsString() ?: "No reason provided"
        guild.kick(user).reason(reason).queue(
            { context.respond("${user.asMention} was kicked.") },
            { context.respond("Failed to kick ${user.asMention}: ${it.message}") },
        )
    }
}

class BanCommand : DiscordCommand {
    override val name = "ban"

    override fun definition(): CommandData =
        Commands.slash(name, "Ban a member from the server")
            .addOption(OptionType.USER, "user", "User to ban", true)
            .addOption(OptionType.STRING, "reason", "Ban reason", false)
            .addOption(OptionType.INTEGER, "days", "Days of messages to delete", false)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.BAN_MEMBERS))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val user = context.event.getOption("user")?.getAsUser() ?: return context.respond("User is required.")
        val reason = context.event.getOption("reason")?.getAsString() ?: "No reason provided"
        val days = (context.event.getOption("days")?.getAsInt() ?: 0).coerceIn(0, 7)
        guild.ban(user, days, TimeUnit.DAYS).reason(reason).queue(
            { context.respond("${user.asMention} was banned.") },
            { context.respond("Failed to ban ${user.asMention}: ${it.message}") },
        )
    }
}

class TimeoutCommand : DiscordCommand {
    override val name = "timeout"

    override fun definition(): CommandData =
        Commands.slash(name, "Timeout a member for a duration")
            .addOption(OptionType.USER, "user", "User to timeout", true)
            .addOption(OptionType.STRING, "duration", "Duration like 10m, 1h, 7d", true)
            .addOption(OptionType.STRING, "reason", "Timeout reason", false)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.MODERATE_MEMBERS))

    override fun execute(context: CommandContext) {
        val member = context.event.getOption("user")?.getAsMember() ?: return context.respond("Member is required.")
        val durationText = context.event.getOption("duration")?.getAsString() ?: "10m"
        val reason = context.event.getOption("reason")?.getAsString() ?: "No reason provided"
        val duration = DurationFormatter.parse(durationText)?.coerceAtMost(Duration.ofDays(28))
        if (duration == null) {
            context.respond("Invalid duration. Use values like `10m`, `1h`, `7d`.")
            return
        }
        member.timeoutFor(duration).reason(reason).queue(
            { context.respond("${member.asMention} timed out for `${DurationFormatter.format(duration)}`.") },
            { context.respond("Failed to timeout ${member.asMention}: ${it.message}") },
        )
    }
}

class UnmuteCommand : DiscordCommand {
    override val name = "unmute"

    override fun definition(): CommandData =
        Commands.slash(name, "Remove timeout from a member")
            .addOption(OptionType.USER, "user", "User to unmute", true)
            .addOption(OptionType.STRING, "reason", "Reason", false)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.MODERATE_MEMBERS))

    override fun execute(context: CommandContext) {
        val member = context.event.getOption("user")?.getAsMember() ?: return context.respond("Member is required.")
        val reason = context.event.getOption("reason")?.getAsString() ?: "No reason provided"
        member.removeTimeout().reason(reason).queue(
            { context.respond("Timeout removed from ${member.asMention}.") },
            { context.respond("Failed to remove timeout: ${it.message}") },
        )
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
        val reason = "Auto-action: reached $count warnings"
        when (settings.warnAction) {
            "timeout" -> member.timeoutFor(Duration.ofMillis(settings.warnActionDuration)).reason(reason).queue {
                context.followUp("${user.asMention} reached `$count` warnings and was timed out.")
            }
            "kick" -> guild.kick(member).reason(reason).queue {
                context.followUp("${user.asMention} reached `$count` warnings and was kicked.")
            }
            "ban" -> guild.ban(user, 0, TimeUnit.DAYS).reason(reason).queue {
                context.followUp("${user.asMention} reached `$count` warnings and was banned.")
            }
        }
    }
}
