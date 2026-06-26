package org.example.domain.model

import java.util.Date

data class Warn(
    val guildId: String,
    val userId: String,
    val warnings: List<Warning> = emptyList(),
) {
    data class Warning(
        val warnId: String,
        val modId: String,
        val reason: String,
        val date: Date = Date(),
    )
}
