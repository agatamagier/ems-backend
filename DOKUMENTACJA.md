# Dokumentacja projektu ems-backend

## 1. Czym jest ten projekt?

**ems-backend** (Employee Management System) to backend aplikacji do zarządzania pracownikami.
Jest napisany w Javie (17) z użyciem Spring Boot i udostępnia **REST API**, z którego ma korzystać
frontend w Reactcie (stąd nazwa folderu `react_java_crud`). Dane są zapisywane w bazie **MySQL**.

**Stan na dziś:** działa dodawanie pracownika (`POST`). Serwis ma też metodę pobierania pracownika po ID,
ale nie ma jeszcze do niej endpointu w kontrolerze. Brakuje pobierania listy, aktualizacji i usuwania.

## 2. Technologie

| Technologia | Do czego służy |
|---|---|
| Java 17 | język programowania |
| Spring Boot 4.2.0 | szkielet aplikacji (serwer, konfiguracja) |
| Spring Web MVC | tworzenie endpointów REST |
| Spring Data JPA / Hibernate | komunikacja z bazą bez ręcznego pisania SQL |
| MySQL | baza danych |
| Lombok | generuje za nas gettery, settery i konstruktory |
| Maven | budowanie projektu i pobieranie bibliotek |

## 3. Jak działa aplikacja (przepływ żądania)

```
Frontend (React)
     │  JSON
     ▼
Controller  ──►  Service  ──►  Repository  ──►  Baza MySQL
(przyjmuje)     (logika)       (zapis/odczyt)    (tabela employees)
     ▲              │
     └── DTO ◄── Mapper ──► Entity
```

1. Kontroler odbiera żądanie HTTP z JSON-em (jako **DTO**).
2. Serwis przekazuje dane dalej; **Mapper** zamienia DTO na **Entity**.
3. Repozytorium zapisuje Entity do bazy.
4. Wynik wraca tą samą drogą: Entity → Mapper → DTO → JSON w odpowiedzi.

## 4. Struktura plików i co robi każdy z nich

Wszystkie klasy Javy są w `ems-backend/src/main/java/net/reactjava/ems_backend/`.

### Klasy aplikacji

| Plik | Co robi |
|---|---|
| `EmsBackendApplication.java` | **Punkt startowy.** Metoda `main` uruchamia całą aplikację Spring Boot. Adnotacja `@SpringBootApplication` włącza automatyczną konfigurację i skanowanie klas. |
| `controller/EmployeeController.java` | **Warstwa HTTP.** Przyjmuje żądania pod adresem `/api/employees`. Obecnie ma jeden endpoint: `POST /api/employees` (dodaj pracownika), który zwraca zapisanego pracownika ze statusem `201 Created`. |
| `service/EmployeeService.java` | **Interfejs serwisu.** Lista operacji dostępnych w logice biznesowej: `createEmployee` i `getEmployeeById`. Mówi *co* można zrobić, nie *jak*. |
| `service/impl/EmployeeServiceImpl.java` | **Implementacja logiki.** `createEmployee` zamienia DTO na Entity, zapisuje w bazie i zwraca DTO. `getEmployeeById` szuka pracownika po ID, a gdy go nie ma, rzuca `ResourceNotFoundException`. |
| `repository/EmployeeRepository.java` | **Dostęp do bazy.** Pusty interfejs rozszerzający `JpaRepository`, więc Spring sam dostarcza metody `save`, `findById`, `findAll`, `deleteById` itd. Nie trzeba pisać SQL. |
| `entity/Employee.java` | **Model bazy danych.** Klasa odpowiada tabeli `employees` z kolumnami: `id` (klucz, auto-numerowany), `first_name`, `last_name`, `email_id` (wymagany i unikalny). |
| `dto/EmployeeDTO.java` | **Obiekt do komunikacji z klientem.** Pola: `id`, `firstName`, `lastName`, `email`. To, co przychodzi i wychodzi w JSON-ie. Oddziela API od struktury bazy. |
| `mapper/EmployeeMapper.java` | **Konwerter.** Dwie metody statyczne: `mapToEmployeeDto` (Entity → DTO) i `mapToEmployee` (DTO → Entity). |
| `exception/ResourceNotFoundException.java` | **Własny wyjątek.** Rzucany, gdy czegoś nie znaleziono. Adnotacja `@ResponseStatus(NOT_FOUND)` sprawia, że klient dostaje błąd `404`. |

### Konfiguracja i pliki pomocnicze

| Plik | Co robi |
|---|---|
| `pom.xml` | **Konfiguracja Mavena.** Wersja Javy, lista bibliotek (JPA, Web, MySQL, Lombok) i pluginy budujące. |
| `src/main/resources/application.properties` | **Ustawienia aplikacji.** Adres bazy (`jdbc:mysql://localhost:3306/ems`), użytkownik `root`, hasło z zmiennej środowiskowej `DB_PASSWORD`. Opcja `ddl-auto=update` sam tworzy/aktualizuje tabele w bazie. |
| `src/test/java/.../EmsBackendApplicationTests.java` | **Test.** Sprawdza, czy aplikacja poprawnie się uruchamia. |
| `mvnw`, `mvnw.cmd`, `.mvn/wrapper/` | **Maven Wrapper.** Pozwala budować projekt bez instalowania Mavena (`mvnw` – Linux/Mac, `mvnw.cmd` – Windows). |
| `HELP.md` | Automatycznie wygenerowane linki pomocnicze ze Spring Initializr. |
| `.gitignore`, `.gitattributes` | Ustawienia Gita: co ignorować i jak traktować końce linii. |
| `target/` | **Wynik kompilacji** (pliki `.class`). Generowany automatycznie, nie edytujemy go. |
| `.idea/` | Ustawienia IntelliJ IDEA. Nie wpływają na działanie aplikacji. |

## 5. Dostępne API

### `POST /api/employees` – dodaj pracownika

Żądanie:
```json
{
  "firstName": "Jan",
  "lastName": "Kowalski",
  "email": "jan.kowalski@example.com"
}
```

Odpowiedź (`201 Created`):
```json
{
  "id": 1,
  "firstName": "Jan",
  "lastName": "Kowalski",
  "email": "jan.kowalski@example.com"
}
```

Uwaga: e-mail musi być unikalny. Duplikat spowoduje błąd bazy danych.

## 6. Jak uruchomić projekt

1. Zainstaluj Javę 17 i MySQL.
2. Utwórz bazę danych: `CREATE DATABASE ems;`
3. Ustaw hasło do bazy jako zmienną środowiskowej, np. w PowerShellu:
   `$env:DB_PASSWORD = "twoje_haslo"`
4. Uruchom z folderu `ems-backend`: `.\mvnw.cmd spring-boot:run`
5. API będzie pod adresem `http://localhost:8080/api/employees`.

Tabela `employees` utworzy się sama przy pierwszym starcie.

## 7. Co warto dodać dalej

- Endpoint `GET /api/employees/{id}` (metoda w serwisie już jest, brakuje tylko kontrolera).
- `GET /api/employees` (lista), `PUT /api/employees/{id}` (edycja), `DELETE /api/employees/{id}` (usuwanie).
- Konfiguracja CORS, żeby frontend React (zwykle `localhost:3000` lub `5173`) mógł wywoływać API.
- Walidacja danych wejściowych (np. poprawny format e-maila).
