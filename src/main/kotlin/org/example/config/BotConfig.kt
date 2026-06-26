package org.example.config

import io.github.cdimascio.dotenv.Dotenv
import java.util.Properties

data class BotConfig(
    val discordToken: String,
    val mongoUri: String,
    val ownerId: String?,
    val databaseName: String,
) {
    companion object {
        fun load(): BotConfig {
            val dotenv = Dotenv.configure().ignoreIfMissing().load()
            val properties = Properties()
            BotConfig::class.java.classLoader.getResourceAsStream("bot.properties")?.use(properties::load)

            fun value(name: String): String? = System.getenv(name) ?: dotenv.get(name)

            val token = value("DISCORD_TOKEN")
                ?: error("DISCORD_TOKEN is missing in environment or .env")
            val mongoUri = value("MONGO_URI")
                ?: error("MONGO_URI is missing in environment or .env")
            require(!mongoUri.contains(".query.mongodb.net", ignoreCase = true)) {
                "MONGO_URI points to an Atlas SQL endpoint. Use the standard MongoDB driver connection string from Atlas, usually mongodb+srv://...@<cluster>.mongodb.net/<database>?retryWrites=true&w=majority"
            }

            return BotConfig(
                discordToken = token,
                mongoUri = mongoUri,
                ownerId = value("OWNER_ID") ?: properties.getProperty("ownerId"),
                databaseName = value("MONGO_DATABASE") ?: "automod_bot",
            )
        }
    }
}
