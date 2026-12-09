# PunisherX Proxy Bridge Wiki

This Wiki describes the current `main` branch. Check the [changelog](../../../CHANGELOG.md) for changes in a particular release.

PunisherX Proxy Bridge enforces [PunisherX](https://github.com/SyntaxDevTeam/PunisherX) network bans on Velocity and BungeeCord proxies. PunisherX runs on the Paper/Folia or Spigot backends and records punishments in a shared MySQL database. The bridge runs on the proxy, reads active network-wide `BAN` and `BANIP` records and keeps banned players off the whole network.

## Start here

| Topic | Guide |
| --- | --- |
| Installation, configuration and upgrades | [Administrator guide](ADMIN-GUIDE.md) |
| Connection errors and bans that do not apply | [Troubleshooting](TROUBLESHOOTING.md) |
| Backend plugin: punishments, scopes, commands | [PunisherX Wiki](https://github.com/SyntaxDevTeam/PunisherX/blob/main/docs/WIKI/EN/HOME.md) |

## What the bridge enforces

| Check | When |
| --- | --- |
| Active network `BAN` by UUID | At login, before a backend transfer and periodically for connected players |
| Active network `BANIP` by address | At login, before a backend transfer and periodically for connected players |

Backend-local (for example `server: survival`), future, expired and revoked punishments are never enforced by the proxy. Mute, warn, jail and other punishments stay with PunisherX on the backends.

## Platforms

| Proxy | Artifact | Java |
| --- | --- | --- |
| Velocity 4 | `PunisherX-Velocity-Bridge-<version>.jar` | 25+ |
| BungeeCord | `PunisherX-BungeeCord-Bridge-<version>.jar` | 21+ |

Both need PunisherX on every backend and a MySQL/MariaDB database shared by the backends and the proxy.

| Bridge | Requires PunisherX |
| --- | --- |
| 1.2.x | 1.9.0 or newer |

Download from [GitHub Releases](https://github.com/SyntaxDevTeam/PunisherX-Proxy-Bridge/releases). Development builds come from successful [workflow runs](https://github.com/SyntaxDevTeam/PunisherX-Proxy-Bridge/actions/workflows/buildexplorer.yml).

[Polski](../PL/HOME.md) · [Discord support](https://discord.gg/Zk6mxv7eMh) · [MIT License](../../../LICENSE)
