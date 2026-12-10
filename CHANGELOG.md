# Changelog

## 1.0.1

### Added
- Initial /menu GUI with home and warp sections.
- Optional reflection-based PrimeAPI NavigationService bridge.
- Home and warp teleport actions are delegated to the active navigation provider.
- Permission node primemenu.open and /pmenu alias.

### Changed
- PrimeMenu acts strictly as a GUI consumer; navigation storage, permissions, safety checks, and teleportation remain provider responsibilities.
- Updated project version to 1.0.1.

### Compatibility
- Java 21, Paper API 1.20.6 baseline.
- PrimeAPI and P-NAVIGATION remain optional at plugin load time.
