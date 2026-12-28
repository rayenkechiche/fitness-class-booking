# Security Notes
- Passwords hashed with BCrypt (cost 12) in `DataSeeder` and verified in `AuthService`.
- Session fixation mitigation on login via session invalidation/rotation; logout invalidates session.
- `SecurityFilter` protects `/app/*` and `/api/*` and validates CSRF tokens on state-changing requests.