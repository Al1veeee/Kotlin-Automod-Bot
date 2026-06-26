# Commands

## Key 
| Symbol      | Meaning                        |
|-------------|--------------------------------|
| [Argument]  | Argument is not required.      |

## Admin
| Commands | Arguments | Description |
|----------|-----------|-------------|
| automod toggle | | Enable or disable automod |
| automod warnaction | action, [threshold], [duration] | Configure automatic warn action |
| antilink | | Toggle link filtering |
| antispam toggle | | Toggle spam detection |
| antispam config | [messages], [interval] | Configure spam threshold |
| setlog | channel | Set moderation log channel |
| status | | Show current automod configuration |

## Moderation
| Commands | Arguments | Description |
|----------|-----------|-------------|
| warn | user, reason | Add a warning to a user |
| warnings | user | Show warning history |
| clearwarns all | user | Clear all warnings |
| clearwarns one | user, warn_id | Remove one warning |
| kick | user, [reason] | Kick a member |
| ban | user, [reason], [days] | Ban a user |
| timeout | user, duration, [reason] | Timeout a member |
| unmute | user, [reason] | Remove timeout |

## Utility
| Commands | Arguments | Description |
|----------|-----------|-------------|
| help | | Show command groups |
| ping | | Show gateway latency |
| uptime | | Show bot uptime |
| botinfo | | Show bot info |
| serverinfo | | Show server info |
| userinfo | [target] | Show user info |
| avatar | [user] | Show avatar URL |
