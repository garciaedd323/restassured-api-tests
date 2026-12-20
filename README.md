# Rest Assured API Tests

API test automation in Java with Rest Assured, JUnit and Gradle against [Restful-Booker](https://restful-booker.herokuapp.com), a public practice API for hotel bookings.

[![API tests](https://github.com/garciaedd323/restassured-api-tests/actions/workflows/api-tests.yml/badge.svg)](https://github.com/garciaedd323/restassured-api-tests/actions/workflows/api-tests.yml)

The same API is also tested with Playwright and TypeScript in [playwright-e2e-api-suite](https://github.com/garciaedd323/playwright-e2e-api-suite), so both approaches can be compared side by side.

## What's tested

| Test | Request | What it checks |
|---|---|---|
| Health check | `GET /ping` | The API is up |
| Create | `POST /booking` | Returns an id and the **whole** booking body matches what was sent |
| Update | `PUT /booking/{id}` with auth token | The **whole** response matches the new data |
| Delete | `DELETE /booking/{id}` with auth token | Deletion succeeds, and a follow-up `GET` returns `404` (checks the effect, not only the response) |

## Test design

- **Given / When / Then:** each test is one readable Rest Assured chain, in BDD style.
- **Full body comparison:** responses are compared with the complete expected object, not one field. This caught a validation bug (see below) that a single-field check missed.
- **Login once:** the auth token is requested in `@BeforeAll` and shared by all tests.
- **Automatic cleanup:** every booking a test creates is tracked, and `@AfterEach` deletes it even if the test fails, so no test data is left behind. The delete test removes its own booking from the list, because it already deleted it.
- **Test data in one place:** request bodies live in `BookingData` and `UserData`.

## API findings

While automating, these behaviors that differ from HTTP conventions were found and documented in the tests:

| Request | Expected by convention | Actual |
|---|---|---|
| `GET /ping` | `200 OK` | `201 Created` |
| `DELETE /booking/{id}` | `200` or `204` | `201 Created` |
| `DELETE` on a booking that no longer exists | `404 Not Found` | `405 Method Not Allowed` |
| `POST /booking` with `"depositpaid": 3500` (a number, not a boolean) | `400 Bad Request` | `200`, silently stored as `true` |

## Tech stack

- Java 17
- [Rest Assured](https://rest-assured.io) 7 with the GPath JSON path engine and Jackson for serialization
- JUnit 6
- Gradle (wrapper included)
- GitHub Actions, with Gradle cache and the HTML test report uploaded as an artifact

> Since Rest Assured 7, the JSON path engine and the JSON serializer are separate dependencies. See `build.gradle`.

## Project structure

```
src/test/java/com/garciaedd323/booker/
  HealthTest.java    Health check
  BookingTest.java   Create, update and delete, with token and cleanup
  BookingData.java   Booking request bodies
  UserData.java      Login credentials (public demo credentials)
.github/workflows/
  api-tests.yml      Runs the tests on every push and pull request
```

## How to run

Requires Java 17 or later. Gradle does not need to be installed.

```bash
./gradlew test          # gradlew.bat test on Windows
```

The HTML report is generated at `build/reports/tests/test/index.html`.
