## Agent skills

### Issue tracker

Issues and specs live as GitHub issues in `bahijaloukil1/campus-room-booking`, managed with the `gh` CLI. See `docs/agents/issue-tracker.md`.

### Triage labels

Five canonical labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context layout. See `docs/agents/domain.md`.

# Campus Room Booking

A small Spring Boot web app to view, book and cancel campus rooms.

## Rules
- Use Java 21 and Spring Boot.
- Organise code by feature (room, booking).
- Use `jakarta.*` imports, not `javax.*`.
- Write a failing test before any code (TDD).
- Run `./mvnw verify` before every commit.
- Never delete or weaken an existing test without asking.
- Use terms defined in GLOSSARY.md.
- Keep this file up to date as the project evolves.
