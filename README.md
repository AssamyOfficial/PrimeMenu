# PrimeMenu

**PrimeMenu** is the configurable GUI menu engine for the PRIME Minecraft ecosystem, developed by PrimeDev.

> **Development status:** project foundation only. The GUI engine and integrations are not implemented yet.

## Responsibility

PrimeMenu creates and manages GUI menus: layouts, items, buttons, titles, click routing, and configurable actions.

It does not own feature logic. For navigation menus, it sends player intent through the optional PrimeAPI navigation contract to the active provider:
- P-NAVIGATION is preferred when installed and initialized.
- PrimeX's built-in navigation module is the fallback when P-NAVIGATION is absent.

The active provider validates permissions, restrictions, cooldowns, destination safety, and executes the action. PrimeMenu never teleports players or stores homes/warps.

## Requirements

- Java 21
- Paper 1.20.6 baseline
- Maven for building

Other server platforms will be listed only after compatibility testing.

## Build

```bash
mvn -B -ntp clean verify
```

JAR: `target/prime-menu-1.0.0.jar`

## Support

- VK: https://vk.ru/pro100_3abei
- Telegram: https://t.me/pro100_3abei
- Discord server: https://discord.gg/hy5MCU4pa
- Discord username: `assamy_`
