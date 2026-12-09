# Rozwiązywanie problemów

[Strona główna WIKI](HOME.md) · [Przewodnik administratora](ADMIN-GUIDE.md) · [English](../EN/TROUBLESHOOTING.md)

| Objaw | Co sprawdzić |
| --- | --- |
| Nie udaje się połączyć z bazą | Na Velocity wiersz `PunisherX SQL target` w logu pokazuje użyty adres i ścieżkę konfiguracji. Sprawdź połączenie TCP z hosta lub kontenera proxy do MySQL. Upewnij się, że konto może łączyć się z hosta proxy i ma `SELECT` na `punishments`. |
| Każde logowanie jest odrzucane z prośbą o ponowną próbę | Most nie może odczytać `punishments`. Log proxy zawiera wyjątek bazy. Dostęp wróci sam, gdy baza będzie osiągalna. |
| Ban nie dociera do proxy | Rekord musi być aktywny i sieciowy: `server = network`. Bany w zakresie lokalnym, np. `survival`, działają tylko na tym backendzie. Sprawdź, czy konto proxy czyta tę samą bazę co backendy. |
| Zbanowany gracz nadal wchodzi | Rekord wymaga `punishmentType = BAN`, `server = network`, czasu rozpoczęcia w przeszłości i `endTime` w przyszłości albo `-1` dla bana permanentnego. |
| Gracz z banem IP łączy się ponownie | Adres musi być zapisany jako aktywny sieciowy `BANIP`. Upewnij się, że proxy widzi prawdziwe adresy klientów, a nie adres load balancera lub innego proxy. |
| Połączony gracz jest usuwany z opóźnieniem | To normalne, do jednego `poll-interval-ms`. Możesz go zmniejszyć, ale nie poniżej 200 ms. |
| Zmiany ustawień nie działają | Po edycji `bridge.properties` uruchom proxy ponownie. |
| Velocity nie uruchamia mostu | Velocity 4 wymaga Java 25+. Pierwsze uruchomienie potrzebuje też dostępu HTTPS do Maven Central i repozytorium SyntaxDevTeam, aby pobrać biblioteki do `plugins/punisherxbridge/lib/`. |

Nadal problem? Zapytaj na [Discordzie](https://discord.gg/Zk6mxv7eMh) albo [zgłoś issue](https://github.com/SyntaxDevTeam/PunisherX-Proxy-Bridge/issues) z logiem proxy.
