# Control de presencia

Attendance control for an organization whose people work under different schedules: an office with continuous hours, a restaurant with a split day, a hospital ward with rotating shifts and an emergency service with 24-hour guards.

People clock in and out, and the system compares those clockings with the schedule that applies to each person on each day. From that comparison come the status (present, late, absent, pending exit, incident), the hours worked, the deviation and the incidents.

It is made of **five microservices** and **three web applications**, all in Java 27, with a PostgreSQL database per service and an ActiveMQ broker for alerts. Final project of *Ingeniería del Software II* (ULPGC).

![The day of every employee, with status, hours and incidents](documents/screenshots/report-day.png)

## Contents

- [Quick start](#quick-start)
- [The three applications](#the-three-applications)
- [Architecture](#architecture)
- [Domain](#domain)
- [HTTP contract](#http-contract)
- [Configuration](#configuration)
- [Dependencies](#dependencies)
- [Persistence and traceability](#persistence-and-traceability)
- [Own contribution: a legal and verifiable record](#own-contribution-a-legal-and-verifiable-record)
- [Verification](#verification)
- [How it was built](#how-it-was-built)
- [Known limits](#known-limits)
- [Design decisions](#design-decisions)

## Quick start

Only Git and Docker (with Docker Compose) are needed. Java and Maven are not: the images compile the code.

```bash
git clone https://github.com/DaviddMonzon/control-presencia.git
cd control-presencia
cp .env.example .env
docker compose up --build -d
docker compose run --rm demo
```

The first build downloads the base images and the dependencies, so it takes a few minutes. The last command loads the demonstration data through the public API: 4 schedules, 10 invented people, 5 assignments and the clockings of the last two weeks and the current one. It can be skipped to start with an empty application, and it changes nothing if the data is already there.

| Application | Address | Who uses it |
|---|---|---|
| Clocking kiosk | http://localhost:8090 | Everyone, on a shared tablet or screen |
| Reports | http://localhost:8091 | Whoever supervises attendance |
| Administration | http://localhost:8092 | Whoever manages people and schedules |

Codes to try in the kiosk: `0101` (office), `0201` (restaurant, closed on Mondays), `0301` (ward), `0401` (emergency).

| To | Command |
|---|---|
| Stop, keeping the data | `docker compose down` |
| Stop and delete all the data | `docker compose down -v` |
| Follow the log of a service | `docker compose logs -f presence-service` |

## The three applications

The interface is in Spanish, the language of its users. The three are independent programs: each one can be stopped, replaced or deployed without the others.

Some pictures show one more person, Sara Perera, and one more schedule, "Refuerzo de tarde". They are not in the demonstration data: they were created from Administration.

### Clocking kiosk

A person types their code, sees their schedule and status, and registers the entry or the exit. The kiosk offers only the clocking that makes sense at that moment, and returns to the start by itself.

| Identification | Entry on time |
|---|---|
| ![Kiosk start with clock and keypad](documents/screenshots/kiosk-home.png) | ![Schedule of the day and entry button](documents/screenshots/kiosk-entry.png) |
| **Confirmation** | **Late arrival** |
| ![Entry registered, status present](documents/screenshots/kiosk-entry-confirmed.png) | ![Entry registered, status late](documents/screenshots/kiosk-late.png) |
| **Exit during a 24-hour guard** | **Unknown employee** |
| ![Exit button with the time inside](documents/screenshots/kiosk-exit.png) | ![Error for a code that does not exist](documents/screenshots/kiosk-unknown-employee.png) |

### Reports

**Day** (the first picture of this page) shows everyone who has a schedule or clockings that day, with their status, planned and worked hours, and the pending alerts. **By employee** gives a period of up to 31 days with its totals, and the clockings of the chosen day:

![Report of one employee over a period](documents/screenshots/report-employee.png)

**Incidents** lists them by period, type, department or person:

![Incidents of the last week by type](documents/screenshots/report-incidents.png)

**Sealed record** checks that nobody has altered the clockings and downloads the monthly CSV:

![Every chain of clockings is intact](documents/screenshots/report-records.png)

### Administration

**Schedules** draws the week of each schedule. All four types are visible with the demonstration data: continuous, rotating, split and on call.

![Week of the four schedules](documents/screenshots/admin-schedules.png)

| New schedule | New employee |
|---|---|
| ![Form of a new schedule with a preview of the day](documents/screenshots/admin-new-schedule.png) | ![Form of a new employee](documents/screenshots/admin-new-employee.png) |

Each schedule has its own page, with the hours of every day, who follows it and its public holidays:

![Week of the office with a public holiday](documents/screenshots/admin-holiday.png)

**Assignments** links a schedule to a person or to a whole department, with a start and an optional end. An assignment to a person goes before the one of their department, which is how a temporary exception is made:

![Assigning a schedule to one person for a single day](documents/screenshots/admin-assign.png)

## Architecture

### Systems

```mermaid
flowchart TB
    subgraph frontend [Frontend]
        direction LR
        kiosk[clocking-app<br/>:8090]
        reports[report-app<br/>:8091]
        admin[admin-app<br/>:8092]
    end
    subgraph backend [Backend]
        presence[presence-service<br/>:8084]
        assignment[assignment-service<br/>:8082]
        clocking[clocking-service<br/>:8083]
        schedule[schedule-service<br/>:8081]
        employee[employee-service<br/>:8080]
        presence --> assignment & clocking & schedule & employee
        assignment --> schedule & employee
        clocking --> employee
    end
    frontend -->|HTTP + JSON| backend
    clocking -.->|publishes clockings| broker{{ActiveMQ}}
    broker -.->|clockings and pending alerts| presence
    backend -->|four databases| postgres[(PostgreSQL)]
```

Solid lines between services are HTTP requests, which need an answer. Dotted lines are messages about something that has already happened.

| Module | Responsibility | Stores |
|---|---|---|
| `employee-service` | People, their department, hiring and leaving dates | `employees` |
| `schedule-service` | Schedules, their public holidays and the periods they produce on given dates | `schedules`, `holidays` |
| `assignment-service` | Which schedule a person or department follows, and since when | `assignments` |
| `clocking-service` | Registering clockings, rejecting incoherent ones and sealing them | `clockings` |
| `presence-service` | Comparing plan and clockings: status, hours, incidents and alerts | No database: it calculates. Pending alerts wait in the broker |
| `clocking-app`, `report-app`, `admin-app` | One web interface each | Nothing |

No frontend touches a database. No service reads the database of another: each one has its own user and can only see its own data.

### Inside each module

Every module, backend or frontend, follows the same hexagonal structure. Dependencies point inwards: `infrastructure` knows `architecture`, never the other way round.

```text
backend/clocking-service/src/main/java/software/ulpgc/attendance/clockingservice/
├── architecture/
│   ├── model/          Clocking, Seal, ClockingChain…      rules that need nothing from outside
│   ├── ports/          ClockingStore, EmployeeGateway…     what the use cases need, as interfaces
│   └── usecases/       RegisterClockingUseCase…            one class per operation
└── infrastructure/
    ├── adapters/
    │   ├── dtos/          JSON and CSV formats
    │   ├── endpoints/     one class per route
    │   ├── gateways/      HTTP clients of other services
    │   ├── messaging/     ActiveMQ
    │   └── persistence/   PostgreSQL
    ├── ErrorResponses.java   exceptions to HTTP status codes
    └── Main.java             reads the configuration and connects the pieces
```

`presence-service` has one more package, `architecture/domain`, with the incident rules. The web applications have `adapters/pages` and HTML templates instead of `dtos`, `messaging` and `persistence`. Everything they calculate or change goes through a use case; the lists that only fill a page are read directly from a gateway interface.

**The communication of the frontends can be replaced.** Their use cases depend on interfaces such as `ClockingGateway` or `PresenceGateway`, and only the `Http…Gateway` classes know that there is HTTP behind them. The tests use that same point to work with a fake backend.

### The way of a clocking

What happens from the moment Ana presses the button in the kiosk:

```mermaid
sequenceDiagram
    actor Ana
    participant kiosk as clocking-app
    participant clocking as clocking-service
    participant employee as employee-service
    participant db as PostgreSQL
    participant broker as ActiveMQ
    participant presence as presence-service
    Ana->>kiosk: Registrar entrada
    kiosk->>clocking: POST /v1/clockings with the Terminal-Key
    clocking->>employee: Does 0101 exist and work here on this day?
    employee-->>clocking: Yes
    clocking->>clocking: Does it fit between the previous and the next clocking?
    clocking->>db: Save it with its seal
    clocking-)broker: Publish the clocking
    clocking-->>kiosk: 201 with the id
    kiosk-->>Ana: Confirmation with her status
    broker-)presence: Deliver the clocking
    presence->>presence: Does it cause an incident?
    presence-)broker: Keep the alert until somebody dismisses it
```

In the code of `clocking-service`, that is one class per responsibility:

| Step | Class | Layer |
|---|---|---|
| Check the key | `TerminalEndPoint` | Adapter |
| Read the JSON | `RegisterOfflineClockingEndPoint`, `ClockingRequestDto` | Adapter |
| Coordinate the operation | `RegisterOfflineClockingUseCase`, `ClockingRegistration` | Use case |
| Ask about the person | `EmployeeGateway`, implemented by `HttpEmployeeGateway` | Port and adapter |
| Reject a repeated entry or exit | `Clocking` | Model |
| Chain it to the previous one | `SealedClocking`, `Seal` | Model |
| Save it | `ClockingStore`, implemented by `PostgresClockingStore` | Port and adapter |
| Tell the rest | `ClockingPublisher`, implemented by `JmsClockingPublisher` | Port and adapter |
| Turn an exception into 400, 401, 404 or 409 | `ErrorResponses` | Infrastructure |

## Domain

| Concept | In the code | Meaning |
|---|---|---|
| Person | `Employee` | Code, name, department, hiring date and, if they left, last day |
| Schedule | `Schedule` | `ContinuousSchedule`, `SplitSchedule`, `RotatingSchedule` or `OnCallSchedule` |
| Time slot | `TimeSlot` | Start and length, up to 24 hours. With a length there is no doubt about which day a night shift ends |
| Shift | `Shift` | A named slot inside a rotation, for example "Noche" from 23:00 for 8 hours |
| Guard | `OnCallSchedule` | A slot repeated every so many days |
| Public holiday | `Holiday` | A date with a name on which a schedule does not apply |
| Assignment | `Assignment` | A schedule for a person or a department during a period |
| Clocking | `Clocking` | Employee, date and time, type (`IN`, `OUT`) and origin (`TERMINAL`, `WEB`, `MOBILE`) |
| Incident | `Incident` | Type and moment |

### Types of schedule

Each type answers the same question, `periodsOn(date)`, in its own way. The rest of the system works with the resulting periods and does not ask which type they came from. These are the four of the demonstration data:

| Type | Class | Example | Rule |
|---|---|---|---|
| Continuous | `ContinuousSchedule` | Office, Monday to Friday, 08:00 to 15:00 | One period on each working day |
| Split | `SplitSchedule` | Restaurant, Tuesday to Sunday, 12:00 to 16:00 and 20:00 to 23:30 | Two periods on each working day, with a break between them |
| Rotating shifts | `RotatingSchedule` | Hospital ward: morning, afternoon, night and a day off | A list of days that repeats from the start date. Everyone who follows it has the same shift |
| Guard | `OnCallSchedule` | Emergency service, 24 hours every 4 days from 08:00 | One period every so many days, marked as on call |

In JSON, `type` decides which other fields are needed, and `null` in a rotation is a day off:

```json
{"type": "continuous", "name": "Oficina", "days": ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"],
 "slot": {"start": "08:00", "length": "PT7H"}}
```

```json
{"type": "split", "name": "Restaurante", "days": ["TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY"],
 "morning": {"start": "12:00", "length": "PT4H"}, "afternoon": {"start": "20:00", "length": "PT3H30M"}}
```

```json
{"type": "rotating", "name": "Planta", "start": "2026-01-05", "rotation": [
  {"name": "Mañana", "slot": {"start": "07:00", "length": "PT8H"}},
  {"name": "Tarde", "slot": {"start": "15:00", "length": "PT8H"}},
  {"name": "Noche", "slot": {"start": "23:00", "length": "PT8H"}},
  null]}
```

```json
{"type": "on-call", "name": "Urgencias", "cycle": {"start": "2026-01-05", "length": 4},
 "slot": {"start": "08:00", "length": "PT24H"}}
```

### Which schedule applies

Personal assignments go before those of the department. Among those covering the date, the one with the latest start wins; if they start on the same day, the last one registered.

**Exceptions.** There are two kinds. When a whole day is free for a schedule, it is a **public holiday** of that schedule: it produces no periods on that date, so nobody is absent and whoever works appears with `UNSCHEDULED_WORK`. Holidays belong to a schedule and not to the whole company because an office closes at Christmas and a hospital does not. When only one person or department changes, it is an assignment for those dates.

**Which day a shift belongs to.** The day on which it starts. A night shift from 23:00 to 07:00 counts entirely on the first day.

### Status

| Status | When |
|---|---|
| `PENDING_EXIT` | There is an entry without an exit and the period is over |
| `ABSENT` | The period has started, the tolerance has passed and there are no clockings |
| `INCIDENT` | There is any incident other than a late arrival |
| `LATE` | The only incidents are late arrivals |
| `PRESENT` | There are clockings and no incidents |
| `EXPECTED` | There is a schedule that day, but it is not time yet |
| `DAY_OFF` | The schedule has no periods that day |

The first row that matches wins.

### Incidents

Each one is a small class that implements `IncidentRule`. A new rule is a new class in the list of `IncidentRules` and a new value in `IncidentType`; the other rules are not touched.

| Incident | When |
|---|---|
| `LATE_ARRIVAL` | Entry later than the start plus the tolerance (5 minutes by default) |
| `EARLY_DEPARTURE` | Last exit before the end minus the tolerance. It appears when the period is over, because the person could still come back |
| `ABSENCE` | No work during a planned period |
| `MISSING_EXIT` | Entry never closed |
| `MISSING_ENTRY` | Exit without its entry |
| `UNSCHEDULED_WORK` | Work outside any planned period, or without a schedule |
| `SHORT_REST` | Less than 12 hours since the previous working day |
| `OVERTIME` | More than 9 ordinary hours in a day |
| `MISSING_BREAK` | More than 6 hours in a row without a break of 15 minutes. Off by default |

## HTTP contract

JSON in UTF-8. Dates are `2026-12-23`, times `2026-12-23T08:00:00` (local time, without zone) and durations ISO 8601 (`PT7H30M`). Every service also answers `GET /health` with `OK`.

### Errors

Every error has the same body:

```json
{"error": "Employee not found: 9999"}
```

| Status | Meaning | Example |
|---|---|---|
| 400 | Incomplete or invalid data | `Missing firstName`, `Invalid type: LUNCH`, `Date in the future: 2027-06-01` |
| 401 | Missing or wrong terminal key | `Missing or invalid terminal key` |
| 404 | It does not exist, or no schedule applies on that date | `Employee not found: 9999`, `No assignment of employee 0101 covers 2025-06-02` |
| 409 | It contradicts what is already registered | `Incoherent clocking: OUT of 0102 at 2026-12-23T17:22:35`, `Employee already exists: 0101` |
| 502 | Another service answered something that cannot be used | |
| 503 | Another service, the database or the broker is unavailable | |

The fixed words that start each message are part of the contract: the web applications use them to choose what to tell the user.

### employee-service · 8080

| Method and route | Answer |
|---|---|
| `POST /v1/employees` | 201 with the employee |
| `GET /v1/employees` | 200 with the list |
| `GET /v1/employees/{code}` | 200 with the employee |
| `POST /v1/employees/{code}/termination` | 200 with the employee and their last day. Cannot be undone |

```json
{"code": "0101", "firstName": "Ana", "lastName": "Suárez", "department": "Oficina", "hiredOn": "2025-02-03"}
```

```json
{"date": "2026-12-31"}
```

The code has 1 to 20 letters, digits or hyphens. It does not distinguish upper and lower case. The answers include `leftOn` when the person has left.

### schedule-service · 8081

| Method and route | Answer |
|---|---|
| `POST /v1/schedules` | 201 with `{"id": "…"}` |
| `GET /v1/schedules` | 200 with the list |
| `GET /v1/schedules/{id}` | 200 with the schedule |
| `GET /v1/schedules/{id}/periods?from=&to=` | 200 with the periods between two times, 31 days at most |
| `POST /v1/schedules/{id}/holidays` | 201 with the holiday. 409 if that date was already one |
| `GET /v1/schedules/{id}/holidays` | 200 with the holidays of the schedule, by date |

The body of a schedule is one of the four in [Types of schedule](#types-of-schedule). A period looks like this:

```json
{"label": "Oficina", "start": "2026-12-23T08:00", "end": "2026-12-23T15:00", "onCall": false}
```

And a public holiday:

```json
{"date": "2026-12-25", "name": "Navidad"}
```

### assignment-service · 8082

| Method and route | Answer |
|---|---|
| `POST /v1/assignments` | 201 with `{"id": "…"}` |
| `GET /v1/assignments` | 200 with the list |
| `GET /v1/assignments/{id}` | 200 with the assignment |
| `GET /v1/employees/{code}/assignments` | 200 with the history of a person |
| `GET /v1/departments/{name}/assignments` | 200 with the history of a department |
| `GET /v1/employees/{code}/assignments/applicable?date=` | 200 with the one that applies that day |

```json
{"employee": "0101", "scheduleId": "3b02f911-a0ac-4fae-aa41-45919c8b0e51", "start": "2026-12-23", "end": "2026-12-23"}
```

Either `employee` or `department`, never both. `end` is optional.

### clocking-service · 8083

| Method and route | Answer |
|---|---|
| `POST /v2/clockings` | 201 with `{"id": "…"}`. The time is set by the server |
| `POST /v1/clockings` | 201 with `{"id": "…"}`. The time is sent by the terminal. Needs the header `Terminal-Key` |
| `GET /v1/clockings` | 200 with the list |
| `GET /v1/clockings/{id}` | 200 with the clocking |
| `GET /v1/employees/{code}/clockings?from=&to=` | 200 with the clockings between two times |
| `GET /v1/employees/{code}/clockings/months/{month}` | 200 with the sealed CSV of a month (`2026-12`) |
| `GET /v1/employees/{code}/clockings/chain` | 200 with the state of the chain |

```json
{"employee": "0101", "type": "IN", "origin": "WEB"}
```

```json
{"employee": "0101", "type": "IN", "origin": "TERMINAL", "time": "2026-12-23T07:58:00"}
```

Both versions live together because they answer different needs. A physical terminal may lose the connection and send its clockings later, so it needs to say the time; in exchange it must identify itself with a key, and only the origin `TERMINAL` is accepted. From any other device the time is never trusted. The kiosk uses `/v1/clockings`.

```json
{"clockings": 26, "intact": true, "head": "a8c699d2a4e629b588b8e26e89ba60e0b98b8d6e56fe283e67364e2c05eedecd"}
```

If the chain is broken, `intact` is `false` and `brokenAt` has the id of the first altered clocking.

### presence-service · 8084

| Method and route | Answer |
|---|---|
| `GET /v1/employees/{code}/presence?date=` | 200 with the presence of a person on a day |
| `GET /v1/employees/{code}/report?from=&to=` | 200 with the totals and each day, 31 days at most |
| `GET /v1/presence?date=` | 200 with the presence of everyone who has a schedule or clockings that day, by employee code |
| `GET /v1/incidents?from=&to=&type=` | 200 with the incidents, by employee code. `type` is optional and can be repeated |
| `GET /v1/alerts` | 200 with the pending alerts |
| `DELETE /v1/alerts/{id}` | 204. The alert has been dealt with |

```json
{"date": "2026-12-22", "status": "INCIDENT", "scheduled": "PT7H", "worked": "PT6H26M", "overtime": "PT0S",
 "deviation": "PT-34M", "incidents": [{"type": "EARLY_DEPARTURE", "time": "2026-12-22T14:25"}]}
```

## Configuration

Nothing depends on the machine: there are no absolute paths in the code, and addresses, ports and passwords come from environment variables. Docker Compose reads the secrets from `.env`, which is not in the repository.

**Change the values of `.env` before any real use.** Those of `.env.example` are public.

| Variable in `.env` | For |
|---|---|
| `POSTGRES_PASSWORD` | Administrator of PostgreSQL |
| `EMPLOYEE_DB_PASSWORD`, `SCHEDULE_DB_PASSWORD`, `ASSIGNMENT_DB_PASSWORD`, `CLOCKING_DB_PASSWORD` | User of each database. They are created the first time, with the volume empty |
| `TERMINAL_KEY` | Key shared by the kiosk and `clocking-service`. It never reaches the browser |
| `BROKER_USER`, `BROKER_PASSWORD` | ActiveMQ |
| `SAMPLE_DATA` | Optional. `true` starts with some sample people and schedules, without clockings |

The rules of `presence-service` can also be changed, in its `environment` block of `docker-compose.yml`. `PRESENCE_TOLERANCE` and `ALERT_WINDOW` are not there because they use the default; they are added in the same way.

| Variable | Default | For |
|---|---|---|
| `PRESENCE_TOLERANCE` | `PT5M` | Minutes of courtesy on entry and exit |
| `MIN_REST` | `PT12H` | Minimum rest between working days |
| `MAX_DAILY_WORK` | `PT9H` | Ordinary hours per day |
| `BREAK_AFTER`, `MIN_BREAK` | `PT6H`, `PT15M` | Break in a long day |
| `CLOCKED_BREAKS` | `false` | `true` if breaks are clocked, which turns on `MISSING_BREAK` |
| `ALERT_WINDOW` | `PT15M` | Clockings older than this give no alert |

<details>
<summary>Running the modules without Docker</summary>

They need Java 27, a PostgreSQL with the four databases and users of [`docker/postgres/init.sh`](docker/postgres/init.sh), and an ActiveMQ. Those of Docker Compose do not publish their ports, so they cannot be used from outside. `mvn package` leaves an executable JAR in the `target` directory of each module, and every [release](https://github.com/DaviddMonzon/control-presencia/releases) includes them.

| Variable | Default |
|---|---|
| `EMPLOYEE_DB_URL`, `SCHEDULE_DB_URL`, `ASSIGNMENT_DB_URL`, `CLOCKING_DB_URL` | `jdbc:postgresql://localhost:5432/employees`, `…/schedules`, `…/assignments`, `…/clockings` |
| `EMPLOYEE_DB_USER`, `SCHEDULE_DB_USER`, `ASSIGNMENT_DB_USER`, `CLOCKING_DB_USER` | `employee`, `schedule`, `assignment`, `clocking` |
| `EMPLOYEE_PORT`, `SCHEDULE_PORT`, `ASSIGNMENT_PORT`, `CLOCKING_PORT`, `PRESENCE_PORT` | 8080 to 8084 |
| `CLOCKING_APP_PORT`, `REPORT_APP_PORT`, `ADMIN_APP_PORT` | 8090 to 8092 |
| `EMPLOYEE_SERVICE_URL`, `SCHEDULE_SERVICE_URL`, `ASSIGNMENT_SERVICE_URL`, `CLOCKING_SERVICE_URL`, `PRESENCE_SERVICE_URL` | `http://localhost:8080` to `8084` |
| `BROKER_URL` | `tcp://localhost:61616` |
| `REPORT_TIMEOUT` | `PT3M`. How long `report-app` waits for a calculation |

</details>

## Dependencies

| Dependency | Version | Used by | For |
|---|---|---|---|
| Java (Eclipse Temurin) | 27 | Every module | Language and execution |
| Javalin | 7.2.4 | Every module | HTTP server |
| Gson | 2.15.0 | Every module | JSON |
| PostgreSQL and its JDBC driver | 18 and 42.7.15 | The four services that store data | Database |
| HikariCP | 7.1.0 | The four services that store data | Connection pool |
| ActiveMQ and its client | 6.4.0 | `clocking-service`, `presence-service` | Message broker |
| JMustache | 1.16 | The three web applications | HTML templates |
| JUnit | 5.11.4 | Tests of every module | Tests |
| Testcontainers | 2.0.5 | Tests of the four services that store data | Real PostgreSQL in the tests |

Maven downloads the libraries and packs each module, with what it needs, in one executable JAR.

## Persistence and traceability

PostgreSQL 18, in a Docker volume that survives `docker compose down`. There is one server with four databases and a different user for each.

```mermaid
erDiagram
    employees ||--o{ clockings : "clocks in and out"
    employees |o--o{ assignments : "by code or by department"
    schedules ||--o{ assignments : "is followed in"
    schedules ||--o{ holidays : "is free on"
    employees {
        text code PK
        text first_name
        text last_name
        text department
        date hired_on
        date left_on "empty while working"
        timestamptz created
        timestamptz updated
    }
    schedules {
        text id PK
        text json "type, slots, shifts or guard"
        timestamptz created
    }
    holidays {
        text schedule_id PK
        date date PK
        text name
        timestamptz created
    }
    assignments {
        text id PK
        text employee "or department, never both"
        text department
        text schedule_id
        date start_date
        date end_date "empty if open"
        timestamptz created
    }
    clockings {
        text id PK
        text employee
        timestamp time
        text type "IN or OUT"
        text origin "TERMINAL, WEB or MOBILE"
        text previous "seal of the previous one"
        text seal
        timestamptz created
    }
```

Each table is in the database of its own service, so the lines are not foreign keys: the service checks them before saving, over HTTP when the data belongs to another one. `schedules` and `holidays` share the database of `schedule-service`. All the tables but `holidays` also have `insertion_order`. A schedule is stored as JSON because each type has different data and it is always read whole.

What has happened is not rewritten:

- **Clockings are only added.** No route changes or deletes one.
- **Schedules do not change**, except for the holidays that are added to them. A different timetable is a new schedule and a new assignment, so past days are still calculated with the schedule of that time.
- **Assignments are only added**, and their history can be consulted.
- **Leaving is a date**, not a deletion: the clockings of that person remain.

Every table keeps, in `created`, when the row was registered. That time is different from the one of the clocking, so a clocking sent late by a terminal can be recognized. `employees` also records in `updated` when someone's leaving was registered.

`presence-service` has no database on purpose. Status and incidents are deduced from the data of the other four; storing them would create a second truth that becomes outdated when a late clocking or a new assignment arrives.

## Own contribution: a legal and verifiable record

Attendance control exists because the law requires it, so the record is only useful if it can be trusted and if it warns when a limit is passed. This contribution adds both things to what the system already stores and calculates: a seal on each clocking, and rules and alerts about working time.

### Sealed clockings

[Article 34.9 of the Spanish Workers' Statute](https://www.boe.es/buscar/act.php?id=BOE-A-2015-11430) requires a daily record of working hours, kept for four years. The [guide of the Ministry of Labour](https://www.mites.gob.es/ficheros/ministerio/GuiaRegistroJornada.pdf) asks for it to be reliable and impossible to alter afterwards.

Each clocking carries a SHA-256 seal calculated from its own data and the seal of the previous clocking of that person. Changing or removing an old one, or its seal, even directly in the database, breaks the chain from there on, and the application says where:

![A chain broken by a clocking changed in the database](documents/screenshots/report-broken-chain.png)

The monthly CSV includes the seals, so anyone who receives it (the worker, an inspector) can check it without access to the system. The seal is the SHA-256 of `previous|id|employee|time|type|origin`.

### Limits on working time

Three rules warn about limits of the Workers' Statute: 12 hours of rest between working days and 9 ordinary hours a day (art. 34.3), and a break of 15 minutes after 6 hours in a row (art. 34.4). Hours over the ninth are added up as overtime for each day and period, as art. 35.5 asks.

They are **warnings, not infringements**: a collective agreement can set other limits, and shift work can shorten the rest if it is compensated. That is why the limits can be configured. Guards are excluded from the limit of 9 hours and from the break, because they have their own rules, but the rest after a guard is checked.

### Alerts

When someone clocks, `clocking-service` publishes it in the broker and `presence-service` checks whether it causes a late arrival, a short rest, overtime or a missing break. If so, an alert waits in a queue until somebody dismisses it in Reports. If the broker is down, people can still clock.

## Verification

### Automated tests

```bash
mvn test
```

It needs Java 27, Maven and Docker running: the PostgreSQL adapters are tested against a real PostgreSQL that Testcontainers starts. There are 986 tests, in all the modules. GitHub Actions runs them on every push to `develop` and `master` ([workflow](.github/workflows/tests-and-release.yaml)), and a version tag also publishes the release with the JARs.

| Module | Tests |
|---|---|
| `employee-service` | 57 |
| `schedule-service` | 173 |
| `assignment-service` | 97 |
| `clocking-service` | 154 |
| `presence-service` | 241 |
| `clocking-app` | 71 |
| `report-app` | 82 |
| `admin-app` | 111 |
| **Total** | **986** |

### Results of the manual checks

Done on a clean copy started with Docker and the demonstration data, on 28 December 2026:

| Check | Result |
|---|---|
| Continuous day, `0102` on 14 December | `PRESENT`, 7 h planned and 7 h 6 min worked |
| Split day, `0201` on 15 December | `PRESENT`, 7 h 30 min planned in two periods and 7 h 38 min worked |
| Night shift, `0301` on 16 December | `PRESENT`, the 8 h count on the day it starts |
| 24-hour guard, `0401` on 15 December | `PRESENT`, the 24 h count on the day it starts, and the next one is `DAY_OFF` |
| Late entry, `0101` | 201, status `LATE` and an alert in Reports |
| Second entry in a row | 409 `Incoherent clocking` |
| Exit without an entry | 409 `Incoherent clocking` |
| Unknown person | 404 `Employee not found` |
| Person who has left, `0402` | 409 `Employee not active` |
| No schedule on that date | 404 `No assignment of employee` |
| Missing data | 400 `Missing firstName` |
| Terminal clocking without the key | 401 `Missing or invalid terminal key` |
| Public holiday added to a schedule | Whoever was `ABSENT` becomes `DAY_OFF`, and whoever worked gets `UNSCHEDULED_WORK`. The day before and the day after do not change |
| The same holiday twice | 409 `Holiday already exists` |
| Clocking changed directly in the database | The chain stops being intact and says which one is broken |
| Broker stopped | The clocking is saved, 201 |
| `docker compose down` and `up` | The same clockings and assignments as before |

### Repeating them with the demonstration data

| Case | How to see it |
|---|---|
| Continuous schedule | Administration → Horarios → Oficina |
| Split schedule | Administration → Horarios → Restaurante |
| Shifts and guards | Administration → Horarios → Planta and Urgencias |
| Public holiday | Administration → Horarios → Oficina → Festivos: add today and look at Reports → Día |
| Correct entry and exit | Kiosk with a code that has a schedule now, then Reports → Por empleado |
| Late arrival, early departure and other incidents | Reports → Incidencias |
| Query by person and period | Reports → Por empleado, `0102` |
| Absence | Reports → Por empleado, `0101`: Ana has not clocked this week. On a Monday it appears after 08:05. Look at it before running the commands below, which clock her in |
| Person who has left | Kiosk with `0402` |
| Data survives a restart | `docker compose down`, `docker compose up -d` and reload Reports |

### Errors from the terminal

With the demonstration data just loaded, in Bash (on Windows, Git Bash):

```bash
# Unknown employee: 404
curl -i -X POST localhost:8083/v2/clockings -d '{"employee":"9999","type":"IN","origin":"WEB"}'

# Entry, and the same entry again: 201 and then 409
curl -i -X POST localhost:8083/v2/clockings -d '{"employee":"0101","type":"IN","origin":"WEB"}'
curl -i -X POST localhost:8083/v2/clockings -d '{"employee":"0101","type":"IN","origin":"WEB"}'

# Exit, and an exit without an entry: 201 and then 409
sleep 1
curl -i -X POST localhost:8083/v2/clockings -d '{"employee":"0101","type":"OUT","origin":"WEB"}'
curl -i -X POST localhost:8083/v2/clockings -d '{"employee":"0101","type":"OUT","origin":"WEB"}'

# No schedule assigned on that date: 404
curl -i "localhost:8082/v1/employees/0101/assignments/applicable?date=2025-06-02"

# Incomplete data: 400
curl -i -X POST localhost:8080/v1/employees -d '{"code":"0999"}'

# Time sent without the terminal key: 401
curl -i -X POST localhost:8083/v1/clockings -d '{"employee":"0101","type":"IN","origin":"TERMINAL","time":"2026-12-23T08:00:00"}'
```

### Breaking a chain

This changes a clocking behind the application's back. Afterwards, Reports → Registro sellado shows the chain of `0102` as broken:

```bash
docker compose exec postgres psql -U postgres -d clockings -c "UPDATE clockings SET time = time - INTERVAL '10 minutes' WHERE id = (SELECT id FROM clockings WHERE employee = '0102' ORDER BY insertion_order DESC LIMIT 1)"
```

## How it was built

The history of commits and version tags shows the work step by step, from 4 December 2026: each service first, then the connections between them, the own contribution and the web applications.

| Version | Main change |
|---|---|
| 0.1.0 to 0.5.0 | One service per version: schedules, employees, assignments, clockings and presence |
| 0.6.0 | Review before connecting them. The incident rules, all in one class, became one class each |
| 0.7.0 | SQLite replaced by PostgreSQL in Docker. Only the persistence adapters and `Main` changed, not the domain |
| 0.8.0, 0.9.0 | Versioned routes, fluent schedules, and the broker with alerts |
| 0.10.0, 0.11.0 | Sealed clockings and limits on working time |
| 0.12.0 | Review of the backend, and tests in GitHub Actions |
| 0.13.0 | The three web applications |
| 1.0.0 | Public holidays, corrections after using the whole application, and this document |

Using the finished application brought out errors that the tests had not covered. These are some of them, each one corrected with its test:

- Whoever left the company during a night shift could not clock the last exit.
- A schedule that started at midnight was drawn as starting at 24.
- An incident after midnight opened the wrong day in Reports.
- A seal replaced with an invalid text caused an error instead of showing the chain as broken.

**Simple and immutable code.** There are no setters and no field is reassigned: the model is made of records that check their data when they are created. The average cyclomatic complexity is about 1.6 per method, and the average class has fewer than 20 lines.

## Known limits

**Calculation rules**

- Times have no zone. All the services use the one of the Canary Islands (`TZ` in `docker-compose.yml`), and the length of a shift during the night of a clock change is wrong by one hour.
- If someone changes schedule from one day to the next, a night shift between the two may count on both days.
- An assignment with a past date changes the calculation of those days. `created` shows when it was registered.
- Public holidays are added by hand to each schedule, and one added by mistake cannot be removed. The way back is to assign another schedule with the same hours for that day.
- Weekly rest, the annual average of 40 hours, the yearly maximum of overtime and the rules for minors are not checked: they need data that the system does not have.

**Incidents**

- There are no reasons for an absence, such as leave or illness: that day appears as an absence, unless the person is assigned another schedule for it.
- A clocking cannot be corrected from the application. A forgotten exit remains as an incident.
- A second entry is accepted 12 hours after the previous one, and so is a second exit, so that somebody who forgot to clock is not blocked. What is missing appears as an incident.
- `PRESENT` means that the day is going well, not that the person is inside at this moment.

**Concurrency and failures**

- Each service is meant to run as a single instance: the order of the clockings is protected inside the process.
- If the broker is down when someone clocks, the clocking is stored but its alert is lost. The incident is still visible in Reports.

**Security and permissions**

- There is no login. Reports and Administration must stay in a trusted network, and in the kiosk anyone who knows a code can clock with it.
- The seal detects changes, but somebody with full control of the database could recalculate a whole chain or remove its last clockings. The CSV already delivered would prove it.

## Design decisions

| Decision | Reason | Cost accepted |
|---|---|---|
| Five services instead of one | Each one changes for a different reason, and the calculation is separate from the data it uses | More pieces to start, and failures between them to handle |
| `Schedule` is a sealed interface | The compiler warns if a type is missing where the JSON is written | A new type requires changing that class |
| Fluent construction of schedules (`continuous("Office").between(MONDAY, FRIDAY).at(8, 0).lasting(ofHours(7))`) | It reads like the timetable, and a step cannot be skipped | Some small classes for the steps |
| HTTP for questions, broker for facts | A query needs its answer now; an alert must not slow down or block a clocking | One more server |
| Pages generated on the server | The frontends keep the same language and structure as the backend, with very little JavaScript | Each action loads a page |
