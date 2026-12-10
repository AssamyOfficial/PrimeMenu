# PrimeMenu

**PrimeMenu** is the GUI layer of the PRIME Minecraft ecosystem.

> Version: 1.0.1  
> Status: Navigation GUI foundation with optional PrimeAPI integration.

## Responsibility

PrimeMenu owns the user interface only: inventory menus, visual layout, buttons, and click routing.

For navigation menus it consumes the optional PrimeAPI NavigationService:
- Reads home and warp entries from the active provider.
- Submits TELEPORT_HOME and TELEPORT_WARP actions to that provider.
- Does not store destinations, validate teleport safety, or teleport players itself.

P-NAVIGATION (NAVI) is the current navigation provider. PrimeAPI and NAVI are optional at load time; without a registered provider, PrimeMenu still loads and displays a clear unavailable state.

## Commands

- /menu, /pmenu — open the PRIME menu.

Permission: primemenu.open (default: true).

## Requirements

- Java 21
- Paper 1.20.6 baseline
- PrimeAPI + a compatible navigation provider for homes/warps functionality

## Build

```bash
mvn -B -ntp clean verify
```

JAR: target/prime-menu-1.0.1.jar

## Compatibility

PrimeMenu uses reflection to resolve PrimeAPI at runtime and has no hard compile-time PrimeAPI dependency. This keeps the plugin loadable on servers without PrimeAPI.
