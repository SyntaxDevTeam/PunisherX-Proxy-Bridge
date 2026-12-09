# PunisherX Proxy Bridge Changelog

Changes to the [Velocity Bridge](punisherx-velocity-bridge/README.md) and [BungeeCord Bridge](punisherx-bungee-bridge/README.md) since `1.1.2-R0.1-SNAPSHOT`, followed by historical entries from the main PunisherX changelog. Both modules share the bridge version set in the root `build.gradle.kts`.

## 1.2.1-R0.1-SNAPSHOT — current

### Functional changes

- **Velocity.** Startup logs show the resolved MySQL host, port and configuration path. The bridge reports a configuration error if the host is blank or the port is invalid (2026-11-18).

### Technical changes

- **Both bridges.** Moved from the PunisherX monorepo to the standalone [PunisherX-Proxy-Bridge](https://github.com/SyntaxDevTeam/PunisherX-Proxy-Bridge) repository, with the history of both modules preserved. Released independently of PunisherX; compatibility is defined by the shared `punishments` table (2026-12-09).
- **Velocity.** The tested JAR dropped from 26.8 MB to 1.96 MB (2026-11-27). Libby 1.3.2 downloads SyntaxDB Core, HikariCP, MySQL Connector/J and Protobuf before the first database connection and caches them in the plugin data directory under `lib/`. First startup with an empty cache requires HTTPS access to Maven Central and the SyntaxDevTeam snapshot repository. The Gradle build checks that the JAR stays below Hangar's 10 MB limit.
- **Velocity.** Runtime tests on Velocity 4.3.1 with MariaDB verified downloads from an empty cache, ban enforcement, real TCP login denials, graceful pool shutdown and recovery after a database startup failure.

### Bug fixes

- **Velocity.** The bridge verifies that it can read `punishments` before allowing logins and transfers. If SQL is unavailable at startup, it denies access while retrying and resumes checks without a proxy restart once the database is reachable (2026-11-18).
- **Velocity.** Fixed reading `bridge.properties` when the file starts with a UTF-8 byte order mark (2026-11-18).

## 1.2.0-R0.1-SNAPSHOT — 2026-11-11

### Functional changes

- **Both bridges.** Check active network-wide UUID and IP bans at login and periodically recheck connected players. Future, expired, revoked and backend-local punishments are excluded from proxy enforcement. Set `poll-interval-ms` to adjust the polling interval. It defaults to 1000 ms with a minimum of 200 ms.

### Technical changes

- **Both bridges.** Bounded, batched reads of the shared MySQL `punishments` table replaced delivery through the shared `bridge_events.processed` flag. Each proxy independently reads committed state, preventing missed bans across proxy instances and disconnects based on stale queue entries. Repeated database warnings are rate-limited.
- **Both bridges.** Update the proxy bridge and PunisherX backend plugins together. Configure a dedicated MySQL user with only `SELECT` on the shared `punishments` table and verify that it can read the table. The bridge no longer needs schema creation or event acknowledgment permissions.
- **Both bridges.** Added regression coverage for untrusted plugin messages, scope, expiry, BANIP, independent checks across proxies and database errors.
- **Velocity.** Checks shared SQL directly at login and on backend transfers. Updated the build from Velocity API 4.3.0 to 4.3.1. Velocity requires Java 25 or newer.
- **BungeeCord.** Performs asynchronous SQL checks at login. Backend transfers use the latest asynchronous snapshot, keeping JDBC work off the connection event loop.
- **BungeeCord.** Updated the build to BungeeCord API `26.1-R0.1-SNAPSHOT`. The module uses a Java 21 toolchain and bundles its database libraries.

### Bug fixes

- **Critical security update for both bridges (2026-11-10).** Older BungeeCord bridges could disconnect players without a moderator's authorization. Both bridges now discard actions from the legacy `punisherx:bridge` plugin messaging channel. Current SQL records determine which bans are enforced.
- **Both bridges.** When the database is unavailable or the bridge cannot verify access, it denies new logins and transfers with a retry message. Periodic checks of existing sessions resume when SQL recovers.
- **BungeeCord.** The periodic check retries SQL connectivity after a startup failure.

## 1.1.3-R0.1-SNAPSHOT — 2026-10-25

### Technical changes

- **Velocity.** Switched from Velocity API `4.2.1-SNAPSHOT` to stable `4.3.0`. The plugin descriptor takes its version from Gradle.
- **Both bridges.** Switched MySQL access to SyntaxDB with HikariCP. Added database contract tests and a runtime test with the official Velocity proxy and an isolated MariaDB instance.

### Bug fixes

- **Velocity.** Login and backend-transfer handlers explicitly deny the event when an active network ban applies. The checks run asynchronously.

## 1.1.2-R0.1-SNAPSHOT — baseline from 2026-10-05

### Technical changes

- During this snapshot, the Gradle projects and module directories were renamed to `punisherx-velocity-bridge` and `punisherx-bungee-bridge`. Use `./gradlew :punisherx-velocity-bridge:build` or `./gradlew :punisherx-bungee-bridge:build` to build the corresponding JAR.

## Earlier entries from the main PunisherX changelog

The headings below use the main PunisherX release numbers and dates.

### PunisherX 1.8.0 — 2026-10-08

#### Functional changes

- **Velocity.** Added active network ban checks at proxy login alongside queued punishment events. An active ban remains enforceable after its queue event has been processed.

#### Technical changes

- **Both bridges.** Organized Velocity and BungeeCord as separate Gradle modules with selectable builds.
- **Velocity.** Updated the bridge for Velocity 4, which requires Java 25 or newer.

#### Bug fixes

- **Velocity.** Fixed discovery of the bundled MySQL JDBC driver.

### PunisherX 1.7.0 — 2026-04-06

#### Bug fixes

- Fixed a Gradle deprecation in bridge resource processing.
- **Velocity.** Updated the API dependency to `3.5.0-SNAPSHOT` and corrected the `Inject` import.

### PunisherX 1.6.2 — 2026-03-09

#### Technical changes

- **Velocity.** Updated the API dependency to `3.5.0-SNAPSHOT`.

#### Bug fixes

- Fixed a Gradle deprecation in bridge resource processing.

### PunisherX 1.6.0 — 2025-12-08

#### Functional changes

- Added Sync-Bridge modules for BungeeCord and Velocity.
