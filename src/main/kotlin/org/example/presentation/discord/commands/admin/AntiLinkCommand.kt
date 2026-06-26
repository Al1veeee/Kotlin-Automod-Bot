package org.example.presentation.discord.commands.admin

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand

class AntiLinkCommand : DiscordCommand {
    override val name = "antilink"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Защита от ссылок")
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.ADMINISTRATOR))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val settings = context.dependencies.guildSettings.update(guild.id) { it.copy(antiLink = !it.antiLink) }
        context.respond("Защита от ссылок в режиме: ${context.onOff(settings.antiLink)}.")
    }
}