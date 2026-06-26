package org.example.presentation.discord.listeners

import net.dv8tion.jda.api.EmbedBuilder
import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.events.message.MessageReceivedEvent
import net.dv8tion.jda.api.hooks.ListenerAdapter
import org.example.application.moderation.LinkDetector
import org.example.application.moderation.SpamTracker
import org.example.domain.model.GuildSettings
import org.example.domain.repository.GuildSettingsRepository
import java.awt.Color
import java.time.Instant
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

class MessageModerationListener(
    private val guildSettings: GuildSettingsRepository,
    private val linkDetector: LinkDetector,
    private val spamTracker: SpamTracker,
) : ListenerAdapter() {
    override fun onMessageReceived(event: MessageReceivedEvent) {
        CompletableFuture.runAsync { handleMessage(event) }
    }

    private fun handleMessage(event: MessageReceivedEvent) {
        if (!event.isFromGuild || event.author.isBot) return
        val member = event.member ?: return
        if (member.hasPermission(Permission.ADMINISTRATOR)) return

        val settings = guildSettings.findOrCreate(event.guild.id)
        if (!settings.automodEnabled) return

        if (settings.antiLink && linkDetector.containsLink(event.message.contentRaw)) {
            event.message.delete().reason("Automod anti-link").queue()
            event.channel.sendMessage("${event.author.asMention}, ссылки на этом сервере запрещены.").queue {
                it.delete().queueAfter(5, TimeUnit.SECONDS)
            }
            log(event, settings, "Анти-ссылки", "${event.author.asTag} отправил ссылку в ${event.channel.asMention}.")
            return
        }

        if (settings.antiSpam) {
            val key = "${event.guild.id}:${event.author.id}"
            if (spamTracker.isSpamming(key, settings.spamThreshold, settings.spamInterval.toLong())) {
                event.message.delete().reason("Automod anti-spam").queue()
                spamTracker.clear(key)
                event.channel.sendMessage("${event.author.asMention}, не отправляй сообщения так быстро.").queue {
                    it.delete().queueAfter(5, TimeUnit.SECONDS)
                }
                log(event, settings, "Анти-спам", "${event.author.asTag} сработал на спам в ${event.channel.asMention}.")
            }
        }
    }

    private fun log(event: MessageReceivedEvent, settings: GuildSettings, title: String, description: String) {
        val channelId = settings.logChannelId ?: return
        val embed = EmbedBuilder()
            .setTitle(title)
            .setDescription(description)
            .setColor(Color(0xED4245))
            .setTimestamp(Instant.now())
            .build()
        event.guild.getTextChannelById(channelId)?.sendMessageEmbeds(embed)?.queue()
    }
}
