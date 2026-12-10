# PrimeMenu Architecture

## Product responsibility
PrimeMenu is the GUI construction and presentation engine for the PRIME ecosystem. It owns menu definitions, inventory layouts, icons/items, titles, navigation between menus, click handling, placeholders, and configurable presentation.

It does not own feature logic belonging to another plugin. In particular, PrimeMenu must not implement teleportation, homes, warps, permission decisions, or destination safety.

## Core design
- A menu definition describes its title, size, item slots, display properties, and action identifiers.
- A renderer builds the Bukkit inventory from a validated definition.
- A click router maps a click to a registered action handler.
- Feature plugins register or expose actions through explicit integration contracts.
- Every action handler validates the sender and permissions at execution time.
- Unknown, malformed, or unavailable actions fail safely with useful diagnostics.
- Invalid menu definitions must not crash the entire plugin.

## P-NAVIGATION integration
P-NAVIGATION remains the authoritative navigation provider. PrimeMenu may display homes, warps, spawn, random teleport, and teleport-request controls. A click expresses intent only; P-NAVIGATION validates and executes the request.

The integration is optional. Without P-NAVIGATION, navigation entries are hidden/disabled or explain that the provider is unavailable; unrelated menus continue working. A small stable service contract will be added to PrimeAPI before this integration is implemented.

## Standalone behavior
PrimeMenu remains useful without P-NAVIGATION. Its generic menu engine and actions registered by other compatible plugins work independently.

## Development sequence
1. Lifecycle, configuration, logging, CI, and docs.
2. Safe generic menu definition and validation model.
3. Inventory rendering and click routing.
4. Configurable menu definitions and supported action types.
5. Optional PrimeAPI integration points and navigation examples.
6. Test permissions, malformed configuration, reload/lifecycle, and missing providers.
