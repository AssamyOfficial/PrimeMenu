# PrimeMenu

**PrimeMenu** is the configurable GUI layer of the PRIME Minecraft ecosystem.

> Version: 1.2.0  
> Status: Configurable menu engine with optional PrimeAPI navigation integration.

## Features

- Configure menu titles, sizes, item slots, materials, names and lore in `config.yml`.
- Create additional menus and connect them with `open_menu` actions.
- Built-in home and warp menus powered by the active PrimeAPI NavigationService provider.
- Supported item actions: `homes`, `warps`, `open_menu`, `close`, `player_command`, `console_command`.
- Reload configuration with `/menu reload`.
- Paginated home and warp lists with configurable page controls.
- Optional decorative filler items for empty inventory slots.
- Inventory clicks and drags are blocked inside PrimeMenu inventories.

## Commands

- `/menu`, `/pmenu` — open the configured main menu.
- `/menu reload` — reload config.yml (permission: `primemenu.admin`).

Permissions:
- `primemenu.open` (default: true)
- `primemenu.admin` (default: op)

## Configuration example

```yaml
menus:
  main:
    title: "&b&lPRIME &8• &fГлавное меню"
    size: 27
    items:
      rules:
        slot: 13
        material: BOOK
        name: "&eПравила"
        lore:
          - "&7Открыть правила сервера"
        action: open_menu
        target: rules
  rules:
    title: "&bПравила"
    size: 27
    items:
      back:
        slot: 22
        material: ARROW
        name: "&eНазад"
        action: open_menu
        target: main
```

For command actions, use `player_command` or `console_command` with `target`. The `{player}` placeholder is replaced with the clicking player's name. Only trusted administrators should be allowed to edit console commands.

## Navigation integration

PrimeMenu consumes the optional PrimeAPI NavigationService through reflection:
- Reads home and warp entries from the active provider.
- Submits TELEPORT_HOME and TELEPORT_WARP actions to that provider.
- Does not store destinations, validate teleport safety, or teleport players itself.

PrimeAPI and NAVI remain optional at plugin load time. Without a registered provider, PrimeMenu still loads.

## Requirements and build

- Java 21
- Paper 1.20.6 baseline

```bash
mvn -B -ntp clean verify
```

JAR: `target/prime-menu-1.2.0.jar`
