# Event Management System

A small Spring Boot website where users can browse events and manage bookings, while admins create events and see their attendees.

## Features

- User registration and login with BCrypt password hashing
- Event listings with seat availability and book/cancel actions
- Admin event creation, attendee lists, and event deletion
- Role based access control, CSRF protected forms, and custom 403/404 pages
- H2 for local development and PostgreSQL for production
- Docker image and Render Blueprint deployment configuration

## Requirements

- Java 17
- Maven 3.9+

## Run locally

```sh
mvn clean package
mvn spring-boot:run
```

Open <http://localhost:8080>. The local profile uses a file based H2 database at `./data/eventdb`; the directory is created as needed and is ignored by Git.

### Demo accounts

| Role | Email | Password |
|---|---|---|
| Admin | `admin@events.com` | `admin123` |
| User | `user@events.com` | `user123` |

Demo accounts and sample events are inserted only when both the users and events tables are empty. Change these demo passwords before exposing a deployment to untrusted users.

## Pages

- `/login` — sign in
- `/register` — create a user account
- `/events` — browse and book events
- `/admin/create` — create events (admin)
- `/admin/registrations` — view attendees and delete events (admin)
- `/health` — service health check

## Tests

```sh
mvn test
```

The integration tests cover registration and duplicate emails, login and logout, booking capacity and duplicates, and admin authorization.

## Deploy to Render

Push this repository to GitHub, then create a Blueprint from its `render.yaml` in the Render Dashboard. The Blueprint creates a Docker web service and PostgreSQL database, sets the `prod` profile, wires database values into environment variables, and configures `/health` as the HTTP health check. Render supplies the listening port through `PORT`.

The sample Blueprint uses Render's free PostgreSQL plan. Render currently expires free PostgreSQL databases after 30 days; choose a paid database plan in `render.yaml` if the deployment needs persistent production data. Free web services can sleep when idle.

## Screenshots

Add screenshots of the login, event list, and admin pages here.
