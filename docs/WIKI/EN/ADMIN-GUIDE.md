# Administrator guide

[Wiki home](HOME.md) · [Troubleshooting](TROUBLESHOOTING.md) · [Polski](../PL/ADMIN-GUIDE.md)

## Installation

1. Install PunisherX on every backend and point all of them at the same MySQL/MariaDB database. Set `server: network` on the backends for punishments that should apply across the network. See the [PunisherX administrator guide](https://github.com/SyntaxDevTeam/PunisherX/blob/main/docs/WIKI/EN/ADMIN-GUIDE.md).
2. Create a read-only database account for the proxy (below).
3. Place the bridge JAR for your proxy in the proxy's `plugins/` directory and start the proxy once. It generates `bridge.properties`.
4. Fill in `bridge.properties` and restart the proxy.

On Velocity, the first startup downloads SyntaxDB, HikariCP, MySQL Connector/J and Protobuf into `plugins/punisherxbridge/lib/`. The proxy needs HTTPS access to Maven Central and the SyntaxDevTeam snapshot repository for that. The BungeeCord bridge bundles its libraries.

## Database account

The bridge only reads the `punishments` table. Give it its own account with `SELECT` on that table; do not use MySQL `root` or the backend's credentials. Run as a database administrator, replacing the host and password:

```sql
CREATE USER 'punisherx_proxy'@'proxy-host' IDENTIFIED BY 'strong-private-password';
GRANT SELECT ON punisherx.punishments TO 'punisherx_proxy'@'proxy-host';
```

PunisherX creates and migrates the table. The bridge never creates schema or writes data.

## Configuration

| Proxy | File |
| --- | --- |
| Velocity | `plugins/punisherxbridge/bridge.properties` |
| BungeeCord | `plugins/PunisherXBridge/bridge.properties` |

```properties
host=localhost
port=3306
database=punisherx
username=punisherx_proxy
password=replace_with_your_read_only_password
poll-interval-ms=1000
bedrock.enabled=true
bedrock.linked-accounts.synchronize-punishments=false
bedrock.shared-ip-threshold=5
```

| Setting | Meaning |
| --- | --- |
| `host` / `port` | Address of the shared MySQL server. Use `localhost` if MySQL runs on the proxy host. Default port: 3306. On Velocity a blank `host` is a configuration error. |
| `database` | Database that holds the PunisherX `punishments` table. Must match the backends' `database.sql.*` settings. |
| `username` / `password` | The read-only proxy account. Write the password without quotes and a literal backslash as `\\`. |
| `poll-interval-ms` | How often connected players are rechecked, in milliseconds. Default 1000; values below 200 are raised to 200. |

Restart the proxy after every change to this file.

## Geyser, Floodgate and linked accounts

Both bridges work without Bedrock plugins. The `bedrock.enabled` switch enables detection through the local [Geyser API](https://geysermc.org/wiki/geyser/api/) and [Floodgate API](https://geysermc.org/wiki/floodgate/api/). With remote Geyser, install Floodgate on the proxy to obtain link data. Standard UUID and IP enforcement remains active when detection is disabled.

To check linked bans, set `bedrock.linked-accounts.synchronize-punishments=true` on an online-mode proxy with local Floodgate. For consistent enforcement, also enable `integration.bedrock.linked-accounts.synchronize-punishments` in PunisherX on the backends. These switches are independent. Linked checks stay inactive on an offline-mode proxy or without the Floodgate API.

When Bedrock account B connects under Java UUID J, the bridge checks J and the connection IP. If Floodgate confirms both IDs for this session and the option is enabled, the bridge also checks active network BAN records for B at login, during transfers and during periodic reconciliation. Unlinking or a separate Java login does not inherit a previous session’s link. Revoke a ban on B using B’s UUID. The bridge never copies records or persists links. Backends enforce mutes.

If the profile becomes available after login, the next reconciliation can detect the linked ban. BungeeCord uses the last SQL snapshot during transfers and rechecks the link before disconnecting. An optional API failure leaves standard UUID and IP checks in place. SQL outages block new sessions and transfers.

The `bedrock.shared-ip-threshold` setting counts simultaneous accounts using the same address. When at least one is a detected Bedrock client, the bridge warns at most once every five minutes without logging the address. Set it to `0` to disable warnings. Check Geyser forwarding and shared NAT before issuing BANIP. Warnings never link accounts or exempt IPs from enforcement. The bridge checks both compressed and expanded IPv6 forms.

## How enforcement works

1. A backend commits a punishment to the `punishments` table.
2. At login and before a backend transfer the proxy checks current SQL state and denies players with an active network ban. BungeeCord checks transfers against its latest background snapshot so JDBC never blocks the connection thread.
3. Every `poll-interval-ms` each proxy rechecks its connected players in bounded batches and disconnects those with an active network ban. A newly banned, already connected player can stay up to one interval.
4. Lifting or expiring a ban stops enforcement on the next check.

Each proxy reads the database independently, so several proxies can share one database. If the database is unavailable or the bridge cannot verify access, new logins and transfers are denied with a retry message. Existing sessions are not disconnected because of an outage. The bridge reconnects without a proxy restart.

The disconnect screen shows the punishment type, reason and remaining time, or that the ban is permanent.

## Upgrades

Back up the database before upgrading. Upgrade the bridge together with PunisherX on the backends when the [changelog](../../../CHANGELOG.md) says so; see the compatibility table on the [home page](HOME.md).

**Bridge 1.2.0 is a critical security update.** Older bridges, BungeeCord in particular, acted on `punisherx:bridge` plugin messages that a client could forge to disconnect players. Current bridges ignore that channel; only SQL records count. They also no longer need the `bridge_events` table or write and schema permissions, so you can reduce the proxy account to `SELECT` on `punishments`.
