# Changelog

## 1.2.0

### Added
- Paginated home and warp inventories; entries beyond the first page are now accessible.
- Previous/next page controls and a configurable page indicator.
- Configurable decorative filler items for empty menu slots, with an enable switch.
- Page state is stored per open navigation inventory, so page navigation remains consistent.

### Changed
- Updated plugin version to 1.2.0.


## 1.1.0

### Added
- Config-driven menu layouts: titles, inventory sizes, item slots, materials, names and lore.
- Configurable item actions: open menu, open homes, open warps, close, player command and console command.
- `/menu reload` with the `primemenu.admin` permission.
- Configurable home and warp menu presentation.
- Inventory drag protection.

### Fixed
- Explicitly configured Maven source and resource directories to match the repository's `main/java` and `main/resources` layout. This ensures Maven compiles and packages the actual plugin sources and configuration.

### Compatibility
- Java 21, Paper 1.20.6 baseline.
- PrimeAPI and P-NAVIGATION remain optional at plugin load time.
- Reflection-only PrimeAPI integration is preserved.

## 1.0.1

### Added
- Initial /menu GUI with home and warp sections.
- Optional reflection-based PrimeAPI NavigationService bridge.
- Home and warp teleport actions are delegated to the active navigation provider.
- Permission node primemenu.open and /pmenu alias.

### Changed
- PrimeMenu acts strictly as a GUI consumer; navigation storage, permissions, safety checks, and teleportation remain provider responsibilities.
- Updated project version to 1.0.1.
