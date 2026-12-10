# PrimeMenu Architecture

## Product responsibility

PrimeMenu is the GUI construction and presentation engine for the PRIME ecosystem. It owns menu definitions, inventory layouts, icons/items, titles, menu navigation, click handling, placeholders, and configurable presentation.

It does not own feature logic belonging to another plugin. In particular, PrimeMenu must not implement teleportation, homes, warps, permission decisions, persistent navigation data, or destination safety.

## Core design

- A menu definition describes its title, size, item slots, display properties, and action identifiers.
- A renderer builds the Bukkit inventory from a validated definition.
- A click router maps a click to a registered action handler.
- Feature plugins register or expose actions through explicit integration contracts.
- Every action handler validates the sender and permissions at execution time.
- Unknown, malformed, or unavailable actions fail safely with useful diagnostics.
- Invalid menu definitions must not crash the entire plugin.

## Navigation integration

PrimeMenu is a client of the active navigation provider; it is never a navigation provider itself.

- P-NAVIGATION is preferred when installed and successfully initialized.
- If P-NAVIGATION is absent, PrimeX's built-in navigation module is the fallback provider.
- Both providers implement the same navigation specification and expose the same supported actions and result semantics.
- PrimeMenu sends player intent through the optional PrimeAPI navigation contract. The active provider performs permission checks, restrictions, cooldown/warmup handling, destination safety checks, data access, and teleport execution.
- A GUI click must never bypass command-level or provider-level authorization.
- If no compatible provider is available, navigation menu entries are hidden/disabled or explain that navigation is unavailable; unrelated menus continue working.

PrimeMenu must not copy navigation code from PrimeX or P-NAVIGATION.

## Standalone behavior

PrimeMenu remains useful without PrimeX, P-NAVIGATION, or PrimeAPI. Its generic menu engine and actions registered by other compatible plugins work independently.

## Development sequence

1. Lifecycle, configuration, logging, CI, and docs.
2. Safe generic menu definition and validation model.
3. Inventory rendering and click routing.
4. Configurable menu definitions and supported action types.
5. Optional PrimeAPI integration points and navigation examples.
6. Test permissions, malformed configuration, reload/lifecycle, provider selection, and missing providers.
