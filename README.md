<div align="center">
  <img src="assets/PunisherX_Velocity_Bridge_mini.png" alt="PunisherX Proxy Bridge" width="240">
  <h1>PunisherX Proxy Bridge</h1>
  <p><strong>Network-wide PunisherX bans enforced on Velocity and BungeeCord proxies.</strong></p>

[![Build](https://github.com/SyntaxDevTeam/PunisherX-Proxy-Bridge/actions/workflows/buildexplorer.yml/badge.svg?branch=main)](https://github.com/SyntaxDevTeam/PunisherX-Proxy-Bridge/actions/workflows/buildexplorer.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

</div>

PunisherX Proxy Bridge is a companion to **[PunisherX](https://github.com/SyntaxDevTeam/PunisherX)**. PunisherX runs on your Paper/Folia or Spigot backends and records punishments. The bridge runs on the proxy and enforces active network-wide UUID and IP bans at login, on server transfers and periodically for connected players.

| Module | Proxy | Java | Artifact |
| --- | --- | --- | --- |
| [Velocity Bridge](punisherx-velocity-bridge/README.md) | Velocity 4 | 25+ | `PunisherX-Velocity-Bridge-<version>.jar` |
| [BungeeCord Bridge](punisherx-bungee-bridge/README.md) | BungeeCord | 21+ | `PunisherX-BungeeCord-Bridge-<version>.jar` |

Installation, configuration and troubleshooting: **[Wiki](docs/WIKI/EN/HOME.md)** ([polski](docs/WIKI/PL/HOME.md)).

## How it depends on PunisherX

The bridge has no code dependency on PunisherX. The two projects meet in the shared MySQL database:

- **PunisherX owns the `punishments` table** and its migrations.
- **The bridge only reads it** (`SELECT`) through a dedicated MySQL user. It never creates schema or writes events.
- Proxy enforcement covers active, network-scoped `BAN` and `BANIP` records. Future, expired, revoked and backend-local punishments are ignored.

A change to the `punishments` columns the bridge reads (`uuid`, `punishmentType`, `endTime`, `server`, `start`) is a breaking change for both projects. Release them together and update [tools/ci/bridge-schema.sql](tools/ci/bridge-schema.sql), the disposable schema used by the runtime tests here.

| Bridge | Requires PunisherX |
| --- | --- |
| 1.2.x | 1.9.0 or newer (SQL-authoritative enforcement) |

## Building

```bash
./gradlew buildAll
```

Build a single module with `./gradlew :punisherx-velocity-bridge:build` or `./gradlew :punisherx-bungee-bridge:build`. The JARs land in each module's `build/libs`.

The version for both modules is set in [build.gradle.kts](build.gradle.kts). CI follows the shared SyntaxDevTeam contract described in [tools/ci/README.md](tools/ci/README.md).

## Links

**[Wiki (EN)](docs/WIKI/EN/HOME.md)** · **[Wiki (PL)](docs/WIKI/PL/HOME.md)** · **[Changelog](CHANGELOG.md)** · **[PunisherX](https://github.com/SyntaxDevTeam/PunisherX)** · **[Admin guide (EN)](https://github.com/SyntaxDevTeam/PunisherX/blob/main/docs/WIKI/EN/ADMIN-GUIDE.md)** · **[Discord](https://discord.gg/Zk6mxv7eMh)**

Licensed under the **[MIT License](LICENSE)**. Created by **SyntaxDevTeam**.
