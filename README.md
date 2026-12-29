## Coding Assessment Tasks

### Intro
This is a URL shortener based on [code-exercise-kotlin-incomplete](https://github.com/tpximpact/code-exercise-kotlin-incomplete-public)


### Completed Fixes
- Fixed Delete Behavior
- Generate Alias now generates a random string if an alias isn't passed in the api call
- Added a table to display the urls on the main page
- Added pagination to the urls table and sorted the table by the creation date

### TODO
These fixes were out of scope for this task, but would be necessary to consider before deploying

  #### Performance / Monitoring
  - Migrate to a client/server relational database instead of using SQLite
  - Add monitoring, error logging and analytics
  - Add rate limiting on API requests and implement caching
  - If large numbers of mappings are expected, change pagination method to not use OFFSET
 
  #### Security
  - Update to latest versions and add dependency checking
  - Consider adding authentication before users can create or delete aliases and only allow them to list and delete aliases they have created
  - Auditing - make sure that records are kept of mapping creation and deletion so previous mappings on an alias can be investigated
  - Add some verification of the destination link to make sure that it is not on a security blacklist  or contains objectional content

  ### Testing
  - Improve test coverage
  - Add CI/CD pipelines to automatically run tests and linting
  - Add end to end tests to check the integration of the frontend and API

  ### Usability
  - Add the ability to filter mappings table by alias and destination url
  - Allow users to specify the sorting method

---

# Snip – URL Shortener

A full-stack URL shortener built with **Kotlin Spring Boot** (backend) and **Node.js Express + Nunjucks** using the **GOV.UK Design System** (frontend), containerized with Docker.

---

## Architecture

```
frontend/      Node.js Express + Nunjucks + GOV.UK Frontend (server-rendered)
backend/       Kotlin Spring Boot Web API + SQLite (Gradle)
docker-compose.yml       Orchestrates both services
```

The frontend is server-rendered: the browser only talks to Express, and Express calls the API server-side (configured with the `API_BASE_URL` environment variable, default `http://localhost:8080`). There are no CORS concerns because the browser never calls the API directly.

Express forwards the browser's host to the API in `X-Forwarded-Host` / `X-Forwarded-Proto` headers, so the short URLs the API generates point at the frontend. Short-link requests (`GET /{alias}`) are resolved by Express, which asks the API where the alias goes and redirects the browser there.

### Frontend routes

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/` | Main page: shorten form and list of URLs |
| `POST` | `/shorten` | Submit the shorten form |
| `POST` | `/delete/{alias}` | Delete a shortened URL (HTML forms cannot send `DELETE`) |
| `GET` | `/{alias}` | Redirect to the full URL |

---

## API Reference

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/shorten` | Create a shortened URL |
| `GET` | `/urls` | List all shortened URLs |
| `GET` | `/{alias}` | Redirect to the full URL |
| `DELETE` | `/{alias}` | Delete a shortened URL |

### POST /shorten

```json
// Request
{
  "fullUrl": "https://example.com/very/long/path",
  "customAlias": "my-alias"   // optional
}

// Response 201
{
  "alias": "my-alias",
  "fullUrl": "https://example.com/very/long/path",
  "shortUrl": "http://localhost:3000/my-alias"
}
```

Returns `400` if the URL is invalid, the alias is malformed, or the alias is already taken.

### GET /urls?page=1&size=20

```json
// Response 200
{ 
  urls: [
    {
      "alias": "my-alias",
      "fullUrl": "https://example.com/very/long/path",
      "shortUrl": "http://localhost:3000/my-alias"
    }
    ...
  ]
  currentPage: 1,
  totalPages: 8,
  totalItems: 76,
  pageSize: 20,
  last: false,
}
```
Returns `400` if the page or size parameters are not positive integers.

### GET /{alias}

Returns `302 Redirect` to the full URL, or `404` if the alias doesn't exist.

### DELETE /{alias}

Returns `204 No Content` on success, `404` if alias not found.

---

## Running locally (with Docker)

To run the docker compose file for local development you will need to run the following in the main directory

```bash
docker compose watch
```

This will listen for code changes and update the servers. The API server can sometimes take some time to rebuild on changes so check the terminal to make sure it has finished.

## Running locally (without Docker)

Requires JDK 21 and Node.js 20+.

```bash
# API on http://localhost:8080
cd backend
./gradlew bootRun

# Frontend on http://localhost:3000
cd frontend
npm install
npm run dev
```

Tests: `./gradlew test` (backend) and `npm test` (frontend).

---

## Design Decisions & Assumptions

**Persistence** - SQLite via Spring JDBC (`JdbcTemplate`). The database file path is configurable via the `DATABASE_PATH` environment variable and is volume-mounted in Docker so data survives container restarts.

**Alias validation** - Aliases must be 2-64 characters, containing only letters, numbers, and hyphens. This mirrors typical URL shortener conventions and avoids characters that are awkward in URLs.

**Random alias generation** - Generated aliases are 7 characters long and only contain letters or numbers

**Error handling** - Invalid input and domain errors are translated into JSON error responses like `{ "error": "..." }`. The frontend shows these in a GOV.UK error summary.

**Testing** - The backend includes service-level tests (JUnit 5) and can be extended with integration tests (MockMvc). The frontend includes Jest tests for the API client, the shorten form routes (Supertest) and the Nunjucks URL table component.

**Frontend** - Built with GOV.UK Frontend components (`govukInput`, `govukButton`, `govukErrorSummary`, `govukNotificationBanner`, `govukTable`) rendered via Nunjucks macros. The precompiled GOV.UK Frontend CSS, JavaScript and assets are served straight from the `govuk-frontend` package, so there is no Sass build step.
