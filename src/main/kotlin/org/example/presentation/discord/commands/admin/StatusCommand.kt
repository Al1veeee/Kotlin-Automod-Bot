package org.example.presentation.discord.commands.admin

import net.dv8tion.jda.api.Permission
import net.dv8tion.jda.api.interactions.commands.DefaultMemberPermissions
import net.dv8tion.jda.api.interactions.commands.build.CommandData
import net.dv8tion.jda.api.interactions.commands.build.Commands
import org.example.presentation.discord.commands.CommandContext
import org.example.presentation.discord.commands.DiscordCommand
import java.awt.Color

class StatusCommand : DiscordCommand {
    override val name = "status"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Просмотр настроек автомодерации")
            .setDefaultPermissions(DefaultMemberPermissions.enabledFor(Permission.ADMINISTRATOR))

    override fun execute(context: CommandContext) {
        val guild = context.guildOrRespond() ?: return
        val settings = context.dependencies.guildSettings.findOrCreate(guild.id)
        context.respondEmbeds(
            context.embed(
                "Статус автомодерации",
                "Автомодерация: ${context.onOff(settings.automodEnabled)}\n" +
                        "Защита от ссылок: ${context.onOff(settings.antiLink)}\n" +
                        "Защита от спама: ${context.onOff(settings.antiSpam)}\n" +
                        "Спам: ${settings.spamThreshold} сообщений / ${settings.spamInterval / 1000} сек.\n" +
                        "Действие при предупреждениях: ${settings.warnAction} после ${settings.warnThreshold} предупреждений\n" +
                        "Канал журнала: ${settings.logChannelId?.let { "<#$it>" } ?: "не установлен"}",
                Color(0x57F287),
            ),
        )
    }
}