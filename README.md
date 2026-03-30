# SPA Heaven

SPA Heaven is a generated full-stack massage reservation platform with a Spring Boot 3 / Java 21 backend and a React 18 SPA frontend.

## Structure

- `backend/`: Spring Boot API, JWT security, JPA entities, Flyway migrations, scheduler, and approval workflows
- `frontend/`: React SPA with Redux, Redux-Saga, role-based dashboard views, and modern glassmorphism-inspired UI

## Run backend

1. Create a PostgreSQL database named `massageapp` or change `backend/src/main/resources/application.yml`.
2. Set environment variables if needed:
   - `DB_URL`
   - `DB_USERNAME`
   - `DB_PASSWORD`
   - `JWT_SECRET`
   - `BOSS_EMAIL`
3. Start the API:
   ```bash
   cd backend
   mvn spring-boot:run
   ```

## Run frontend

1. Install dependencies:
   ```bash
   cd frontend
   npm install
   ```
2. Start the SPA:
   ```bash
   npm start
   ```

## Seed users

The Flyway seed migration creates demo accounts. The seeded password hashes are placeholders from a generated scaffold and should be replaced before real use.

## Notes

- Manager admins can approve or reject requests but do not directly edit reservations.
- Front counter therapist reassignment goes through approval.
- Therapist block time goes through approval.
- No-show deduction is implemented via Spring scheduling.
- Mail delivery falls back to a stored notification record if SMTP is unavailable.
