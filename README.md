# First Java CRUD REST

Customer management application built with Spring Boot, Spring Data JPA, H2 and
Vaadin. It exposes the same data twice: through the graphical user interface of
the previous assignment and through a REST API added in this assignment.

- **Author:** Kateryna Kalyna
- **Vistula student ID:** 72354
- **Course:** Team Project &ndash; IT
- **Version:** 1.0.0
- **Starting point:** [crud-with-vaadin](https://github.com/vistula-team-project-72354/crud-with-vaadin),
  the repository of the previous *First Java CRUD* assignment. That repository
  was left untouched; every change of this assignment is committed here.

## Requirements

- JDK 21 or newer, with `JAVA_HOME` pointing to it.
- Internet access on the first run, to download dependencies.
- Port 8080 free.

Maven does not have to be installed: the repository contains the Maven wrapper.

## Run the application

Windows (PowerShell), from the repository root:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux or macOS:

```sh
sh mvnw spring-boot:run
```

Wait for the startup message, then open:

| Address | What it is |
|---|---|
| http://localhost:8080/ | graphical user interface (Vaadin) |
| http://localhost:8080/api-test.html | page for sending test requests to the REST API |
| http://localhost:8080/api/customers | the REST API itself |

Five sample customers are inserted at startup. The database is in memory, so
every restart starts from those five customers again.

Press `Ctrl+C` in the terminal to stop the application.

## Graphical user interface

The interface of the previous assignment still works and now also shows the
email address:

- **Create:** *Add customer*, fill in the fields, *Save*.
- **Read:** the grid lists the customers.
- **Update:** select a row, change the fields, *Save*.
- **Delete:** select a row, *Delete*.
- **Filter:** type the beginning of a last name in the filter field.

The interface and the REST API use the same repository, so a customer created
through the API appears in the grid after a refresh and the other way round.

## REST API

All endpoints exchange JSON.

| Method | Endpoint | Description | Status codes |
|---|---|---|---|
| `GET` | `/api/customers` | all customers | `200 OK` |
| `GET` | `/api/customers?name=John` | customers whose first or last name contains the text, letter case ignored | `200 OK` |
| `GET` | `/api/customers/{id}` | one customer | `200 OK`, `404 Not Found`, `400 Bad Request` |
| `POST` | `/api/customers` | create a customer | `201 Created`, `400 Bad Request` |
| `PUT` | `/api/customers/{id}` | update a customer | `200 OK`, `400 Bad Request`, `404 Not Found` |
| `DELETE` | `/api/customers/{id}` | delete a customer | `204 No Content`, `404 Not Found` |
| `GET` | `/api/customers/statistics` | number of customers, contributed by the project partner | `200 OK` |
| `GET` | `/api/info` | student ID, application name and version; no authentication | `200 OK` |

### Customer

```json
{
  "id": 1,
  "firstName": "Jack",
  "lastName": "Bauer",
  "email": "jack.bauer@example.com"
}
```

`POST` and `PUT` accept `firstName`, `lastName` and `email`; `id` is generated
by the application and ignored in the request body. All three fields are
required, `email` has to be a valid address, `firstName` and `lastName` are at
most 100 characters. A broken rule gives `400 Bad Request`:

```json
{
  "timestamp": "2026-12-05T17:21:44.512+01:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/customers",
  "fieldErrors": {
    "firstName": "firstName must not be blank",
    "email": "email must be a valid email address"
  }
}
```

An unknown identifier gives `404 Not Found`:

```json
{
  "timestamp": "2026-12-05T17:22:03.880+01:00",
  "status": 404,
  "error": "Not Found",
  "message": "Customer with id 999 not found",
  "path": "/api/customers/999"
}
```

## Example requests

The examples use `curl`. In PowerShell write `curl.exe`, because `curl` alone
is an alias of `Invoke-WebRequest` there.

```powershell
curl.exe http://localhost:8080/api/info
```

```powershell
curl.exe http://localhost:8080/api/customers
```

```powershell
curl.exe "http://localhost:8080/api/customers?name=Bauer"
```

```powershell
curl.exe http://localhost:8080/api/customers/1
```

```powershell
curl.exe -i -X POST http://localhost:8080/api/customers -H "Content-Type: application/json" -d "{\"firstName\":\"Grace\",\"lastName\":\"Hopper\",\"email\":\"grace.hopper@example.com\"}"
```

```powershell
curl.exe -i -X PUT http://localhost:8080/api/customers/1 -H "Content-Type: application/json" -d "{\"firstName\":\"Jack\",\"lastName\":\"Bauer\",\"email\":\"jack.bauer@ctu.gov\"}"
```

```powershell
curl.exe -i -X DELETE http://localhost:8080/api/customers/5
```

```powershell
curl.exe -i http://localhost:8080/api/customers/999
```

```powershell
curl.exe http://localhost:8080/api/customers/statistics
```

## Tests

```powershell
.\mvnw.cmd test
```

The test suite covers the user interface of the previous assignment and the new
REST API: every CRUD endpoint, filtering by name, `/api/info`, and the `400`
and `404` answers. The test of `/api/customers/statistics` comes with the pull
request of the project partner.

Requests can also be sent by hand with:

- `api-test.html`, served by the application at
  http://localhost:8080/api-test.html,
- `api-tests.http`, a request collection for the IntelliJ IDEA HTTP client,
- `curl`, as in the examples above.

## Documentation

Screenshots are in the [`doc`](doc) directory.

| File | What it shows |
|---|---|
| [`01-application-running.png`](doc/01-application-running.png) | the application running locally, graphical interface |
| [`02-startup-logs.png`](doc/02-startup-logs.png) | startup log of the running application |
| [`03-get-all-customers.png`](doc/03-get-all-customers.png) | `GET /api/customers` |
| [`04-get-customer-by-id.png`](doc/04-get-customer-by-id.png) | `GET /api/customers/{id}` |
| [`05-filter-customers.png`](doc/05-filter-customers.png) | `GET /api/customers?name=Bauer` |
| [`06-post-customer.png`](doc/06-post-customer.png) | `POST /api/customers`, `201 Created` |
| [`07-put-customer.png`](doc/07-put-customer.png) | `PUT /api/customers/{id}`, `200 OK` |
| [`08-delete-customer.png`](doc/08-delete-customer.png) | `DELETE /api/customers/{id}`, `204 No Content` |
| [`09-error-404.png`](doc/09-error-404.png) | `404 Not Found` for a customer that does not exist |
| [`10-error-400.png`](doc/10-error-400.png) | `400 Bad Request` for invalid data |
| [`11-api-info.png`](doc/11-api-info.png) | `GET /api/info` |
| [`12-statistics.png`](doc/12-statistics.png) | `GET /api/customers/statistics` |
| [`13-tests-passing.png`](doc/13-tests-passing.png) | the test suite passing |

## Team collaboration

Work in pairs with **Denys Rybka, student ID 71661**.

| Pull request | Author | What it adds |
|---|---|---|
| _to be filled in_ | Denys Rybka (71661) | `GET /api/customers/statistics` in this repository |
| _to be filled in_ | Kateryna Kalyna (72354) | `GET /api/customers/statistics` in the partner's repository |

## Project structure

```
src/main/java/com/example/crudwithvaadin/
├── CrudWithVaadinApplication.java   application entry point and sample data
├── Customer.java                    JPA entity: id, firstName, lastName, email
├── CustomerRepository.java          Spring Data repository and query methods
├── CustomerEditor.java              Vaadin form
├── MainView.java                    Vaadin grid, filter and layout
└── api/
    ├── CustomerRestController.java  /api/customers endpoints
    ├── CustomerRequest.java         request body with validation rules
    ├── CustomerNotFoundException.java
    ├── ApiError.java                body of the error answers
    ├── ApiExceptionHandler.java     exception to HTTP status mapping
    ├── InfoController.java          /api/info
    └── AppInfo.java                 body of /api/info

src/main/resources/
├── application.properties           student ID, application name, version
└── static/api-test.html             page for sending test requests

src/test/java/com/example/crudwithvaadin/
├── CrudWithVaadinApplicationTests.java
├── CustomerEditorTests.java
├── MainViewTests.java
└── api/
    ├── CustomerRestControllerTests.java
    └── InfoControllerTests.java
```
