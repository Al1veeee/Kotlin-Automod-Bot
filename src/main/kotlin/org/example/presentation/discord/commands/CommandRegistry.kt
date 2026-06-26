package org.example.presentation.discord.commands

import net.dv8tion.jda.api.interactions.commands.build.CommandData
import org.example.presentation.discord.commands.admin.AntiLinkCommand
import org.example.presentation.discord.commands.admin.AntiSpamCommand
import org.example.presentation.discord.commands.admin.AutomodCommand
import org.example.presentation.discord.commands.admin.SetLogCommand
import org.example.presentation.discord.commands.admin.StatusCommand
import org.example.presentation.discord.commands.general.AvatarCommand
import org.example.presentation.discord.commands.general.HelpCommand
import org.example.presentation.discord.commands.general.PingCommand
import org.example.presentation.discord.commands.general.UptimeCommand
import org.example.presentation.discord.commands.info.BotInfoCommand
import org.example.presentation.discord.commands.info.ServerInfoCommand
import org.example.presentation.discord.commands.info.UserInfoCommand
import org.example.presentation.discord.commands.moderation.BanCommand
import org.example.presentation.discord.commands.moderation.ClearWarningsCommand
import org.example.presentation.discord.commands.moderation.KickCommand
import org.example.presentation.discord.commands.moderation.TimeoutCommand
import org.example.presentation.discord.commands.moderation.UnmuteCommand
import org.example.presentation.discord.commands.moderation.WarnCommand
import org.example.presentation.discord.commands.moderation.WarningsCommand

class CommandRegistry(commands: List<DiscordCommand>) {
    private val commandsByName = commands.associateBy { it.name }

    fun find(name: String): DiscordCommand? = commandsByName[name]

    fun definitions(): List<CommandData> = commandsByName.values.map { it.definition() }

    companion object {
        fun default(): CommandRegistry =
            CommandRegistry(
                listOf(
                    HelpCommand(),
                    PingCommand(),
                    UptimeCommand(),
                    AvatarCommand(),
                    BotInfoCommand(),
                    ServerInfoCommand(),
                    UserInfoCommand(),
                    StatusCommand(),
                    SetLogCommand(),
                    AutomodCommand(),
                    AntiLinkCommand(),
                    AntiSpamCommand(),
                    WarnCommand(),
                    WarningsCommand(),
                    ClearWarningsCommand(),
                    KickCommand(),
                    BanCommand(),
                    TimeoutCommand(),
                    UnmuteCommand(),
                ),
            )
    }
}
