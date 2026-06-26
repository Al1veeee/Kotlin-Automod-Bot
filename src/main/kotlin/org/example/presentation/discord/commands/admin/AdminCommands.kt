package org.example.presentation.discord.commands.admin

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import net.dv8tion.jda.api.interactions.commands.build.OptionData
import net.dv8tion.jda.api.interactions.commands.build.SubcommandData
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.awt.Color

class StatusCommand : DiscordCommand {
    override val name = "status"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "View automod configuration")
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.ADMINISTRATOR))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val settings = context.dependencies.guildSettings.findOrCreate(guild.id)
        context.respondEmbeds(
            context.embed(
                "Automod Status",
                "Automod: ${context.onOff(settings.automodEnabled)}\nAnti-link: ${context.onOff(settings.antiLink)}\nAnti-spam: ${context.onOff(settings.antiSpam)}\nSpam: ${settings.spamThreshold} messages / ${settings.spamInterval / 1000}s\nWarn action: ${settings.warnAction} at ${settings.warnThreshold} warns\nLog channel: ${settings.logChannelId?.let { "<#$it>" } ?: "not set"}",
                Color(0x57F287),
            ),
        )
    }
}

class SetLogCommand : DiscordCommand {
    override val name = "setlog"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Set moderation log channel")
            .addOption(OptionType.CHANNEL, "channel", "Log channel", true)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.ADMINISTRATOR))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val channel = context.event.getOption("channel")?.getAsChannel()
        if (channel == null) {
            context.respond("Channel is required.")
            return
        }
        context.dependencies.guildSettings.update(guild.id) { it.copy(logChannelId = channel.id) }
        context.respond("Log channel set to ${channel.asMention}.")
    }
}

class AutomodCommand : DiscordCommand {
    override val name = "automod"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Toggle automod and configure warning actions")
            .addSubcommands(
                SubcommandData("toggle", "Enable or disable automod"),
                SubcommandData("warnaction", "Configure action when warn threshold is reached")
                    .addOptions(
                        OptionData(OptionType.STRING, "action", "Action to take", true)
                            .addChoice("None", "none")
                            .addChoice("Timeout", "timeout")
                            .addChoice("Kick", "kick")
                            .addChoice("Ban", "ban"),
                        OptionData(OptionType.INTEGER, "threshold", "Warnings before action", false)
                            .setMinValue(1)
                            .setMaxValue(20),
                        OptionData(OptionType.INTEGER, "duration", "Timeout duration in minutes", false)
                            .setMinValue(1)
                            .setMaxValue(40320),
                    ),
            )
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.ADMINISTRATOR))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        when (context.event.subcommandName) {
            "toggle" -> {
                val settings = context.dependencies.guildSettings.update(guild.id) {
                    it.copy(automodEnabled = !it.automodEnabled)
                }
                context.respond("Automod is now ${context.onOff(settings.automodEnabled)}.")
            }
            "warnaction" -> {
                val action = context.event.getOption("action")?.getAsString() ?: "timeout"
                val threshold = context.event.getOption("threshold")?.getAsInt()
                val duration = context.event.getOption("duration")?.getAsInt()
                val settings = context.dependencies.guildSettings.update(guild.id) {
                    it.copy(
                        warnAction = action,
                        warnThreshold = threshold ?: it.warnThreshold,
                        warnActionDuration = duration?.times(60_000L) ?: it.warnActionDuration,
                    )
                }
                context.respond("Warn action: `${settings.warnAction}`, threshold: `${settings.warnThreshold}`.")
            }
        }
    }
}

class AntiLinkCommand : DiscordCommand {
    override val name = "antilink"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Toggle anti-link protection")
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.ADMINISTRATOR))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val settings = context.dependencies.guildSettings.update(guild.id) { it.copy(antiLink = !it.antiLink) }
        context.respond("Anti-link is now ${context.onOff(settings.antiLink)}.")
    }
}

class AntiSpamCommand : DiscordCommand {
    override val name = "antispam"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Toggle or configure anti-spam protection")
            .addSubcommands(
                SubcommandData("toggle", "Enable or disable anti-spam"),
                SubcommandData("config", "Configure spam detection")
                    .addOptions(
                        OptionData(OptionType.INTEGER, "messages", "Message threshold", false)
                            .setMinValue(2)
                            .setMaxValue(20),
                        OptionData(OptionType.INTEGER, "interval", "Time window in seconds", false)
                            .setMinValue(2)
                            .setMaxValue(30),
                    ),
            )
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.ADMINISTRATOR))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        when (context.event.subcommandName) {
            "toggle" -> {
                val settings = context.dependencies.guildSettings.update(guild.id) { it.copy(antiSpam = !it.antiSpam) }
                context.respond("Anti-spam is now ${context.onOff(settings.antiSpam)}.")
            }
            "config" -> {
                val messages = context.event.getOption("messages")?.getAsInt()
                val interval = context.event.getOption("interval")?.getAsInt()
                val settings = context.dependencies.guildSettings.update(guild.id) {
                    it.copy(
                        spamThreshold = messages ?: it.spamThreshold,
                        spamInterval = interval?.times(1000) ?: it.spamInterval,
                    )
                }
                context.respond("Anti-spam: `${settings.spamThreshold}` messages in `${settings.spamInterval / 1000}s`.")
            }
        }
    }
}
