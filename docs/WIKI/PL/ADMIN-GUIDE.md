# Przewodnik administratora

[Strona główna WIKI](HOME.md) · [Rozwiązywanie problemów](TROUBLESHOOTING.md) · [English](../EN/ADMIN-GUIDE.md)

## Instalacja

1. Zainstaluj PunisherX na każdym backendzie i skieruj wszystkie na tę samą bazę MySQL/MariaDB. Dla kar obowiązujących w całej sieci ustaw na backendach `server: network`. Szczegóły w [przewodniku administratora PunisherX](https://github.com/SyntaxDevTeam/PunisherX/blob/main/docs/WIKI/PL/ADMIN-GUIDE.md).
2. Utwórz dla proxy konto bazy tylko do odczytu (niżej).
3. Umieść plik mostu dla swojego proxy w katalogu `plugins/` proxy i uruchom proxy raz. Powstanie plik `bridge.properties`.
4. Uzupełnij `bridge.properties` i uruchom proxy ponownie.

Na Velocity pierwsze uruchomienie pobiera SyntaxDB, HikariCP, MySQL Connector/J i Protobuf do `plugins/punisherxbridge/lib/`. Proxy potrzebuje do tego dostępu HTTPS do Maven Central i repozytorium snapshotów SyntaxDevTeam. Most BungeeCord ma biblioteki w pliku JAR.

## Konto bazy danych

Most tylko odczytuje tabelę `punishments`. Daj mu osobne konto z `SELECT` na tej tabeli; nie używaj `root` ani danych logowania backendu. Jako administrator bazy, z własnym hostem i hasłem:

```sql
CREATE USER 'punisherx_proxy'@'proxy-host' IDENTIFIED BY 'mocne-prywatne-haslo';
GRANT SELECT ON punisherx.punishments TO 'punisherx_proxy'@'proxy-host';
```

Tabelę tworzy i migruje PunisherX. Most nigdy nie tworzy schematu ani nie zapisuje danych.

## Konfiguracja

| Proxy | Plik |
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

| Ustawienie | Znaczenie |
| --- | --- |
| `host` / `port` | Adres wspólnego serwera MySQL. Gdy MySQL działa na hoście proxy, wpisz `localhost`. Domyślny port: 3306. Na Velocity pusty `host` to błąd konfiguracji. |
| `database` | Baza z tabelą `punishments` PunisherX. Musi się zgadzać z ustawieniami `database.sql.*` backendów. |
| `username` / `password` | Konto proxy tylko do odczytu. Hasło wpisz bez cudzysłowów, a ukośnik wsteczny jako `\\`. |
| `poll-interval-ms` | Co ile milisekund ponownie sprawdzać połączonych graczy. Domyślnie 1000; wartości poniżej 200 są podnoszone do 200. |

Po każdej zmianie tego pliku uruchom proxy ponownie.

## Geyser, Floodgate i powiązane konta

Oba mosty mogą działać bez wtyczek Bedrock. Opcja `bedrock.enabled` włącza wykrywanie graczy przez lokalne [Geyser API](https://geysermc.org/wiki/geyser/api/) i [Floodgate API](https://geysermc.org/wiki/floodgate/api/). Przy zdalnym Geyserze zainstaluj Floodgate na proxy, aby uzyskać informacje o powiązaniu. Standardowe kontrole UUID i IP działają również po wyłączeniu integracji.

Aby włączyć dodatkowe sprawdzanie banów, na proxy z uwierzytelnianiem online i lokalnym Floodgate ustaw `bedrock.linked-accounts.synchronize-punishments=true`. Dla spójnej polityki włącz też `integration.bedrock.linked-accounts.synchronize-punishments` w PunisherX na backendach. Ustawienia są niezależne. Na proxy offline lub bez dostępnego API dodatkowa kontrola pozostaje wyłączona.

Gdy gracz Bedrock B łączy się pod UUID Java J, most sprawdza J i IP. Jeśli Floodgate potwierdzi oba UUID bieżącej sesji i opcja jest włączona, sprawdza również aktywny sieciowy BAN na B. Dotyczy to logowania, przejść i okresowej kontroli graczy. Po rozłączeniu kont lub przy zwykłym logowaniu Java nie ma dodatkowego dopasowania na podstawie starej sesji. Aby cofnąć ban B, użyj UUID B. Most nie kopiuje rekordów ani nie zapisuje powiązań w bazie. Wyciszenia egzekwuje backend.

Jeśli Floodgate udostępni profil dopiero po zalogowaniu, dodatkowy ban może zostać wykryty podczas następnej kontroli. BungeeCord korzysta przy przejściu z ostatniego wyniku SQL i sprawdza, czy powiązanie nadal obowiązuje. Awaria opcjonalnego API pozostawia kontrole UUID sesji i IP. Awaria SQL blokuje nowe połączenia i przejścia.

Próg `bedrock.shared-ip-threshold` określa liczbę równocześnie połączonych kont z tym samym IP. Jeśli co najmniej jedno rozpoznano jako Bedrock, most ostrzega w logu najwyżej raz na pięć minut bez podawania adresu. Wartość `0` wyłącza ostrzeżenia. Sprawdź przekazywanie adresów przez Geyser i możliwość wspólnego NAT przed nałożeniem BANIP. Ostrzeżenie nie łączy kont i nie wyklucza IP z kontroli. Most uwzględnia skrócony oraz rozwinięty zapis IPv6.

## Jak działa egzekwowanie

1. Backend zapisuje karę w tabeli `punishments`.
2. Przy logowaniu i przed przejściem na backend proxy sprawdza bieżący stan SQL i odmawia graczom z aktywnym banem sieciowym. BungeeCord sprawdza przejścia względem ostatniej migawki z tła, więc JDBC nie blokuje wątku połączeń.
3. Co `poll-interval-ms` każde proxy sprawdza swoich graczy w ograniczonych porcjach i rozłącza tych z aktywnym banem sieciowym. Świeżo zbanowany, już połączony gracz może zostać jeszcze do jednego interwału.
4. Zdjęcie lub wygaśnięcie bana kończy egzekwowanie przy następnym sprawdzeniu.

Każde proxy czyta bazę niezależnie, więc kilka proxy może korzystać z jednej bazy. Gdy baza jest niedostępna lub most nie może potwierdzić dostępu, nowe logowania i przejścia są odrzucane z prośbą o ponowną próbę. Istniejące sesje nie są rozłączane z powodu awarii bazy. Most łączy się ponownie bez restartu proxy.

Ekran rozłączenia pokazuje typ kary, powód i pozostały czas albo informację, że ban jest permanentny.

## Aktualizacje

Przed aktualizacją zrób kopię bazy. Aktualizuj most razem z PunisherX na backendach, gdy wymaga tego [historia zmian](../../../CHANGELOG.md); zobacz tabelę zgodności na [stronie głównej](HOME.md).

**Most 1.2.0 to krytyczna aktualizacja bezpieczeństwa.** Starsze mosty, zwłaszcza BungeeCord, wykonywały wiadomości z kanału `punisherx:bridge`, które klient mógł podrobić, by rozłączać graczy. Obecne mosty ignorują ten kanał; liczą się tylko rekordy SQL. Nie potrzebują też tabeli `bridge_events` ani uprawnień do zapisu i tworzenia schematu, więc konto proxy możesz ograniczyć do `SELECT` na `punishments`.
