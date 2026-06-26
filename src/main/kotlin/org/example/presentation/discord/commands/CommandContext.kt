package org.example.presentation.discord.commands

import net.dv8tion.jda.api.EmbedBuilder
import net.dv8tion.jda.api.entities.Guild
import net.dv8tion.jda.api.entities.MessageEmbed
import net.dv8tion.jda.api.events.interaction.command.SlashCommandInteractionEvent
import org.example.domain.model.GuildSettings
import org.example.presentation.discord.BotDependencies
import java.awt.Color
import java.time.Instant

class CommandContext(
    val event: SlashCommandInteractionEvent,
    val dependencies: BotDependencies,
) {
    fun respond(message: String) {
        event.hook.editOriginal(message).queue()
    }

    fun respondEmbeds(vararg embeds: MessageEmbed) {
        event.hook.editOriginalEmbeds(embeds.toList()).queue()
    }

    fun followUp(message: String) {
        event.hook.sendMessage(message).queue()
    }

    fun guildOrRespond(): Guild? {
        val guild = event.guild
        if (guild == null) {
            respond("Эту команду можно использовать только на сервере.")
        }
        return guild
    }

    fun logToChannel(guild: Guild, settings: GuildSettings, title: String, description: String) {
        val channelId = settings.logChannelId ?: return
        guild.getTextChannelById(channelId)?.sendMessageEmbeds(embed(title, description, Color(0xED4245)))?.queue()
    }

    fun onOff(value: Boolean): String = if (value) "включено" else "выключено"

    fun warnActionLabel(action: String): String =
        when (action) {
            "none" -> "нет действия"
            "timeout" -> "таймаут"
            "kick" -> "кик"
            "ban" -> "бан"
            else -> action
        }

    fun embed(title: String, description: String, color: Color): MessageEmbed =
        EmbedBuilder()
            .setTitle(title)
            .setDescription(description)
            .setColor(color)
            .setTimestamp(Instant.now())
            .build()
}
