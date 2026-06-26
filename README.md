# ModeratorBot

Kotlin Discord moderation bot built on JDA, MongoDB, and Gradle.

## Architecture

The project follows a Clean Architecture-style package layout:

| Package | Responsibility |
|---------|----------------|
| `org.example.domain` | Core models and repository interfaces |
| `org.example.application` | Framework-independent services and helpers |
| `org.example.infrastructure` | External adapters, currently MongoDB |
| `org.example.presentation.discord` | JDA bot, listeners, slash commands |
| `org.example.config` | Environment and resource configuration |

## Adding Commands

1. Add a class implementing `DiscordCommand` under `presentation/discord/commands/<category>`.
2. Register it in `CommandRegistry.default()`.
3. Keep Discord API code inside presentation classes.
4. Put reusable business logic into `application` and data contracts into `domain`.

## Run

Create `.env` from `.env.example`, then run:

```powershell
.\gradlew.bat run
```

`MONGO_URI` must be a normal MongoDB driver connection string, not an Atlas SQL endpoint.
