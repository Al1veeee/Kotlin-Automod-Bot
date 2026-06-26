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

class AutomodCommand : DiscordCommand {
    override val name = "automod"
    override val ephemeral = true

    override fun definition(): CommandData =
        Commands.slash(name, "Управление автомодерацией")
            .addSubcommands(
                SubcommandData("toggle", "Включить или отключить автомодерацию"),
                SubcommandData("warnaction", "Настроить действие при достижении лимита предупреждений")
                    .addOptions(
                        OptionData(OptionType.STRING, "action", "Выберите действие", true)
                            .addChoice("Нет", "none")
                            .addChoice("Тайм-аут", "timeout")
                            .addChoice("Исключить", "kick")
                            .addChoice("Заблокировать", "ban"),
                        OptionData(OptionType.INTEGER, "Количество", "Количество предупреждений до применения действия", false)
                            .setMinValue(1)
                            .setMaxValue(20),
                        OptionData(OptionType.INTEGER, "Длительность", "Длительность тайм-аута (в минутах)", false)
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
                context.respond("Автомодерация теперь ${context.onOff(settings.automodEnabled)}.")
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

                val actionName = when (settings.warnAction) {
                    "none" -> "Нет"
                    "timeout" -> "Тайм-аут"
                    "kick" -> "Исключить"
                    "ban" -> "Заблокировать"
                    else -> settings.warnAction
                }

                context.respond(
                    "Действие при достижении лимита предупреждений: `$actionName`, порог: `${settings.warnThreshold}`."
                )
            }
        }
    }
}