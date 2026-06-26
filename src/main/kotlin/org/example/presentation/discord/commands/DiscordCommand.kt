package org.example.presentation.discord.commands

import net.dv8tion.jda.api.interactions.commands.build.CommandData

interface DiscordCommand {
    val name: String
    val ephemeral: Boolean
        get() = false

    fun definition(): CommandData

    fun execute(context: CommandContext)
}
