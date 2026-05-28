# Copilot instructions for Ticket Manager

## Project overview

This is a Spring Boot 4 + Vue 3 application for managing GitHub `good first issue` tickets in Java open source projects.

- Backend: Java 25, Spring Boot 4.0, Spring WebMVC, Spring Data JPA, Validation, Actuator, PostgreSQL, Maven.
- Frontend: Vue 3, Vite, Pinia, Vue Router, Bootstrap, Vitest, ESLint, Prettier.
- Database: PostgreSQL started locally through Spring Boot Docker Compose support.
- Main backend package: `com.jdubois.ticketmanager`.
- Main frontend app: `frontend/src`.

Do not read or print `.env`; it may contain real local secrets. Use `.env.sample` for documented placeholder configuration.

## Build, test, and run commands

Run backend commands from the repository root:

- `./mvnw test` - run backend tests.
- `./mvnw verify` - run the full Maven verification lifecycle.
- `./mvnw -Dtest=TicketControllerTests test` - run the main ticket API test class.
- `./mvnw -Dtest=TicketControllerTests#shouldReturnSeededTickets test` - run a single backend test method.
- `./mvnw -DskipTests package` - build the Spring Boot jar and package the Vue build into `target/classes/static`.
- `./mvnw spring-boot:run` - run the app locally with Docker Compose-managed PostgreSQL.
- `POSTGRES_PORT=55432 ./mvnw spring-boot:run` - use this when local port 5432 is already occupied.

Run frontend commands from `frontend/`:

- `npm ci` - install frontend dependencies.
- `npm run dev` - start the Vite development server.
- `npm run build` - build production assets into `../target/frontend-dist`.
- `npm run lint` - lint and auto-fix frontend files.
- `npm run test:unit` - run Vitest unit tests.
- `npm run test:unit -- src/components/__tests__/StatusBadge.spec.js` - run one frontend test file.

The project pins Node and npm versions through `.node-version`, `.nvmrc`, and the Maven frontend plugin. Prefer those versions instead of the globally installed Node version.

## Architecture and data flow

- `Ticket` is the JPA entity with `id`, `title`, `repository`, `link`, and `status`.
- `TicketStatus` values are `NEW`, `SHORTLISTED`, `WORKING`, and `DONE`.
- `TicketController` exposes CRUD endpoints under `/api/tickets` and status metadata under `/api/tickets/statuses`.
- API request and response DTOs live in the `web` package; do not return JPA entities directly from controllers.
- The current CRUD flow is intentionally simple: the controller calls `TicketRepository` directly. Add a service layer only when business logic becomes non-trivial.
- `ValidationExceptionHandler` normalizes validation and malformed JSON errors for the Vue UI.
- `TicketDataInitializer` seeds the 10 GitHub issues discovered for the demo only when the database is empty.
- `SpaController` forwards known SPA routes to `index.html` so packaged Vue routes work behind Spring Boot.
- The Vue app uses `frontend/src/services/ticketApi.js` for HTTP calls and `frontend/src/stores/tickets.js` as the Pinia state boundary.

## Frontend conventions

- Use Vue 3 Composition API with `<script setup>`.
- Keep API access in `frontend/src/services/ticketApi.js`; components should call the Pinia store instead of `fetch` directly.
- Status labels should come from `/api/tickets/statuses`; do not hardcode user-facing status labels in components.
- Vite development proxies `/api` to Spring Boot. Production assets are built to `target/frontend-dist` and copied into Spring Boot static resources by Maven.
- Preserve Bootstrap-based styling and the existing card/hero UI patterns unless a task explicitly asks for a redesign.

## Backend conventions

- Prefer Java records for simple request/response DTOs.
- Keep validation on request DTOs and domain fields aligned.
- The GitHub issue URL validation is intentionally strict: ticket links must be HTTPS GitHub issue URLs.
- Store enum values as strings in the database.
- Use Spring Boot test slices or integration tests with MockMvc/Testcontainers depending on the behavior being tested.
- Prefer the Java LSP/JDTLS tools for navigation, references, and refactoring Java code.

## Database and Docker notes

- Spring Boot Docker Compose uses `compose.yaml` for local PostgreSQL.
- PostgreSQL 18 Docker images expect persistent volumes at `/var/lib/postgresql`, not `/var/lib/postgresql/data`.
- Application defaults are in `src/main/resources/application.properties`; local overrides belong in `.env`.
- Hibernate currently uses `spring.jpa.hibernate.ddl-auto=update`, so schema changes are applied automatically in local development.

## CI notes

The GitHub Actions workflow runs Maven verification first, then frontend dependency installation and build from `frontend/`. Keep Maven and frontend commands in sync with `.github/workflows/ci.yml` when changing build behavior.
