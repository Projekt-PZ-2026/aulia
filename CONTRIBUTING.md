# Jak pracujemy nad Aulią

## Zadania
- Każda praca zaczyna się od zadania/issue na tablicy projektu.
- Tytuł zadania to `obszar: co ma działać`, np. `api: logowanie i tokeny`. Obszary w projekcie to  `api`, `mobile`, `web`, `infra`, `design`, `docs`.
- Gdy zaczynamy zadanie, przesuwamy je do **In Progress**. Gdy otwieramy PR, zadanie przechodzi do **In Review**. Po merge samo trafia do **Done**.
- Jeśli zadanie okazuje się większe, niż myślałeś, podziel je i daj znać na spotkaniu.

## Gałęzie
- `main` jest zawsze w stanie, który da się uruchomić. Nigdy nie pushujemy bezpośrednio na `main`.
- Nowa gałąź od aktualnego `main`: `krotki-opis`, np. `logowanie-tokeny`.
- Przed otwarciem PR zrób rebase na aktualny `main`.

## Commity
- Krótko, po polsku, w formie `obszar: co zmienia`, np. `api: rotacja refresh tokenów`.
- Jeden commit to jedna logiczna zmiana. Bez commitów z nazwa typu poprawki czy w.i.p. w gotowym PR (można je zsquashować).

## Pull requesty
- Tytuł PR w formacie `typ(obszar): opis`, np. `feat(api): logowanie i tokeny` albo `fix(mobile): crash przy starcie`. Sprawdza to CI.
  - typ: `feat`, `fix`, `docs`, `refactor`, `test`, `ci`, `chore`
  - obszar (wymagany): `api`, `mobile`, `web`, `infra`, `design`, `docs`
  - opis po polsku, nie może być pusty
- W opisie zawsze dodajemy `Closes #numer`, numer to zadanie.
- PR powinien być mały. najlepiej jedno zadanie, do kilkuset linii zmian.
- Wymagane przed merge:
  - zielony CI (testy)
  - jedno zatwierdzenie od kierownika
  - zaktualizowany kontrakt OpenAPI, jeśli zmienia się API
- Uwagi z review poprawiasz w tym samym PR.

## Kod
- Nazwy w kodzie po angielsku, teksty widoczne dla użytkownika w plikach językowych, nie hardcoded w kodzie.
- Bez komentarzy w kodzie, chyba że coś naprawdę nie da się wyrazić nazwą albo testem.
- Każda nowa logika ma testy. Dla bazy danych testy na Testcontainers.
- Zmiany w bazie tylko przez nową migrację flyway. Nie edytujemy migracji, która jest już na mainie.
- Sekrety tylko w `.env` (w repozytorium jest `.env.example`).

## Kontrakty API
- Przy pracy interfejs + backend najpierw powstaje kontrakt OpenAPI, potem obie strony pracują równolegle.
- Interfejs pracuje na mocku z kontraktu, dopóki backend nie jest gotowy.
- Zmianę kontraktu zatwierdzają obie osoby, których dotyczy, oraz kierownik.
