# PunisherX Proxy Bridge — WIKI

Dokumentacja bieżącej gałęzi `main`. Zmiany w konkretnym wydaniu sprawdzisz w [historii zmian](../../../CHANGELOG.md).

PunisherX Proxy Bridge egzekwuje sieciowe bany [PunisherX](https://github.com/SyntaxDevTeam/PunisherX) na proxy Velocity i BungeeCord. PunisherX działa na backendach Paper/Folia lub Spigot i zapisuje kary we wspólnej bazie MySQL. Most działa na proxy, odczytuje aktywne sieciowe rekordy `BAN` i `BANIP` i nie wpuszcza zbanowanych graczy do całej sieci.

## Zacznij tutaj

| Temat | Przewodnik |
| --- | --- |
| Instalacja, konfiguracja i aktualizacje | [Przewodnik administratora](ADMIN-GUIDE.md) |
| Błędy połączenia i bany, które nie działają | [Rozwiązywanie problemów](TROUBLESHOOTING.md) |
| Plugin na backendach: kary, zakresy, komendy | [WIKI PunisherX](https://github.com/SyntaxDevTeam/PunisherX/blob/main/docs/WIKI/PL/HOME.md) |

## Co egzekwuje most

| Sprawdzenie | Kiedy |
| --- | --- |
| Aktywny sieciowy `BAN` po UUID | Przy logowaniu, przed przejściem na inny backend i cyklicznie dla połączonych graczy |
| Aktywny sieciowy `BANIP` po adresie | Przy logowaniu, przed przejściem na inny backend i cyklicznie dla połączonych graczy |

Kary lokalne dla backendu (np. `server: survival`), przyszłe, wygasłe i cofnięte nie są egzekwowane przez proxy. Wyciszenia, ostrzeżenia, więzienie i inne kary obsługuje PunisherX na backendach.

## Platformy

| Proxy | Plik | Java |
| --- | --- | --- |
| Velocity 4 | `PunisherX-Velocity-Bridge-<wersja>.jar` | 25+ |
| BungeeCord | `PunisherX-BungeeCord-Bridge-<wersja>.jar` | 21+ |

Oba wymagają PunisherX na każdym backendzie oraz bazy MySQL/MariaDB wspólnej dla backendów i proxy.

| Most | Wymaga PunisherX |
| --- | --- |
| 1.2.x | 1.9.0 lub nowszy |

Pobierz z [GitHub Releases](https://github.com/SyntaxDevTeam/PunisherX-Proxy-Bridge/releases). Wersje deweloperskie pochodzą z udanych [uruchomień workflow](https://github.com/SyntaxDevTeam/PunisherX-Proxy-Bridge/actions/workflows/buildexplorer.yml).

[English](../EN/HOME.md) · [Wsparcie na Discordzie](https://discord.gg/Zk6mxv7eMh) · [Licencja MIT](../../../LICENSE)
