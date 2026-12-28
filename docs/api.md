# API & Web Endpoints
- `GET /login`, `POST /login`: Authentication with BCrypt and session rotation.
- `POST /logout`: CSRF-protected session invalidation.
- `GET /app/classes`, `POST /app/classes`: Class listing, booking, and waitlist actions (PRG).
- `/api/*`: Protected by `SecurityFilter` (`401`/`403` JSON responses).