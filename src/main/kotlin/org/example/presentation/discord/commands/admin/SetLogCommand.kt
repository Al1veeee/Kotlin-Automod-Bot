package org.example.presentation.discord.commands.admin

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.OptionType
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand

class SetLogCommand : DiscordCommand {
    override val name = "setlog"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Установить канал для журнала модерации")
            .addOption(OptionType.CHANNEL, "channel", "Канал журнала", true)
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.ADMINISTRATOR))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val channel = context.event.getOption("channel")?.getAsChannel()

        if (channel == null) {
            context.respond("Необходимо указать канал.")
            return
        }

        context.dependencies.guildSettings.update(guild.id) {
            it.copy(logChannelId = channel.id)
        }

        context.respond("Канал журнала модерации установлен: ${channel.asMention}.")
    }
}