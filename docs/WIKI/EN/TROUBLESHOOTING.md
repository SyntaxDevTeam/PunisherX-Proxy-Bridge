# Troubleshooting

[Wiki home](HOME.md) · [Administrator guide](ADMIN-GUIDE.md) · [Polski](../PL/TROUBLESHOOTING.md)

| Symptom | Check |
| --- | --- |
| The database connection fails | On Velocity, the `PunisherX SQL target` log line shows the address and configuration path in use. Test TCP from the proxy host or container to MySQL. Check that the account may connect from the proxy's host and has `SELECT` on `punishments`. |
| Every login is denied with a retry message | The bridge cannot read `punishments`. The proxy log shows the database exception. Access resumes on its own once the database is reachable. |
| A ban does not reach the proxy | The record must be active and network-scoped: `server = network`. Bans issued under a local scope such as `survival` apply only on that backend. Check that the proxy account reads the same database as the backends. |
| A banned player can still join | The record needs `punishmentType = BAN`, `server = network`, a start time in the past and an `endTime` in the future, or `-1` for a permanent ban. |
| An IP-banned player can reconnect | The address must be stored as an active network `BANIP`. Make sure the proxy sees real client addresses, not those of a load balancer or another proxy. |
| A connected player is removed late | Expected up to one `poll-interval-ms`. Lower it, but not below 200 ms. |
| Settings have no effect | Restart the proxy after editing `bridge.properties`. |
| Velocity does not start the bridge | Velocity 4 needs Java 25+. The first start also needs HTTPS access to Maven Central and the SyntaxDevTeam repository to download libraries into `plugins/punisherxbridge/lib/`. |

Still stuck? Ask on [Discord](https://discord.gg/Zk6mxv7eMh) or [open an issue](https://github.com/SyntaxDevTeam/PunisherX-Proxy-Bridge/issues) with the proxy log.
