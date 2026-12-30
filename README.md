# IT Support Tickets

Semester project for **Team Project – IT**, Vistula University.

A web application for a small IT helpdesk. Staff register customers, record their IT problems as tickets, and track each ticket until it is resolved.

**Authors:** 79839 ([tori-79839](https://github.com/tori-79839)) and 79793 ([farai-79793](https://github.com/farai-79793))

## Features

- Create, view, edit and delete customers
- Create, view, edit and delete tickets, each linked to a customer
- Set the priority (LOW, MEDIUM, HIGH) and status (OPEN, IN_PROGRESS, RESOLVED)
- Filter tickets by status
- See ticket statistics by status and priority
- Input validation with clear error messages
- Data is kept after the application restarts

**Typical workflow:** add a customer → create a ticket for them → change the status to IN_PROGRESS, then RESOLVED → check the statistics.

## Technologies

Java 17, Spring Boot (Web, Data JPA, Validation), H2 database, HTML, CSS, JavaScript, JUnit, Maven.

## Architecture

```mermaid
flowchart LR
    B[Browser<br/>HTML, CSS, JavaScript] -->|JSON over HTTP| C[Controllers<br/>REST API]
    C --> R[Repositories<br/>Spring Data JPA]
    R -->|SQL| D[(H2 database<br/>data folder)]
```

- **Controllers** receive HTTP requests, check the input and return JSON.
- **Repositories** read and write the database.
- **ErrorHandler** turns errors into JSON messages with the right HTTP status.

One customer can have many tickets:

```mermaid
erDiagram
    CUSTOMERS ||--o{ TICKETS : has
    CUSTOMERS {
        bigint id PK
        varchar name
        varchar email
    }
    TICKETS {
        bigint id PK
        varchar title
        varchar description
        varchar status
        varchar priority
        timestamp created_at
        bigint customer_id FK
    }
```

## How to run

You need JDK 17 or newer. No database installation is needed.

**IntelliJ IDEA**

1. Clone this repository and open its folder in IntelliJ.
2. Wait until the Maven dependencies are downloaded.
3. Run `HelpdeskApplication`.
4. Open http://localhost:8080

**Command line** (needs Maven)

```
mvn spring-boot:run
```

The data is saved in the `data` folder. To start with an empty database, stop the application and delete that folder.

**Tests:** run `mvn test`, or right-click `src/test/java` in IntelliJ and choose the option to run all tests.

## REST API

| Method | URL | Description |
|---|---|---|
| GET | `/api/customers` | List customers |
| GET | `/api/customers/{id}` | Get one customer |
| POST | `/api/customers` | Create a customer |
| PUT | `/api/customers/{id}` | Update a customer |
| DELETE | `/api/customers/{id}` | Delete a customer |
| GET | `/api/tickets` | List tickets |
| GET | `/api/tickets?status=OPEN` | List tickets with one status |
| GET | `/api/tickets/{id}` | Get one ticket |
| POST | `/api/tickets` | Create a ticket |
| PUT | `/api/tickets/{id}` | Update a ticket |
| DELETE | `/api/tickets/{id}` | Delete a ticket |
| GET | `/api/statistics` | Count tickets by status and priority |

**Example: create a customer**

`POST /api/customers`

```json
{ "name": "Anna Nowak", "email": "anna@example.com" }
```

Response, `201 Created`:

```json
{ "id": 1, "name": "Anna Nowak", "email": "anna@example.com" }
```

**Example: create a ticket**

`POST /api/tickets`

```json
{
  "title": "Printer not working",
  "description": "Second floor",
  "status": "OPEN",
  "priority": "HIGH",
  "customerId": 1
}
```

**Errors** look like `{ "message": "Title is required" }`:

| Status | Meaning |
|---|---|
| 400 | Invalid input |
| 404 | The customer or ticket does not exist |
| 409 | The customer still has tickets, so cannot be deleted |

## Screenshots

![Tickets page](docs/tickets.png)
![Customers page](docs/customers.png)
![Statistics page](docs/statistics.png)

## Individual contributions

| Student | Work |
|---|---|
| 79839 | Project setup, error handling, customers (API, page, tests), documentation |
| 79793 | Tickets (API, filter, page, tests), statistics |

Each part was added through a Pull Request reviewed by the other team member.
