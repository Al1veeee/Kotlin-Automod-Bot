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

class AntiSpamCommand : DiscordCommand {
    override val name = "antispam"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Переключение конфигурации защиты от спама")
            .addSubcommands(
                SubcommandData("toggle", "Включение или выключение"),
                SubcommandData("config", "Настройка конфига")
                    .addOptions(
                        OptionData(OptionType.INTEGER, "messages", "Допустимое количество сообщений", false)
                            .setMinValue(2)
                            .setMaxValue(20),
                        OptionData(OptionType.INTEGER, "interval", "Интервал между сообщениями", false)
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
                context.respond("Защита от спама в режиме: ${context.onOff(settings.antiSpam)}.")
            }
            "config" -> {
                val messages = context.event.getOption("Сообщения")?.getAsInt()
                val interval = context.event.getOption("Интервал")?.getAsInt()
                val settings = context.dependencies.guildSettings.update(guild.id) {
                    it.copy(
                        spamThreshold = messages ?: it.spamThreshold,
                        spamInterval = interval?.times(1000) ?: it.spamInterval,
                    )
                }
                context.respond("Защита от спама: `${settings.spamThreshold}` сообщений в `${settings.spamInterval / 1000}s`.")
            }
        }
    }
}